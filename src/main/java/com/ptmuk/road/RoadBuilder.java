package com.ptmuk.road;

import com.ptmuk.block.SignalAccessory;
import com.ptmuk.map.MapData;
import com.ptmuk.map.MapPlaces;
import com.ptmuk.road.layout.Layout;
import com.ptmuk.road.layout.Terrain;
import com.ptmuk.road.plan.RoadPlan;
import com.ptmuk.road.plan.RoadStyle;
import com.ptmuk.sign.DirectionSignBlockEntity;
import com.ptmuk.sign.SignDiagram;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Clearable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Builds a road plan into the world on the server: levels the ground (cutting through hills,
 * building up dips, sloping the sides), lays PTM2 asphalt in full blocks and slabs, kerbs,
 * pavements, verges and islands, PTM2 road markings in white and yellow, and street lights; then
 * the sites' trees, lamp posts and furniture, and their buildings one a tick. It works through
 * the columns over several ticks so long roads don't stall the server, saving what was there for
 * undo.
 */
public final class RoadBuilder {
    private static final int UNDO_STEPS = 5;
    private static final int COLUMNS_PER_TICK = 600;
    private static final int CLEAR_ABOVE = 6;
    /** Over a building plot: clear enough for the building and its roof. */
    private static final int CLEAR_ABOVE_PLOT = 16;
    private static final int MAX_FILL = 64;
    private static final int MAX_CELLS = 2_500_000;
    private static final int TRAFFIC_PER_TICK = 32;
    /** A map's buildings built a tick: about this many columns' worth of blocks. */
    private static final int MAP_BUILDING_WORK = 40_000;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /** A block as it was before a build, to put back. */
    public record Saved(BlockPos pos, BlockState state, CompoundTag nbt) {
    }

    private record Undo(ResourceKey<Level> dimension, List<Saved> blocks, List<com.ptmuk.map.MapData.Road> names, byte[] before, byte[] after) {
    }

    private static final class Job {
        UUID player;
        InteractionHand hand;
        /** The inventory slot the planner was in (-1: the off hand). */
        int slot;
        /** How many steps of it in a row have gone wrong (three, and it's stopped). */
        int failures;
        ServerLevel level;
        Layout layout;
        /** Built after `layout` (the roads underneath it, built first): the rest, and its columns. */
        Layout then;
        int[] thenCells;
        /** Who pressed Build (the next part of a whole map is theirs, even if they've gone). */
        ServerPlayer starter;
        /** Traffic points of both, joined up. */
        Layout.Traffic traffic;
        RoadPlan plan;
        /** When the plan was too big to build in one go: all of it (plan is then the part round the player). */
        RoadPlan full;
        int[] cells;
        int next;
        List<Saved> saved = new ArrayList<>();
        Set<Long> touched = new HashSet<>();
        List<BlockPos> joins = new ArrayList<>();
        Palette palette;
        int changed;
        /** After the columns: fixtures placed, then PTM2's traffic points a batch at a time, then the buildings one at a time. */
        boolean fixturesDone;
        int nextTraffic;
        /** Where each traffic point goes, whether it's (re)placed in this build, and PTM2's joining-up setting to put back. */
        BlockPos[] trafficAt;
        boolean[] trafficPlaced;
        int connecting;
        int nextBuilding;
        /** The real map's buildings round the player, when the planner sent them. */
        MapBuildings mapBuildings;
        /** What's on the map round the build (for the direction signs), once looked up. */
        MapData around;
    }

    private static final Map<UUID, Deque<Undo>> HISTORY = new HashMap<>();
    private static final List<Job> JOBS = new ArrayList<>();
    /** Building a whole big plan: the buildings for all of it, shared out part by part. */
    private static final Map<UUID, MapBuildings.Batch> WHOLE = new HashMap<>();
    /** Parts to start once the job before has finished. */
    private static final List<Runnable> NEXT = new ArrayList<>();

    private RoadBuilder() {
    }

    public static boolean busy(UUID player) {
        if (RESTORES.stream().anyMatch(r -> r.player.equals(player))) return true;
        for (Job j : JOBS) {
            if (j.player.equals(player)) {
                return true;
            }
        }
        return WAITING.stream().anyMatch(w -> w.player.getUUID().equals(player));
    }

    // ------------------------------------------------------------------ starting a build

    public static void start(ServerPlayer player, InteractionHand hand, RoadPlan plan) {
        int slot = player.getItemInHand(hand).getItem() instanceof ConstructionTool ? -2
                : hand == InteractionHand.OFF_HAND ? -1 : player.getInventory().selected;
        start(player, hand, plan, slot, false);
    }

    /**
     * A build: all of a plan at once, or a big plan (a real map) a part at a time, every part one
     * after another, nearest the planner's view first, then any of the map's buildings left over
     * (ones nowhere near a road). slot: where the planner was, to keep its plan up to date.
     */
    private static void start(ServerPlayer player, InteractionHand hand, RoadPlan plan, int slot, boolean chained) {
        MapBuildings.Batch buildings = MapBuildings.take(player.getUUID());
        if (busy(player.getUUID())) {
            player.displayClientMessage(Component.literal("Still building your last road..."), true);
            return;
        }
        ServerLevel level = player.serverLevel();
        nameStreets(plan, level.getRandom());
        RoadPlan full = null;
        if (plan.tooBig()) {
            full = plan;
            if (!chained) {
                full.partsBuilt = 0;
                if (buildings != null) {
                    WHOLE.put(player.getUUID(), buildings);
                } else {
                    WHOLE.remove(player.getUUID());             // none sent this time: not the last build's either
                }
            }
            double cx = Double.isNaN(plan.buildX) ? player.getX() : plan.buildX, cz = Double.isNaN(plan.buildZ) ? player.getZ() : plan.buildZ;
            double[] at = nextPart(plan, WHOLE.get(player.getUUID()), cx, cz);
            if (at == null || ++full.partsBuilt > MAX_PARTS) {
                WHOLE.remove(player.getUUID());
                player.displayClientMessage(Component.literal(at == null ? "The whole map's built" : "Stopped after " + MAX_PARTS + " parts"), false);
                return;
            }
            buildings = MapBuildings.within(WHOLE.get(player.getUUID()), at[0], at[1], RoadPlan.PART);
            plan = plan.part(at[0], at[1], RoadPlan.PART);
        }
        // the chunks it needs loaded (made, if they never have been) in the background first, so the game doesn't stop while they are
        List<ChunkPos> missing = missingGround(level, plan, buildings);
        if (!missing.isEmpty()) {
            WAITING.add(new Waiting(player, hand, slot, full, plan, buildings, missing));
            player.displayClientMessage(Component.literal("Getting the ground ready: " + missing.size() + " chunks to load..."), true);
            return;
        }
        startPart(player, hand, slot, full, plan, buildings, Map.of());
    }

    /** Builds a plan, or a part of a big one (full), its ground loaded; a part that can't be built is said and skipped. */
    private static void startPart(ServerPlayer player, InteractionHand hand, int slot, RoadPlan full, RoadPlan plan, MapBuildings.Batch buildings,
                                  Map<Long, int[]> ground) {
        try {
            if (!startJob(player, hand, plan, full, buildings, slot, ground)) {
                if (full != null) {
                    skip(player, hand, slot, full, plan);       // nothing here to build (a road of no length, say): on to the next part
                } else {
                    player.displayClientMessage(Component.literal("Nothing new to build - draw some roads or sites first"), true);
                }
            }
        } catch (RuntimeException e) {
            // said, not thrown (this can be in the server's tick); and one bad part of a big plan doesn't stop the rest
            com.ptmuk.PtmUk.LOGGER.error("Couldn't build", e);
            if (full == null) {
                player.sendSystemMessage(Component.literal("Couldn't build it: " + e));
                return;
            }
            double[] mid = middle(plan);
            player.sendSystemMessage(Component.literal("Couldn't build the part of the map round x " + (int) mid[0] + ", z " + (int) mid[1]
                    + " (" + e + "): skipped it, on to the next"));
            skip(player, hand, slot, full, plan);
        }
    }

    /**
     * Making a build's ground: chunks asked for a batch at a time and let go once they're made (so
     * they're saved and unloaded as usual, not all held at once: a part's thousands would fill the
     * memory). Tickets run out on their own after a minute, should a build never let them go.
     */
    private static final TicketType<ChunkPos> GROUND = TicketType.create("ptmuk_road_ground", Comparator.comparingLong(ChunkPos::toLong), 1200);
    private static final int GROUND_BATCH = 16;
    /** Go ahead after this long even if some of the ground's still to make (it's made as it's needed, as before). */
    private static final int MAX_WAIT = 20 * 180;

    /** A build waiting for its ground to be made. */
    private static final class Waiting {
        final ServerPlayer player;
        final InteractionHand hand;
        final int slot;
        final RoadPlan full, plan;
        final MapBuildings.Batch buildings;
        final ArrayDeque<ChunkPos> queue;
        final List<ChunkPos> asked = new ArrayList<>();
        /** The ground's height in each column of the chunks made, read as each is made (so they needn't be loaded again to lay it out). */
        final Map<Long, int[]> ground = new HashMap<>();
        final int total;
        int ticks;

        Waiting(ServerPlayer player, InteractionHand hand, int slot, RoadPlan full, RoadPlan plan, MapBuildings.Batch buildings, List<ChunkPos> chunks) {
            this.player = player;
            this.hand = hand;
            this.slot = slot;
            this.full = full;
            this.plan = plan;
            this.buildings = buildings;
            this.queue = new ArrayDeque<>(chunks);
            this.total = chunks.size();
        }

        /** Lets go of the chunks that are ready and asks for more; true when they're all made. */
        boolean step(ServerLevel level) {
            asked.removeIf(c -> {
                boolean ready = level.getChunkSource().hasChunk(c.x, c.z);
                if (ready) {
                    int[] tops = new int[256];
                    for (int i = 0; i < 256; i++) {
                        tops[i] = WorldTerrain.scan(level, c.getMinBlockX() + (i & 15), c.getMinBlockZ() + (i >> 4), level.getSeaLevel());
                    }
                    ground.put(c.toLong(), tops);
                    level.getChunkSource().removeRegionTicket(GROUND, c, 0, c);
                }
                return ready;
            });
            while (asked.size() < GROUND_BATCH && !queue.isEmpty()) {
                ChunkPos c = queue.poll();
                if (!level.getChunkSource().hasChunk(c.x, c.z)) {
                    level.getChunkSource().addRegionTicket(GROUND, c, 0, c);
                    asked.add(c);
                }
            }
            return asked.isEmpty() && queue.isEmpty();
        }

        void giveUp(ServerLevel level) {
            asked.forEach(c -> level.getChunkSource().removeRegionTicket(GROUND, c, 0, c));
            asked.clear();
        }
    }

    private static final List<Waiting> WAITING = new ArrayList<>();

    /** The chunks a plan's roads, sites and buildings reach that aren't loaded: 3 chunks round every road, all of every site and building. */
    private static List<ChunkPos> missingGround(ServerLevel level, RoadPlan plan, MapBuildings.Batch buildings) {
        Set<Long> want = new HashSet<>();
        for (RoadPlan.Segment sg : plan.segments) {
            RoadPlan.Node a = plan.node(sg.a), b = plan.node(sg.b);
            if (a == null || b == null) {
                continue;
            }
            int steps = Math.max(1, (int) Math.ceil(Math.hypot(b.x - a.x, b.z - a.z) / 16));
            for (int i = 0; i <= steps; i++) {
                int cx = (int) Math.floor(a.x + (b.x - a.x) * i / steps) >> 4, cz = (int) Math.floor(a.z + (b.z - a.z) * i / steps) >> 4;
                square(want, cx - 3, cz - 3, cx + 3, cz + 3);
            }
        }
        for (RoadPlan.Site st : plan.sites) {
            square(want, (st.x0 >> 4) - 2, (st.z0 >> 4) - 2, (st.x1 >> 4) + 2, (st.z1 >> 4) + 2);
        }
        for (MapBuildings.Footprint f : buildings == null ? List.<MapBuildings.Footprint>of() : buildings.buildings) {
            int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
            for (int i = 0; i < f.x.length; i++) {
                x0 = Math.min(x0, f.x[i] >> 6);                 // quarter blocks to chunks
                z0 = Math.min(z0, f.z[i] >> 6);
                x1 = Math.max(x1, f.x[i] >> 6);
                z1 = Math.max(z1, f.z[i] >> 6);
            }
            if ((long) (x1 - x0) * (z1 - z0) < 400) {
                square(want, x0, z0, x1, z1);
            }
        }
        List<ChunkPos> out = new ArrayList<>();
        for (long k : want) {
            ChunkPos c = new ChunkPos(k);
            if (!level.getChunkSource().hasChunk(c.x, c.z)) {
                out.add(c);
            }
        }
        // row by row: making a chunk makes the ones round it part way, and neighbours share them (scattered, they'd fill the memory)
        out.sort(Comparator.comparingInt((ChunkPos c) -> c.z).thenComparingInt(c -> c.x));
        return out;
    }

    private static void square(Set<Long> into, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                into.add(ChunkPos.asLong(x, z));
            }
        }
    }

    /** A note in the log when a step of building held the server up (so slow builds can be looked into). */
    private static void slow(String what, long since) {
        long ms = (System.nanoTime() - since) / 1_000_000;
        if (ms > 500) {
            com.ptmuk.PtmUk.LOGGER.debug("Road builder: {} took {} ms", what, ms);
        }
    }

    /** At most this many parts in one build of a big plan (a check: each part builds at least one road or building). */
    private static final int MAX_PARTS = 5000;

    /** A part of a big plan done with without building it; then the next part. */
    private static void skip(ServerPlayer player, InteractionHand hand, int slot, RoadPlan full, RoadPlan part) {
        markBuilt(part);
        full.builtFrom(part);
        NEXT.add(() -> start(player, hand, full, slot, true));
    }

    private static double[] middle(RoadPlan plan) {
        double x = 0, z = 0;
        for (RoadPlan.Node n : plan.nodes) {
            x += n.x;
            z += n.z;
        }
        return plan.nodes.isEmpty() ? new double[]{0, 0} : new double[]{x / plan.nodes.size(), z / plan.nodes.size()};
    }

    /** Lays out a plan (or a part) and starts building it; false if there's nothing in it to build. */
    private static boolean startJob(ServerPlayer player, InteractionHand hand, RoadPlan plan, RoadPlan full, MapBuildings.Batch buildings, int slot,
                                    Map<Long, int[]> ground) {
        ServerLevel level = player.serverLevel();
        // node heights come from the ground once, then stay put so later edits don't shift built roads
        Terrain terrain = new LoadingTerrain(level, (int) Math.floor(player.getY()), ground);
        Layout first = Layout.of(plan, terrain);
        for (RoadPlan.Node n : plan.nodes) {
            if (Double.isNaN(n.y)) {
                n.y = first.heightOf(n.id);
            }
        }
        for (RoadPlan.Site st : plan.sites) {
            if (Double.isNaN(st.y)) {
                st.y = first.siteLevel(st.id);
            }
        }
        Layout layout = Layout.of(plan, terrain);
        if ((long) layout.w * layout.h > MAX_CELLS) {
            throw new IllegalStateException("it covers too big an area to lay out in one go");
        }
        int[] cells = cells(layout), below = layout.under == null ? new int[0] : cells(layout.under);
        MapBuildings mapBuildings = buildings == null ? null : new MapBuildings(buildings, layout, full != null ? full : plan);
        if (cells.length + below.length == 0 && (mapBuildings == null || mapBuildings.done())) {
            return false;
        }
        Job job = new Job();
        job.player = player.getUUID();
        job.hand = hand;
        job.slot = slot;
        job.level = level;
        if (layout.under != null) {
            job.layout = layout.under;                      // the roads underneath first, so bridges go over them
            job.cells = below;
            job.then = layout;
            job.thenCells = cells;
        } else {
            job.layout = layout;
            job.cells = cells;
        }
        job.plan = plan;
        job.full = full;
        job.starter = player;
        job.mapBuildings = mapBuildings;
        job.palette = new Palette();
        JOBS.add(job);
        player.displayClientMessage(Component.literal(cells.length + below.length > 0 ? "Building roads: " + (cells.length + below.length) + " columns..."
                : "Building " + mapBuildings.count() + " buildings..."), true);
        return true;
    }

    /**
     * Where the next part of a big plan goes: round the end nearest (cx, cz) of the unbuilt road
     * nearest it (so that road is the part's own and gets built), or when the roads are all built,
     * round the nearest of the map's buildings still to build; null when there's nothing left.
     */
    private static double[] nextPart(RoadPlan plan, MapBuildings.Batch buildings, double cx, double cz) {
        double[] best = null;
        double bd = Double.MAX_VALUE;
        for (RoadPlan.Segment sg : plan.segments) {
            RoadPlan.Node a = plan.node(sg.a), b = plan.node(sg.b);
            if (sg.built || a == null || b == null) {
                continue;
            }
            for (RoadPlan.Node n : new RoadPlan.Node[]{a, b}) {
                double d = Math.hypot(n.x + 0.5 - cx, n.z + 0.5 - cz);
                if (d < bd) {
                    bd = d;
                    best = new double[]{n.x + 0.5, n.z + 0.5};
                }
            }
        }
        return best != null ? best : MapBuildings.nearest(buildings, cx, cz);
    }

    /** The columns of a layout to build: the footprint, then the blending margin, so slopes meet finished edges. */
    private static int[] cells(Layout layout) {
        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < layout.kind.length; i++) {
            if (layout.dirty[i] && layout.kind[i] != Layout.NONE) {
                cells.add(i);
            }
        }
        cells.sort((a, b) -> Boolean.compare(layout.kind[a] == Layout.BLEND, layout.kind[b] == Layout.BLEND));
        return cells.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * New streets the plan hasn't named get a British street name (for their nameplates and the
     * map), one name along each street through plain bends, carrying on an existing name where
     * there is one. Roads without pavements (motorways, country lanes) are left alone.
     */
    static void nameStreets(RoadPlan plan, net.minecraft.util.RandomSource rand) {
        Set<String> used = new HashSet<>();
        for (RoadPlan.Segment s : plan.segments) {
            if (s.name != null && !s.name.isBlank()) {
                used.add(s.name);
            }
        }
        for (RoadPlan.Segment s : plan.segments) {
            if (s.built || (s.name != null && !s.name.isBlank()) || s.style.footway() == 0) {
                continue;
            }
            // the whole street: on through each end where it's the only road carrying on
            List<RoadPlan.Segment> street = new ArrayList<>(List.of(s));
            Deque<Integer> ends = new ArrayDeque<>(List.of(s.a, s.b));
            while (!ends.isEmpty()) {
                int n = ends.pop();
                RoadPlan.Node node = plan.node(n);
                List<RoadPlan.Segment> here = plan.segmentsAt(n);
                if (node == null || here.size() != 2 || (node.junction != null && node.junction != RoadPlan.Junction.AUTO)) {
                    continue;
                }
                for (RoadPlan.Segment t : here) {
                    if (!street.contains(t) && t.style.footway() > 0) {
                        street.add(t);
                        ends.push(t.a == n ? t.b : t.a);
                    }
                }
            }
            String name = street.stream().map(t -> t.name).filter(t -> t != null && !t.isBlank()).findFirst()
                    .orElseGet(() -> com.ptmuk.map.StreetNames.pick(rand, used));
            used.add(name);
            for (RoadPlan.Segment t : street) {
                if (!t.built && (t.name == null || t.name.isBlank())) {
                    t.name = name;
                }
            }
        }
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        restoreTick(event.getServer());
        long t0 = System.nanoTime();
        if (!NEXT.isEmpty()) {
            List<Runnable> next = new ArrayList<>(NEXT);
            NEXT.clear();
            next.forEach(Runnable::run);
        }
        slow("starting the next part", t0);
        for (Waiting w : new ArrayList<>(WAITING)) {
            long t1 = System.nanoTime();
            ServerLevel level = w.player.serverLevel();
            if (w.step(level) || ++w.ticks > MAX_WAIT) {
                w.giveUp(level);
                WAITING.remove(w);
                startPart(w.player, w.hand, w.slot, w.full, w.plan, w.buildings, w.ground);
                slow("laying out a part (" + w.ground.size() + " chunks' ground known)", t1);
            } else if (w.ticks % 20 == 0) {
                w.player.displayClientMessage(Component.literal("Getting the ground ready: " + (w.total - w.queue.size() - w.asked.size()) + " of "
                        + w.total + " chunks made"), true);
            }
        }
        if (JOBS.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        Iterator<Job> it = JOBS.iterator();
        while (it.hasNext()) {
            Job job = it.next();
            try {
                long t2 = System.nanoTime();
                int end = Math.min(job.cells.length, job.next + COLUMNS_PER_TICK);
                for (; job.next < end; job.next++) {
                    column(job, job.cells[job.next]);
                }
                slow("building " + COLUMNS_PER_TICK + " columns", t2);
                long t3 = System.nanoTime();
                String step = !job.fixturesDone ? "fixtures" : job.nextTraffic < job.traffic.points().size() ? "PTM2 traffic points"
                        : job.nextBuilding < job.layout.buildings.size() ? "a site's building" : "the map's buildings, or finishing";
                ServerPlayer player = server.getPlayerList().getPlayer(job.player);
                if (job.next >= job.cells.length && !job.fixturesDone && job.then != null) {
                    fixtures(job);                              // the roads underneath are done: now the rest
                    job.layout = job.then;
                    job.cells = job.thenCells;
                    job.next = 0;
                    job.then = null;
                } else if (job.next >= job.cells.length && !job.fixturesDone) {
                    fixtures(job);
                    job.fixturesDone = true;
                    job.traffic = job.layout.allTraffic();
                } else if (job.fixturesDone && job.nextTraffic < job.traffic.points().size()) {
                    traffic(job);
                } else if (job.fixturesDone && job.nextBuilding < job.layout.buildings.size()) {
                    Layout.SiteBuilding b = job.layout.buildings.get(job.nextBuilding++);
                    RoadPlan.Site st = job.plan.site(b.siteId());
                    if (st != null && !st.built) {
                        SiteBuildings.build(out(job), b, job.palette);
                    }
                } else if (job.fixturesDone && job.mapBuildings != null && !job.mapBuildings.done()) {
                    job.mapBuildings.step(out(job), job.palette, MAP_BUILDING_WORK);
                    if (player != null) {
                        player.displayClientMessage(Component.literal("Building the map's buildings: " + job.mapBuildings.built() + " of "
                                + job.mapBuildings.count()), true);
                    }
                } else if (job.fixturesDone) {
                    // whoever pressed Build: the plan goes back on their planner, and a big plan's next part is theirs, even if they've gone
                    ServerPlayer by = player != null ? player : job.starter;
                    finish(job, by);
                    it.remove();
                    if (job.full != null) {
                        // a big plan: on to the next part (once this job's out of the list)
                        RoadPlan full = job.full;
                        InteractionHand hand = job.hand;
                        int slot = job.slot;
                        NEXT.add(() -> start(by, hand, full, slot, true));
                    }
                } else if (player != null && job.next % (COLUMNS_PER_TICK * 10) < COLUMNS_PER_TICK) {
                    player.displayClientMessage(Component.literal("Building roads: " + (100 * job.next / job.cells.length) + "%"), true);
                }
                slow(step, t3);
                job.failures = 0;
            } catch (RuntimeException e) {
                // something in the plan or the world the builder didn't expect: said, and got past, never a crash
                com.ptmuk.PtmUk.LOGGER.error("Road builder: a step of a build failed", e);
                ServerPlayer by = server.getPlayerList().getPlayer(job.player);
                if (by == null) {
                    by = job.starter;
                }
                if (++job.failures >= 3) {
                    by.sendSystemMessage(Component.literal("The build kept going wrong here (" + e + "), so it's stopped at this part"));
                    it.remove();
                    if (job.full != null) {
                        RoadPlan full = job.full;
                        InteractionHand hand = job.hand;
                        int slot = job.slot;
                        ServerPlayer next = by;
                        skip(next, hand, slot, full, job.plan);           // the rest of a big map carries on
                    }
                } else {
                    by.sendSystemMessage(Component.literal("Something went wrong building (" + e + "): skipped that bit"));
                    job.next = Math.min(job.cells.length, job.next + COLUMNS_PER_TICK);
                    if (job.next >= job.cells.length && !job.fixturesDone) {
                        job.fixturesDone = job.then == null;
                        job.traffic = job.fixturesDone ? job.layout.allTraffic() : job.traffic;
                    }
                    job.nextTraffic = job.traffic == null ? 0 : job.traffic.points().size();
                }
            }
        }
    }

    private static void fixtures(Job job) {
        Layout layout = job.layout;
        // traffic-light junctions: a PTM2 intersection first, so the heads join it as they're placed
        for (Layout.SignalZone zone : layout.signalZones) {
            RoadPlan.Node n = job.plan.node(zone.nodeId());
            if (n != null && !n.built) {
                Ptm2Signals.intersection(job.level, zone.x0(), zone.z0(), zone.x1(), zone.z1());
            }
        }
        for (Layout.JunctionZone zone : layout.junctionZones) {
            RoadPlan.Node n = job.plan.node(zone.nodeId());
            if (n != null && !n.built) {
                Ptm2Traffic.junction(job.level, zone.x0(), zone.z0(), zone.x1(), zone.z1(), zone.roundabout());
            }
        }
        for (Layout.Fixture f : layout.fixtures) {
            int idx = layout.index(f.x(), f.z());
            if (idx >= 0 && layout.dirty[idx]) {
                fixture(job, f);
            }
        }
        for (Layout.BusStopZone zone : layout.busStopZones) {
            for (RoadPlan.BusStop b : job.plan.busStops) {
                if (b.id == zone.stopId() && !b.built) {
                    Ptm2Traffic.busStop(job.level, zone.name(), zone.x0(), zone.z0(), zone.x1(), zone.z1());
                }
            }
        }
        for (Layout.Nameplate p : layout.nameplates) {
            int idx = layout.index(p.x(), p.z());
            if (idx >= 0 && layout.dirty[idx]) {
                nameplate(job, p);
            }
        }
        for (Layout.DirectionSign s : layout.directionSigns) {
            int idx = layout.index(s.x(), s.z());
            if (idx >= 0 && layout.dirty[idx]) {
                directionSign(job, s);
            }
        }
    }

    /**
     * PTM2's traffic points for the new roads, and the ones next to them on roads already built (so
     * they join up), a batch a tick: PTM2 looks over every point in the world for each one placed.
     */
    private static void traffic(Job job) {
        List<Layout.TrafficPoint> points = job.traffic.points();
        if (job.trafficAt == null) {
            if (Ptm2Traffic.block(job.level, 0, false) == null) {
                job.nextTraffic = points.size();
                return;
            }
            job.trafficAt = new BlockPos[points.size()];
            job.trafficPlaced = new boolean[points.size()];
            boolean[] fresh = job.traffic.fresh();
            for (int i = 0; i < points.size(); i++) {
                Layout.TrafficPoint p = points.get(i);
                job.trafficAt[i] = new BlockPos(p.x(), (int) Math.ceil(p.top()), p.z());
            }
            for (int i = 0; i < points.size(); i++) {
                for (int n : points.get(i).next()) {
                    job.trafficPlaced[i] |= fresh[i] || fresh[n];
                    job.trafficPlaced[n] |= fresh[i] || fresh[n];
                }
            }
            job.connecting = Ptm2Traffic.pause(job.level);
        }
        int end = Math.min(points.size(), job.nextTraffic + TRAFFIC_PER_TICK);
        for (; job.nextTraffic < end; job.nextTraffic++) {
            int i = job.nextTraffic;
            if (!job.trafficPlaced[i]) {
                continue;
            }
            BlockState here = job.level.getBlockState(job.trafficAt[i]);
            if (Ptm2Traffic.onMarking(here)) {
                continue;                                   // PTM2 keeps the point on the marking
            }
            if (!here.isAir() && !Ptm2Traffic.isPoint(here)) {
                job.trafficPlaced[i] = false;               // something stands in the road there
                continue;
            }
            Layout.TrafficPoint p = points.get(i);
            set(job, job.trafficAt[i], Ptm2Traffic.block(job.level, p.rot8(), isHalf(p.top()), p.transport()));
        }
        if (job.nextTraffic >= points.size()) {
            Ptm2Traffic.connect(job.level, points, job.trafficAt, job.trafficPlaced, job.connecting);
        }
    }

    private static SiteBuildings.Out out(Job job) {
        return new SiteBuildings.Out() {
            @Override
            public void set(BlockPos pos, BlockState state) {
                RoadBuilder.set(job, pos, state);
            }

            @Override
            public void join(BlockPos pos) {
                job.joins.add(pos);
            }

            @Override
            public ServerLevel level() {
                return job.level;
            }

            @Override
            public void remember(BlockPos pos) {
                if (job.touched.add(pos.asLong())) {
                    BlockEntity be = job.level.getBlockEntity(pos);
                    job.saved.add(new Saved(pos, job.level.getBlockState(pos), be == null ? null : be.saveWithFullMetadata()));
                    Clearable.tryClear(be);
                }
            }
        };
    }

    private static void finish(Job job, ServerPlayer player) {
        for (BlockPos p : job.joins) {
            BlockState s = job.level.getBlockState(p);
            set(job, p, Block.updateFromNeighbourShapes(s, job.level, p));
        }
        Deque<Undo> history = HISTORY.computeIfAbsent(job.player, k -> new ArrayDeque<>());
        RoadPlan done = job.full != null ? job.full : job.plan;
        byte[] before = RoadPlans.pack(done);
        var names = com.ptmuk.map.MapPlaces.namePlanRoads(job.level, job.plan);
        markBuilt(job.plan);
        if (job.full != null) {
            job.full.builtFrom(job.plan);
        }
        if (job.mapBuildings != null && done.map != null) {
            done.map.builtAreas.add(job.mapBuildings.box);
        }
        history.push(new Undo(job.level.dimension(), job.saved, names, before, RoadPlans.pack(done)));
        while (history.size() > UNDO_STEPS) {
            history.removeLast();
        }
        if (player != null) {
            // the planner where it was when Build was pressed, held or not (a big map takes a while)
            ItemStack stack = job.slot == -2 ? ItemStack.EMPTY : job.slot < 0 ? player.getOffhandItem() : player.getInventory().getItem(job.slot);
            if (stack.getItem() instanceof RoadPlannerItem) {
                RoadPlans.write(stack, done);
            }
            player.displayClientMessage(Component.literal((job.mapBuildings != null ? "Roads and " + job.mapBuildings.count() + " buildings built (" : "Roads built (")
                    + job.changed + " blocks changed)" + (job.full != null ? " - on to the next part of the map" : "")), true);
            if (job.trafficAt != null && !Ptm2Traffic.leftHanded(job.level) && (job.full == null || job.full.partsBuilt <= 1)) {
                player.sendSystemMessage(Component.literal("PTM2 has its traffic on the right in this world, so cars on these roads keep right. "
                        + "To drive on the left, open a PTM2 Computer, go to Traffic and set Left traffic to Yes: PTM2 turns every lane round, these too."));
            }
        }
    }

    /** Everything in a plan (or a part) marked built. */
    private static void markBuilt(RoadPlan plan) {
        plan.nodes.forEach(n -> n.built = true);
        plan.segments.forEach(sg -> sg.built = true);
        plan.sites.forEach(st -> st.built = true);
        plan.busStops.forEach(b -> b.built = true);
        plan.crossings.forEach(x -> x.built = true);
    }

    // ------------------------------------------------------------------ blocks

    /** Block states by name, so PTM2's blocks are used when it's there and ours when it isn't. */
    static final class Palette {
        private final Map<String, BlockState> cache = new HashMap<>();

        BlockState get(String id, String fallback) {
            return cache.computeIfAbsent(id + "|" + fallback, k -> {
                BlockState s = lookup(id);
                return s != null ? s : lookup(fallback);
            });
        }

        static BlockState lookup(String id) {
            if (id == null) {
                return null;
            }
            Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
            return b == null || b == Blocks.AIR ? null : b.defaultBlockState();
        }
    }

    static BlockState with(BlockState s, String prop, Object value) {
        if (s == null) {
            return null;
        }
        Property<?> p = s.getBlock().getStateDefinition().getProperty(prop);
        return p == null ? s : apply(s, p, String.valueOf(value).toLowerCase());
    }

    private static <T extends Comparable<T>> BlockState apply(BlockState s, Property<T> p, String value) {
        return p.getValue(value).map(v -> s.setValue(p, v)).orElse(s);
    }

    private static BlockState slab(BlockState s) {
        return with(s, "type", "bottom");
    }

    private static void set(Job job, BlockPos pos, BlockState state) {
        if (state == null) {
            return;
        }
        ServerLevel level = job.level;
        BlockState old = level.getBlockState(pos);
        if (old == state) {
            return;
        }
        if (job.touched.add(pos.asLong())) {
            BlockEntity be = level.getBlockEntity(pos);
            job.saved.add(new Saved(pos.immutable(), old, be == null ? null : be.saveWithFullMetadata()));
            Clearable.tryClear(be);
        }
        level.setBlock(pos, state, FLAGS);
        com.ptmuk.block.Walkways.placed(level, pos);
        job.changed++;
    }

    private static boolean isHalf(float t) {
        return Math.abs(t - Math.floor(t)) > 0.25;
    }

    // ------------------------------------------------------------------ one column

    private static void column(Job job, int idx) {
        Layout layout = job.layout;
        ServerLevel level = job.level;
        int x = layout.cellX(idx), z = layout.cellZ(idx);
        level.getChunk(x >> 4, z >> 4);
        byte kind = layout.kind[idx];
        float t = layout.top[idx];
        if (Float.isNaN(t)) {
            return;
        }
        if (kind == Layout.BLEND) {
            blend(job, x, z, (int) t, layout.blendDist[idx]);
            return;
        }
        Palette pal = job.palette;
        RoadStyle st = layout.styleOf(idx);
        boolean bike = layout.cycle.get(idx);
        String surface = bike ? "ptm2:fresh_bicycle_lane" : st.surface;
        BlockState road = pal.get(surface, bike ? "ptmuk:tarmac_red" : "ptmuk:tarmac");
        BlockState roadSlab = slab(pal.get(surface + "_slab", bike ? "ptmuk:tarmac_red_slab" : "ptmuk:tarmac_slab"));
        BlockState kerb = pal.get("ptmuk:concrete_kerb", "smooth_stone");
        BlockState kerbSlab = slab(pal.get("ptmuk:concrete_kerb_slab", "smooth_stone_slab"));
        BlockState paving = pal.get(st.footSurface, "ptmuk:paving_slabs");
        BlockState pavingSlab = slab(pal.get(st.footSurface + "_slab", "ptmuk:paving_slabs_slab"));
        BlockState tactile = pal.get("ptmuk:tactile_paving_red", "red_concrete");
        BlockState tactileSlab = slab(pal.get("ptmuk:tactile_paving_red_slab", "red_concrete"));
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState whiteSlab = slab(Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState());

        boolean half = isHalf(t);
        int base = (int) Math.floor(t);
        BlockState full, top;
        switch (kind) {
            case Layout.ROAD -> {
                full = road;
                top = roadSlab;
            }
            case Layout.PAINT -> {
                full = white;
                top = whiteSlab;
            }
            case Layout.DOME -> {
                full = white;
                top = white;
            }
            case Layout.KERB, Layout.ISLAND_KERB -> {
                full = kerb;
                top = kerbSlab;
            }
            case Layout.FOOTWAY -> {
                full = paving;
                top = pavingSlab;
            }
            case Layout.TACTILE -> {
                full = tactile;
                top = tactileSlab;
            }
            case Layout.PLOT -> {
                full = Blocks.POLISHED_ANDESITE.defaultBlockState();
                top = slab(Blocks.POLISHED_ANDESITE_SLAB.defaultBlockState());
            }
            default -> {
                full = grass;
                top = grass;
                half = false;
                base = (int) Math.ceil(t);
            }
        }
        // the surface: a full block with its top at t, or a slab on a full block for half heights
        int surfaceY;
        if (half) {
            set(job, new BlockPos(x, base - 1, z), full);
            set(job, new BlockPos(x, base, z), top);
            surfaceY = base;
        } else {
            set(job, new BlockPos(x, base - 1, z), full);
            surfaceY = base - 1;
        }
        int bottom = base - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        if (layout.deck.get(idx)) {
            // a bridge: a concrete deck under the surface and the road underneath clear below it
            set(job, new BlockPos(x, bottom - 1, z), pal.get("ptmuk:concrete_kerb", "smooth_stone"));
            float under = layout.underTop(x, z);
            for (int y = bottom - 2; !Float.isNaN(under) && y > (int) Math.ceil(under); y--) {
                if (!level.getBlockState(p.set(x, y, z)).isAir()) {
                    set(job, p.immutable(), Blocks.AIR.defaultBlockState());
                }
            }
        } else {
            // fill under it down to solid ground (concrete beside a road underneath: the bridge's abutment)
            boolean abut = layout.abutment.get(idx);
            for (int y = bottom - 1, depth = 1; y > bottom - MAX_FILL && y > level.getMinBuildHeight(); y--, depth++) {
                BlockState s = level.getBlockState(p.set(x, y, z));
                if (!WorldTerrain.natural(s) && s.getFluidState().isEmpty()) {
                    break;
                }
                set(job, p.immutable(), abut ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState()
                        : depth <= 3 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState());
            }
        }
        if (kind == Layout.VERGE || kind == Layout.ISLAND || kind == Layout.RESERVATION || kind == Layout.BARRIER) {
            BlockState below = level.getBlockState(p.set(x, bottom - 1, z));
            if (below.is(Blocks.GRASS_BLOCK)) {
                set(job, p.immutable(), Blocks.DIRT.defaultBlockState());
            }
        }
        // clear above: everything within head room, the rest of any hill, and tree trunks
        int ground = WorldTerrain.scan(level, x, z, surfaceY + 1);
        int trees = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        int clearTo = Math.max(surfaceY + (kind == Layout.PLOT ? CLEAR_ABOVE_PLOT : CLEAR_ABOVE), ground - 1);
        for (int y = surfaceY + 1; y <= Math.max(clearTo, trees); y++) {
            BlockState s = level.getBlockState(p.set(x, y, z));
            if (s.isAir()) {
                continue;
            }
            if (y <= clearTo || s.is(BlockTags.LOGS)) {
                set(job, p.immutable(), Blocks.AIR.defaultBlockState());
            }
        }
        if (kind == Layout.DOME) {
            set(job, new BlockPos(x, surfaceY + 1, z), whiteSlab);
        }
        if (kind == Layout.BARRIER) {
            BlockPos at = new BlockPos(x, surfaceY + 1, z);
            set(job, at, pal.get("ptmuk:armco_barrier", "iron_bars"));
            job.joins.add(at);
        }
        if (layout.parapet.get(idx) && kind != Layout.ROAD) {
            BlockPos at = new BlockPos(x, surfaceY + 1, z);
            set(job, at, pal.get("ptmuk:pedestrian_guardrail", "stone_brick_wall"));
            job.joins.add(at);
        }
        int m = layout.mark[idx];
        if (m != Layout.M_NONE && kind == Layout.ROAD) {
            BlockState mark = marking(pal, m, layout.markRot[idx], half);
            BlockPos at = new BlockPos(x, surfaceY + 1, z);
            set(job, at, mark);
            BlockEntity be = m == Layout.M_TEXT ? job.level.getBlockEntity(at) : null;
            if (be != null) {
                // PTM2's text marking keeps its words in its block entity
                CompoundTag tag = be.saveWithoutMetadata();
                tag.putString("Display1", layout.words.getOrDefault(idx, ""));
                tag.putString("Display2", "");
                be.load(tag);
                be.setChanged();
                job.level.sendBlockUpdated(at, be.getBlockState(), be.getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    static BlockState marking(Palette pal, int m, int rot, boolean slab) {
        String id = switch (m & 0x3f) {
            case Layout.M_LINE -> "ptm2:center_line_marking";
            case Layout.M_DOUBLE -> "ptm2:double_line_marking";
            case Layout.M_HALF -> "ptm2:half_line_marking";
            case Layout.M_STOP -> "ptm2:stop_line_marking";
            case Layout.M_TRIANGLE -> "ptm2:triangles_marking";
            case Layout.M_ZEBRA -> "ptm2:pedestrian_crossing_line_marking";
            case Layout.M_HATCH -> "ptm2:restricted_area_marking";
            case Layout.M_ZIGZAG -> "ptm2:zig_zag_marking";
            case Layout.M_ARROW -> "ptm2:arrow_marking";
            case Layout.M_TEXT -> "ptm2:text_marking";
            case Layout.M_LEFT -> "ptm2:turn_left_arrow_marking";
            case Layout.M_RIGHT -> "ptm2:turn_right_arrow_marking";
            case Layout.M_LEFT_AHEAD -> "ptm2:turn_left_straight_marking";
            case Layout.M_RIGHT_AHEAD -> "ptm2:turn_right_straight_marking";
            case Layout.M_LEFT_RIGHT -> "ptm2:left_right_arrow_marking";
            case Layout.M_BIKE -> "ptm2:bicycle_road_marking";
            default -> null;
        };
        BlockState s = pal.get(id, (m & Layout.YELLOW) != 0 ? "yellow_carpet" : "white_carpet");
        s = with(s, "rotation", rot);
        s = with(s, "slab", slab);
        s = with(s, "temporary", (m & Layout.YELLOW) != 0);
        s = with(s, "condition", "dry");
        return with(s, "waterlogged", false);
    }

    /** The ground beside the road: cut down or built up to a 1-in-1 slope meeting the edge. */
    private static void blend(Job job, int x, int z, int edgeTop, float dist) {
        ServerLevel level = job.level;
        int ground = WorldTerrain.scan(level, x, z, edgeTop);
        int reach = Math.round(dist);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        if (ground > edgeTop + reach) {
            int newTop = edgeTop + reach;
            int trees = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            for (int y = newTop; y <= Math.max(ground, trees); y++) {
                BlockState s = level.getBlockState(p.set(x, y, z));
                if (!s.isAir() && (y < ground || s.is(BlockTags.LOGS) || WorldTerrain.natural(s))) {
                    set(job, p.immutable(), Blocks.AIR.defaultBlockState());
                }
            }
            BlockState under = level.getBlockState(p.set(x, newTop - 1, z));
            if (under.is(Blocks.DIRT) || under.is(Blocks.STONE) || under.is(BlockTags.BASE_STONE_OVERWORLD)) {
                set(job, p.immutable(), Blocks.GRASS_BLOCK.defaultBlockState());
            }
        } else if (ground < edgeTop - reach) {
            int newTop = edgeTop - reach;
            for (int y = ground; y < newTop; y++) {
                BlockState s = level.getBlockState(p.set(x, y, z));
                if (WorldTerrain.natural(s) || !s.getFluidState().isEmpty()) {
                    set(job, p.immutable(), y == newTop - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState());
                }
            }
            BlockState under = level.getBlockState(p.set(x, ground - 1, z));
            if (under.is(Blocks.GRASS_BLOCK) && newTop - 1 > ground - 1) {
                set(job, p.immutable(), Blocks.DIRT.defaultBlockState());
            }
        }
    }

    /** The first block above the surface a fixture stands on (a half-height surface is made a full block). */
    private static int standOn(Job job, Layout.Fixture f) {
        return standOn(job, f.x(), f.z(), f.top());
    }

    private static int standOn(Job job, int x, int z, float t) {
        if (isHalf(t)) {
            int b = (int) Math.floor(t);
            set(job, new BlockPos(x, b, z), job.palette.get("ptmuk:paving_slabs", "smooth_stone"));
            return b + 1;
        }
        return (int) t;
    }

    private static void fixture(Job job, Layout.Fixture f) {
        switch (f.type()) {
            case SIGNAL -> signal(job, f);
            case STREET_LIGHT -> streetLight(job, f);
            case GIVE_WAY_SIGN -> roadSign(job, f, "ptmuk:give_way_sign");
            case STOP_SIGN -> roadSign(job, f, "ptmuk:stop_sign");
            case NO_ENTRY_SIGN -> roadSign(job, f, "ptmuk:no_entry_sign");
            case MINI_ROUNDABOUT_SIGN -> roadSign(job, f, "ptmuk:mini_roundabout_sign");
            case CHEVRON_SIGN -> roadSign(job, f, "ptmuk:chevron_sign");
            case KEEP_LEFT_SIGN -> roadSign(job, f, "ptmuk:keep_left_sign");
            case ROUNDABOUT_AHEAD_SIGN -> roadSign(job, f, "ptmuk:roundabout_ahead_sign");
            case BELISHA_BEACON -> set(job, new BlockPos(f.x(), standOn(job, f), f.z()), with(job.palette.get("ptmuk:belisha_beacon", "lantern"),
                    "facing", Direction.fromYRot(f.rot8() * 45.0).getSerializedName()));
            default -> SiteFixtures.place(job.level, f, standOn(job, f), job.palette, (pos, state) -> set(job, pos, state));
        }
    }

    private static void streetLight(Job job, Layout.Fixture f) {
        int y0 = standOn(job, f);
        BlockState pole = job.palette.get("ptmuk:sign_pole_galvanised", "iron_bars");
        for (int k = 0; k < 5; k++) {
            set(job, new BlockPos(f.x(), y0 + k, f.z()), with(with(pole, "base", k == 0), "cap", false));
        }
        Direction facing = Direction.fromYRot(f.rot8() * 45.0);
        set(job, new BlockPos(f.x(), y0 + 5, f.z()), with(job.palette.get("ptmuk:street_light_led", "lantern"), "facing",
                facing.getSerializedName()));
    }

    /**
     * A UK sign on a galvanised pole: the plate a block towards the traffic it's for (going the
     * PTM2 way rot8), clamped to the pole behind it.
     */
    private static void roadSign(Job job, Layout.Fixture f, String id) {
        int y0 = standOn(job, f), r = f.rot8();
        BlockState pole = job.palette.get("ptmuk:sign_pole_galvanised", "iron_bars");
        for (int k = 0; k < 3; k++) {
            set(job, new BlockPos(f.x(), y0 + k, f.z()), with(with(pole, "base", k == 0), "cap", k == 2));
        }
        double a = Math.toRadians(r * 45.0);
        BlockPos at = new BlockPos(f.x() + (int) Math.round(Math.sin(a)), y0 + 2, f.z() - (int) Math.round(Math.cos(a)));
        BlockState sign = with(job.palette.get(id, "oak_sign"), "rotation", r);
        set(job, at, with(sign, "attachment", SignalAccessory.attachmentFor(job.level, at, r).getSerializedName()));
    }

    /** A London street nameplate on its posts, saying the street's name (on a slab it stands down on the slab). */
    private static void nameplate(Job job, Layout.Nameplate p) {
        BlockPos pos = new BlockPos(p.x(), (int) Math.ceil(p.top()), p.z());
        BlockState plate = job.palette.get("ptmuk:street_nameplate", "oak_sign");
        set(job, pos, with(with(plate, "facing", Direction.fromYRot(p.rot8() * 45.0).getSerializedName()), "posts", true));
        if (job.level.getBlockEntity(pos) instanceof com.ptmuk.map.NameplateBlockEntity be) {
            be.name = p.name();
            be.setChanged();
            job.level.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /**
     * A map-type direction sign: the junction drawn as it is and where each road off it leads,
     * at the bottom of the panel two blocks up, its legs down to the pavement.
     */
    private static void directionSign(Job job, Layout.DirectionSign s) {
        if (job.around == null) {
            job.around = MapPlaces.gather(job.level, s.jx(), s.jz());
        }
        List<RoadPlan.Site> sites = job.plan.sites;
        String left = destinations(job.around, sites, s, s.left()), ahead = destinations(job.around, sites, s, s.ahead());
        String right = destinations(job.around, sites, s, s.right());
        if (left.isEmpty() && ahead.isEmpty() && right.isEmpty()) {
            return;
        }
        boolean l = s.left() != null, a = s.ahead() != null, r = s.right() != null;
        SignDiagram diagram = s.roundabout() ? (a ? SignDiagram.ROUNDABOUT : SignDiagram.ROUNDABOUT_3)
                : l && r ? (a ? SignDiagram.CROSSROADS : SignDiagram.T_JUNCTION)
                : l ? (a ? SignDiagram.AHEAD_LEFT : SignDiagram.LEFT)
                : a ? SignDiagram.AHEAD_RIGHT : SignDiagram.RIGHT;
        BlockPos pos = new BlockPos(s.x(), standOn(job, s.x(), s.z(), s.top()) + 2, s.z());
        BlockState sign = job.palette.get("ptmuk:direction_sign_local", "oak_sign");
        set(job, pos, with(sign, "facing", Direction.fromYRot(s.rot8() * 45.0).getSerializedName()));
        if (job.level.getBlockEntity(pos) instanceof DirectionSignBlockEntity be) {
            be.diagram = diagram;
            be.width = l && r ? 4 : 3;
            be.height = 3;
            be.legs = true;
            be.header = "";
            be.left = left;
            be.ahead = ahead;
            be.right = right;
            be.setChanged();
            job.level.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /**
     * Where a road off a junction leads, a line or two for its arm of a direction sign: the
     * nearest PTM2 district that way (or the plan's town centre), and the nearest station; else
     * just the road's name. "That way" is within 40 degrees of the way the road heads out.
     */
    public static String destinations(MapData around, List<RoadPlan.Site> sites, Layout.DirectionSign s, Layout.Exit e) {
        if (e == null) {
            return "";
        }
        String place = null, station = null;
        double placeD = Double.MAX_VALUE, stationD = 1024;
        for (MapData.Area a : around.areas) {
            boolean here = s.jx() >= a.x0() && s.jx() <= a.x1() && s.jz() >= a.z0() && s.jz() <= a.z1();
            double d = thatWay(s, e, (a.x0() + a.x1()) / 2.0, (a.z0() + a.z1()) / 2.0);
            if (a.kind() == MapData.AreaKind.DISTRICT && !here && d < placeD) {
                place = a.name();
                placeD = d;
            }
        }
        for (RoadPlan.Site site : sites) {
            boolean here = s.jx() >= site.x0 && s.jx() <= site.x1 && s.jz() >= site.z0 && s.jz() <= site.z1;
            if (place == null && site.type == RoadPlan.SiteType.TOWN && !here
                    && thatWay(s, e, (site.x0 + site.x1) / 2.0, (site.z0 + site.z1) / 2.0) < Double.MAX_VALUE) {
                place = "Town Centre";
            }
        }
        for (MapData.Place p : around.places) {
            double d = thatWay(s, e, p.x(), p.z());
            if (p.kind() == MapData.Kind.STATION && d < stationD) {
                station = p.name();
                stationD = d;
            }
        }
        StringBuilder out = new StringBuilder();
        for (String line : new String[]{place, station}) {
            if (line != null && !line.isBlank() && out.indexOf(line) < 0) {
                out.append(out.length() > 0 ? "|" : "").append(line.strip());
            }
        }
        if (out.length() == 0 && e.road() != null && !e.road().isBlank()) {
            out.append(e.road().strip());
        }
        return out.toString();
    }

    /** How far away a point is, if it's out along a road leaving the junction (and not right by it), else MAX_VALUE. */
    private static double thatWay(Layout.DirectionSign s, Layout.Exit e, double x, double z) {
        double dx = x - s.jx(), dz = z - s.jz(), d = Math.hypot(dx, dz);
        return d > 40 && (dx * e.dx() + dz * e.dz()) / d > 0.766 ? d : Double.MAX_VALUE;
    }

    /** A black signal pole with an LED head on top facing the traffic coming up to the stop line. */
    private static void signal(Job job, Layout.Fixture f) {
        int y0 = standOn(job, f);
        BlockState pole = job.palette.get("ptmuk:signal_pole_black", "iron_bars");
        BlockState head = job.palette.get("ptmuk:led_signal", "ptm2:traffic_light");
        head = with(head, "rotation", f.rot8());
        head = with(head, "attachment", "center");
        if (f.level() == 0) {
            for (int k = 0; k < 2; k++) {
                set(job, new BlockPos(f.x(), y0 + k, f.z()), with(with(pole, "base", k == 0), "cap", false));
            }
            set(job, new BlockPos(f.x(), y0 + 2, f.z()), head);
            // the push-button unit for the crossing, at waist height on the junction side of the pole
            int r = (f.rot8() + 4) % 8;
            double a = Math.toRadians(r * 45.0);
            BlockPos at = new BlockPos(f.x() + (int) Math.round(Math.sin(a)), y0 + 1, f.z() - (int) Math.round(Math.cos(a)));
            if (job.level.getBlockState(at).isAir()) {
                BlockState button = with(job.palette.get("ptmuk:push_button_unit", "stone_button"), "rotation", r);
                set(job, at, with(button, "attachment", SignalAccessory.attachmentFor(job.level, at, r).getSerializedName()));
            }
        } else {
            // a second approach's head higher up the same pole
            set(job, new BlockPos(f.x(), y0 + 3, f.z()), with(with(pole, "base", false), "cap", false));
            set(job, new BlockPos(f.x(), y0 + 4, f.z()), head);
        }
    }

    // ------------------------------------------------------------------ undo

    private static final Deque<Restore> RESTORES = new ArrayDeque<>();

    private static final class Restore {
        final UUID player;
        final Undo undo;
        final ServerLevel level;
        int remaining, tags;

        Restore(UUID player, Undo undo, ServerLevel level) {
            this.player = player;
            this.undo = undo;
            this.level = level;
            remaining = undo.blocks.size();
        }
    }

    private static void restoreTick(MinecraftServer server) {
        Restore r = RESTORES.peek();
        if (r == null) return;
        long deadline = System.nanoTime() + 6_000_000L;
        List<Saved> blocks = r.undo.blocks;
        while (System.nanoTime() < deadline) {
            if (r.remaining > 0) {
                Saved s = blocks.get(--r.remaining);
                r.level.setBlock(s.pos(), s.state(), FLAGS);
            } else if (r.tags < blocks.size()) {
                restoreTag(r.level, blocks.get(r.tags++));
            } else {
                MapPlaces.forgetRoads(r.level, r.undo.names);
                RESTORES.removeFirst();
                ServerPlayer player = server.getPlayerList().getPlayer(r.player);
                if (player != null) {
                    player.displayClientMessage(Component.literal("Undid the last build (" + blocks.size() + " blocks)"), true);
                }
                return;
            }
        }
    }

    public static void undo(ServerPlayer player, ItemStack stack) {
        if (busy(player.getUUID())) {
            player.displayClientMessage(Component.literal("Wait for the road to finish building first"), true);
            return;
        }
        Deque<Undo> history = HISTORY.get(player.getUUID());
        if (history == null || history.isEmpty()) {
            player.displayClientMessage(Component.literal("No roads to undo"), true);
            return;
        }
        Undo undo = history.peek();
        if (!player.level().dimension().equals(undo.dimension())) {
            player.displayClientMessage(Component.literal("Return to the dimension where you built this"), true);
            return;
        }
        // Preserve subsequent edits and unrelated planners.
        if (java.util.Arrays.equals(RoadPlans.pack(RoadPlans.read(stack)), undo.after)) {
            stack.getOrCreateTag().putByteArray(RoadPlans.TAG, undo.before);
        }
        RESTORES.addLast(new Restore(player.getUUID(), history.pop(), player.serverLevel()));
        player.displayClientMessage(Component.literal("Restoring the last build..."), true);
    }

    /** Put saved blocks back, last changed first. */
    public static void restore(ServerLevel level, List<Saved> blocks) {
        for (int i = blocks.size() - 1; i >= 0; i--) {
            Saved s = blocks.get(i);
            level.setBlock(s.pos(), s.state(), FLAGS);
        }
        for (Saved s : blocks) {
            restoreTag(level, s);
        }
    }

    private static void restoreTag(ServerLevel level, Saved s) {
        if (s.nbt() == null) return;
        BlockEntity be = level.getBlockEntity(s.pos());
        if (be != null) {
            be.load(s.nbt());
            be.setChanged();
        }
    }

    /** Ground heights for the server: chunks that aren't loaded yet get loaded. */
    private static final class LoadingTerrain implements Terrain {
        private final ServerLevel level;
        private final WorldTerrain inner;
        /** Heights already read from chunks made for this build (see Waiting), by chunk. */
        private final Map<Long, int[]> known;

        LoadingTerrain(ServerLevel level, int fallback, Map<Long, int[]> known) {
            this.level = level;
            this.inner = new WorldTerrain(level, fallback);
            this.known = known;
        }

        @Override
        public int groundTop(int x, int z) {
            int[] tops = known.get(ChunkPos.asLong(x >> 4, z >> 4));
            if (tops != null) {
                return tops[(z & 15) << 4 | (x & 15)];
            }
            level.getChunk(x >> 4, z >> 4);
            return inner.groundTop(x, z);
        }
    }

    /** Finish outstanding restores before the final world save. */
    public static void finishRestores(net.minecraftforge.event.server.ServerStoppingEvent event) {
        while (!RESTORES.isEmpty()) restoreTick(event.getServer());
    }

    public static void clearServerState() {
        HISTORY.clear();
        JOBS.clear();
        WAITING.clear();
        WHOLE.clear();
        NEXT.clear();
        RESTORES.clear();
    }
}
