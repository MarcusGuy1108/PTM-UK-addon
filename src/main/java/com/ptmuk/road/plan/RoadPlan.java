package com.ptmuk.road.plan;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A road network drawn in the Road Planner: points (nodes) joined by roads (segments). A node
 * where three or more roads meet is a junction; a node can also be made a roundabout. Sites
 * (car parks, retail parks, drive-thrus) are rectangles laid out round the roads that reach
 * them. Kept as plain data so the planner screen, the item that remembers it and the server
 * builder all share it (sent between them as JSON).
 */
public final class RoadPlan {
    public enum Junction {
        /** Give way where 3+ roads meet, nothing special otherwise. */
        AUTO("Automatic"),
        GIVE_WAY("Give way"),
        STOP("Stop"),
        MINI_ROUNDABOUT("Mini roundabout"),
        ROUNDABOUT("Roundabout"),
        SIGNALS("Traffic lights"),
        /** A slip road joining or leaving the side of another road without a junction across it. */
        MERGE("Slip road merge");

        public final String title;

        Junction(String title) {
            this.title = title;
        }
    }

    public static final class Node {
        public int id;
        /** Position in blocks; the middle of a block is x + 0.5. */
        public double x, z;
        /** Height of the road surface here, or NaN to take it from the ground. */
        public double y = Double.NaN;
        public Junction junction = Junction.AUTO;
        /** Roundabout: outer radius of the circulating carriageway (0 = sized to the roads). */
        public int radius;
        /** Roundabout: stretched into an oval, this far each way from the middle along `axis` (radians in x, z); 0 = round. */
        public double stretch, axis;
        /** Roundabout: lanes round it (2: a lane line round the middle, two lanes of traffic). */
        public int ringLanes;
        /** A road's end with a turning circle (a close's). */
        public boolean turning;
        /** Give way / stop junctions: the two roads that carry straight on (segment ids), or -1 to choose. */
        public int majorA = -1, majorB = -1;
        /** A road's end where an old road carries on as it is (followed only this far): nothing is built across or past it. */
        public boolean open;
        public boolean built;
    }

    public static final class Segment {
        public int id;
        public int a, b;
        /** How far the middle of the road is pushed sideways from a straight line (+ = to the left going a to b). */
        public double bend;
        public RoadStyle style = RoadStyle.mainRoad();
        public boolean built;
        /** The road's real name, from a map import (it goes on the world map when built). */
        public String name = "";
        /** It goes under the roads crossing it: they're raised over it on bridges. */
        public boolean under;
    }

    public enum SiteType {
        CAR_PARK("Car park"),
        RETAIL_PARK("Retail park"),
        DRIVE_THRU("Drive-thru"),
        PARADE("Shop parade"),
        TERRACES("Terraced houses"),
        SEMIS("Semi-detached houses"),
        DETACHED("Detached houses"),
        CIVIC("Church, pub and surgery"),
        /** Not built itself: laid out into roads and the sites above (TownLayout). */
        TOWN("Town"),
        /** Grass level with the roads and buildings round it, filling whatever they leave. */
        GREEN("Green space"),
        /** Left as it is: a town lays nothing out here and the builder doesn't touch the ground. */
        KEEP_CLEAR("Keep clear"),
        /** Not built itself: a part of a town drawn before it's laid out, saying what goes there (District). */
        DISTRICT("District"),
        FLATS("Block of flats"), WINGS("Custom flats"), HOUSE("Custom house");

        public final String title;

        SiteType(String title) {
            this.title = title;
        }

        /** Laid out on the ground itself (a road ending at it meets it level); not a town, green or area kept clear. */
        public boolean ground() {
            return this != TOWN && this != GREEN && this != KEEP_CLEAR && this != DISTRICT;
        }
    }

    /** What a district of a town is (a District site over it, drawn before the town is laid out). */
    public enum District {
        /** Shops along all its streets (high street style), a church, pub and surgery at its ends. */
        HIGH_STREET("High street"),
        /** Houses only (which, the site's houses). */
        HOUSES("Houses"),
        /** The town's main road runs through it; its own streets are main roads. */
        MAIN_ROAD("Main road"),
        /** A retail park and its car park, with a road in. */
        SHOPPING("Shopping"),
        /** Grass and trees: no streets or buildings. */
        PARK("Park"),
        /** A dual carriageway across it (ready to carry on out of town) with a roundabout the town's roads join. */
        JUNCTION("Motorway junction"),
        /** A dual carriageway along it, carrying on out of town at both ends, with a roundabout every so often for roads into town. */
        BYPASS("Bypass");

        public final String title;

        District(String title) {
            this.title = title;
        }

        /** Streets keep out of it (it's one thing laid out on its own, or nothing). */
        public boolean whole() {
            return this == SHOPPING || this == PARK || this == JUNCTION || this == BYPASS;
        }
    }

    /**
     * A bus stop at the kerb of a road: so far along it (0 to 1, a to b), on its left (+1, the side
     * traffic going a to b keeps to) or right (-1): the yellow bus stop box and a PTM2 transport
     * point in the kerb lane, the flag and a shelter on the pavement, a PTM2 stop named after it.
     */
    public static final class BusStop {
        public int id;
        public int segment;
        public double at = 0.5;
        public int side = 1;
        public String name = "";
        public boolean shelter = true;
        public boolean built;
    }

    /** What kind of pedestrian crossing: a zebra, one with lights (a pelican or puffin), or plain (dropped kerbs and tactile paving). */
    public enum CrossingType { ZEBRA, SIGNALS, PLAIN }

    /** A pedestrian crossing at a real spot along a road (0 to 1, a to b): from a map, where it's mapped. */
    public static final class Crossing {
        public int id;
        public int segment;
        public double at = 0.5;
        public CrossingType type = CrossingType.PLAIN;
        public boolean built;
    }

    public Crossing addCrossing(int segment, double at, CrossingType type) {
        Crossing c = new Crossing();
        c.id = nextId++;
        c.segment = segment;
        c.at = Math.max(0.05, Math.min(0.95, at));
        c.type = type;
        crossings.add(c);
        return c;
    }

    public BusStop addBusStop(int segment, double at, int side, String name) {
        BusStop b = new BusStop();
        b.id = nextId++;
        b.segment = segment;
        b.at = Math.max(0.05, Math.min(0.95, at));
        b.side = side >= 0 ? 1 : -1;
        b.name = name == null ? "" : name;
        busStops.add(b);
        return b;
    }

    /** A rectangle of ground laid out as a car park, a retail park or a drive-thru. */
    public static final class Site {
        public int id;
        public SiteType type = SiteType.CAR_PARK;
        /** Corners in blocks, both inclusive. */
        public int x0, z0, x1, z1;
        /** Height of the surface, or NaN to take it from the ground. */
        public double y = Double.NaN;
        /** The side facing the road (0 south, 1 west, 2 north, 3 east), or -1 for the side a road reaches. */
        public int front = -1;
        /** Bays in rows towards the front (aisles run front to back), across it, or -1 to choose. */
        public int rows = -1;
        public int disabled = 2, parentChild = 2, ev = 2;
        /** 0 no trees, 1 at the row ends, 2 also every few bays along the rows. */
        public int trees = 1;
        public boolean lights = true;
        public Boolean forecourt;
        public int design;
        /** Retail park: how many shop units (0 = as many as fit) and how deep they are. */
        public int units, unitDepth = 28;
        public boolean canopy = true;
        /** Which made-up brand names to use (cycled). */
        public int brand;
        /** Town: a main road through it, shops along its middle, a church, pub and surgery, and which houses (0 terraces, 1 semis, 2 detached, 3 a mix, 4 flats). */
        public boolean mainRoad = true, highStreet = true, civic = true;
        public int houses = 3;
        /** Town: kerbs on its roads, and winding streets (else a grid). */
        public boolean kerbs = true, winding = true;
        /** District: what this part of the town is. */
        public District district = District.HIGH_STREET;
        /** A town drawn as an outline: its corners as x, z, x, z... (the site's box is round it); null for the box itself. */
        public int[] outline;
        public boolean built;

        public int width() {
            return x1 - x0 + 1;
        }

        public int depth() {
            return z1 - z0 + 1;
        }

        public boolean contains(double x, double z) {
            return x >= x0 && x < x1 + 1 && z >= z0 && z < z1 + 1;
        }

        /** In the site: inside its outline if it has one, else in its box. */
        public boolean inOutline(double x, double z) {
            if (outline == null) {
                return contains(x, z);
            }
            boolean in = false;
            for (int i = 0, j = outline.length - 2; i < outline.length; j = i, i += 2) {
                double xi = outline[i], zi = outline[i + 1], xj = outline[j], zj = outline[j + 1];
                if ((zi > z) != (zj > z) && x < (xj - xi) * (z - zi) / (zj - zi) + xi) {
                    in = !in;
                }
            }
            return in;
        }

        /** Which blocks of the box are in the outline (each block by its middle), row by row; all of them without one. */
        public boolean[] mask() {
            int w = width(), h = depth();
            boolean[] m = new boolean[w * h];
            if (outline == null) {
                java.util.Arrays.fill(m, true);
                return m;
            }
            double[] xs = new double[outline.length / 2];
            for (int z = 0; z < h; z++) {
                double zc = z0 + z + 0.5;
                int k = 0;
                for (int i = 0, j = outline.length - 2; i < outline.length; j = i, i += 2) {
                    double xi = outline[i], zi = outline[i + 1], xj = outline[j], zj = outline[j + 1];
                    if ((zi > zc) != (zj > zc)) {
                        xs[k++] = xi + (zc - zi) * (xj - xi) / (zj - zi);
                    }
                }
                java.util.Arrays.sort(xs, 0, k);
                for (int p = 0; p + 1 < k; p += 2) {
                    int a = Math.max(0, (int) Math.ceil(xs[p] - 0.5 - x0)), b = Math.min(w - 1, (int) Math.floor(xs[p + 1] - 0.5 - x0));
                    for (int x = a; x <= b; x++) {
                        m[z * w + x] = true;
                    }
                }
            }
            return m;
        }

        /** Move the site (and its outline) by dx, dz. */
        public void shift(int dx, int dz) {
            x0 += dx;
            x1 += dx;
            z0 += dz;
            z1 += dz;
            if (outline != null) {
                for (int i = 0; i < outline.length; i += 2) {
                    outline[i] += dx;
                    outline[i + 1] += dz;
                }
            }
        }
    }

    /**
     * A real map (an OpenStreetMap export) laid over the plan: which file, the point of it that
     * sits at block x, z, the scale, how far its buildings are nudged to line up with the roads,
     * and which ids its roads were given (so they can be taken out again).
     */
    public static final class MapImport {
        /** Our main road's 6-block lanes against a real 3.3 m lane: 1.8 blocks a metre. */
        public static final double SCALE = 6 / 3.3;

        public String file;
        public double lat0, lon0;
        public int x, z;
        public double scale = SCALE;
        public int nudgeX, nudgeZ;
        public int firstId, lastId;
        public boolean guides = true;
        /** Build the map's buildings (from their outlines) along with the roads. */
        public boolean buildings;
        /** Squares (x0, z0, x1, z1) whose buildings are built: a building is in the one its middle is in. */
        public List<int[]> builtAreas = new ArrayList<>();
        /**
         * The map in sections, each the size of the first (its south-west corner and size in degrees):
         * the sections brought in, as how many east and north of the first (see Extend in the planner).
         */
        public double south, west, tileLat, tileLon;
        public List<int[]> sections = new ArrayList<>();

        /** A section's area: south, west, north, east (degrees). */
        public double[] section(int i, int j) {
            return new double[]{south + j * tileLat, west + i * tileLon, south + (j + 1) * tileLat, west + (i + 1) * tileLon};
        }

        /** A section's area in blocks: x0, z0, x1, z1. */
        public double[] sectionBlocks(int i, int j) {
            double[] b = section(i, j);
            return new double[]{x(b[1]), z(b[2]), x(b[3]), z(b[0])};
        }

        public boolean hasSection(int i, int j) {
            return sections.stream().anyMatch(s -> s.length == 2 && s[0] == i && s[1] == j);
        }

        /** The map's files: the first section's own, the rest named after it (file_i_j.osm). */
        public List<String> files() {
            List<String> out = new ArrayList<>();
            String stem = file.toLowerCase(java.util.Locale.ROOT).endsWith(".osm") ? file.substring(0, file.length() - 4) : file;
            for (int[] s : sections) {
                if (s.length == 2) {
                    out.add(s[0] == 0 && s[1] == 0 ? file : stem + "_" + s[0] + "_" + s[1] + ".osm");
                }
            }
            return out.isEmpty() ? List.of(file) : out;
        }

        public boolean buildingsBuilt(double x, double z) {
            for (int[] a : builtAreas) {
                if (a != null && a.length == 4 && x >= a[0] && x < a[2] && z >= a[1] && z < a[3]) {
                    return true;
                }
            }
            return false;
        }

        private double perLat() {
            double p = Math.toRadians(lat0);
            return 111132.92 - 559.82 * Math.cos(2 * p) + 1.175 * Math.cos(4 * p);
        }

        private double perLon() {
            double p = Math.toRadians(lat0);
            return 111412.84 * Math.cos(p) - 93.5 * Math.cos(3 * p);
        }

        /** Where a real place lands, in blocks (north stays north). */
        public double x(double lon) {
            return x + (lon - lon0) * perLon() * scale;
        }

        public double z(double lat) {
            return z - (lat - lat0) * perLat() * scale;
        }

        /** The real place at block x (or z): the other way round. */
        public double lon(double bx) {
            return lon0 + (bx - x) / (perLon() * scale);
        }

        public double lat(double bz) {
            return lat0 - (bz - z) / (perLat() * scale);
        }

        public boolean owns(int id) {
            return id >= firstId && id <= lastId;
        }
    }

    public List<Node> nodes = new ArrayList<>();
    public List<Segment> segments = new ArrayList<>();
    public List<Site> sites = new ArrayList<>();
    public List<BusStop> busStops = new ArrayList<>();
    public List<Crossing> crossings = new ArrayList<>();
    public MapImport map;
    /** Where Build was pressed from: a big plan is built a part at a time starting round here (NaN: round the player). */
    public double buildX = Double.NaN, buildZ = Double.NaN;
    public int nextId = 1;

    private static final Gson GSON = new GsonBuilder().serializeSpecialFloatingPointValues().create();

    public String toJson() {
        return GSON.toJson(this);
    }

    public static RoadPlan fromJson(String json) {
        if (json == null || json.isEmpty()) {
            return new RoadPlan();
        }
        try {
            RoadPlan p = GSON.fromJson(json, RoadPlan.class);
            return p == null ? new RoadPlan() : p.tidy();
        } catch (RuntimeException e) {
            return new RoadPlan();
        }
    }

    /** Most corners a drawn outline keeps (it's checked for every block of a town). */
    public static final int MAX_OUTLINE = 400;
    /** A plan reaching further than this either way is laid out (previewed and built) a part at a time. */
    public static final int WHOLE = 1400;
    /** Half the width of a part: the Road Planner's map round you. */
    public static final int PART = 392;
    /** How far the roads past a part's own come along with it. */
    private static final double STUB = 48;

    /** Building a big plan a part at a time: how many parts so far (on the server). */
    public transient int partsBuilt;

    /** In a part: the roads and points it builds (the rest is there for their junctions). Null in a whole plan. */
    public transient Set<Integer> ownSegments, ownNodes;

    /** Whether the plan reaches too far to lay out in one go. */
    public boolean tooBig() {
        double x0 = Double.MAX_VALUE, z0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, z1 = -Double.MAX_VALUE;
        for (Node n : nodes) {
            x0 = Math.min(x0, n.x);
            z0 = Math.min(z0, n.z);
            x1 = Math.max(x1, n.x);
            z1 = Math.max(z1, n.z);
        }
        for (Site st : sites) {
            x0 = Math.min(x0, st.x0);
            z0 = Math.min(z0, st.z0);
            x1 = Math.max(x1, st.x1);
            z1 = Math.max(z1, st.z1);
        }
        return x1 - x0 > WHOLE || z1 - z0 > WHOLE;
    }

    /**
     * The part of the plan round (cx, cz), half each way, as a plan of its own (a copy, ids kept):
     * every point inside with all its roads, and the sites reaching in. The far ends of those roads
     * and the first stretch of the other roads meeting there come too (open ends, so they stop
     * short without a kerb across them), so the junctions are laid out right, but count as built:
     * they're built with their own part.
     */
    public RoadPlan part(double cx, double cz, double half) {
        Set<Integer> inner = new HashSet<>(), own = new HashSet<>(), ends = new HashSet<>(), context = new HashSet<>();
        for (Node n : nodes) {
            if (Math.abs(n.x + 0.5 - cx) <= half && Math.abs(n.z + 0.5 - cz) <= half) {
                inner.add(n.id);
            }
        }
        for (Segment sg : segments) {
            if (inner.contains(sg.a) || inner.contains(sg.b)) {
                own.add(sg.id);
                ends.add(sg.a);
                ends.add(sg.b);
            }
        }
        for (Segment sg : segments) {
            if (!own.contains(sg.id) && (ends.contains(sg.a) && !inner.contains(sg.a) || ends.contains(sg.b) && !inner.contains(sg.b))) {
                context.add(sg.id);
            }
        }
        RoadPlan p = new RoadPlan();
        p.map = map;
        p.nextId = nextId;
        Set<Integer> keep = new HashSet<>(ends);
        for (Segment sg : segments) {
            if (own.contains(sg.id) || context.contains(sg.id)) {
                p.segments.add(sg);
                keep.add(sg.a);
                keep.add(sg.b);
            }
        }
        for (Node n : nodes) {
            if (keep.contains(n.id) || inner.contains(n.id)) {
                p.nodes.add(n);
            }
        }
        for (Site st : sites) {
            if (st.x1 >= cx - half && st.x0 <= cx + half && st.z1 >= cz - half && st.z0 <= cz + half) {
                p.sites.add(st);
            }
        }
        for (BusStop b : busStops) {
            if (own.contains(b.segment) || context.contains(b.segment)) {
                p.busStops.add(b);
            }
        }
        for (Crossing x : crossings) {
            if (own.contains(x.segment) || context.contains(x.segment)) {
                p.crossings.add(x);
            }
        }
        RoadPlan c = p.copy();
        for (Node n : c.nodes) {
            n.built |= !inner.contains(n.id);
        }
        for (Segment sg : c.segments) {
            sg.built |= context.contains(sg.id);
            int far = ends.contains(sg.a) ? sg.b : sg.a;
            if (context.contains(sg.id) && !ends.contains(far)) {
                // cut short: its far point would have only some of its roads here and be laid out wrong
                Node near = c.node(far == sg.b ? sg.a : sg.b), f = c.node(far);
                double k = Math.min(1, STUB / Math.max(1, Math.hypot(f.x - near.x, f.z - near.z)));
                Node stub = c.addNode(Math.floor(near.x + (f.x - near.x) * k), Math.floor(near.z + (f.z - near.z) * k));
                stub.open = true;
                stub.built = true;
                if (far == sg.b) {
                    sg.b = stub.id;
                } else {
                    sg.a = stub.id;
                }
                sg.bend = 0;
            }
        }
        Set<Integer> used = new HashSet<>();
        for (Segment sg : c.segments) {
            used.add(sg.a);
            used.add(sg.b);
        }
        c.nodes.removeIf(n -> !used.contains(n.id) && !inner.contains(n.id));
        c.ownSegments = own;
        c.ownNodes = inner;
        return c;
    }

    /** What a part (see part) has built, marked built here too, with the heights it fixed. */
    public void builtFrom(RoadPlan part) {
        for (Node n : part.nodes) {
            Node m = node(n.id);
            if (m != null && Double.isNaN(m.y)) {
                m.y = n.y;
            }
            if (m != null && part.ownNodes.contains(n.id)) {
                m.built = true;
            }
        }
        for (Segment sg : part.segments) {
            Segment m = segment(sg.id);
            if (m != null && part.ownSegments.contains(sg.id)) {
                m.built = true;
            }
        }
        for (Site st : part.sites) {
            Site m = site(st.id);
            if (m != null) {
                m.built = true;
                m.y = Double.isNaN(m.y) ? st.y : m.y;
            }
        }
        for (BusStop b : part.busStops) {
            for (BusStop m : busStops) {
                if (m.id == b.id && part.ownSegments.contains(b.segment)) {
                    m.built = true;
                }
            }
        }
        for (Crossing x : crossings) {
            x.built |= part.ownSegments.contains(x.segment);
        }
        if (map != null && part.map != null) {
            map.builtAreas = part.map.builtAreas;
        }
    }

    public RoadPlan copy() {
        return fromJson(toJson());
    }

    /** Drop roads whose ends no longer exist and make sure nothing is null. */
    public RoadPlan tidy() {
        if (nodes == null) {
            nodes = new ArrayList<>();
        }
        if (map != null && map.builtAreas == null) {
            map.builtAreas = new ArrayList<>();
        }
        if (map != null && map.sections == null) {
            map.sections = new ArrayList<>();
        }
        if (segments == null) {
            segments = new ArrayList<>();
        }
        if (sites == null) {
            sites = new ArrayList<>();
        }
        if (busStops == null) {
            busStops = new ArrayList<>();
        }
        if (crossings == null) {
            crossings = new ArrayList<>();
        }
        for (Crossing x : crossings) {
            nextId = Math.max(nextId, x.id + 1);
        }
        for (BusStop b : busStops) {
            nextId = Math.max(nextId, b.id + 1);
        }
        nodes.removeIf(n -> n == null);
        sites.removeIf(st -> st == null || st.type == null);
        for (Site st : sites) {
            int ax = Math.min(st.x0, st.x1), bx = Math.max(st.x0, st.x1), az = Math.min(st.z0, st.z1), bz = Math.max(st.z0, st.z1);
            st.x0 = ax;
            st.x1 = bx;
            st.z0 = az;
            st.z1 = bz;
            if (st.outline != null && (st.outline.length < 6 || st.outline.length % 2 != 0 || st.outline.length > 2 * MAX_OUTLINE)) {
                st.outline = null;
            }
            nextId = Math.max(nextId, st.id + 1);
        }
        segments.removeIf(s -> s == null || node(s.a) == null || node(s.b) == null || s.a == s.b);
        for (Node n : nodes) {
            if (n.junction == null) {
                n.junction = Junction.AUTO;
            }
            nextId = Math.max(nextId, n.id + 1);
        }
        for (Segment s : segments) {
            if (s.style == null) {
                s.style = RoadStyle.mainRoad();
            }
            if (s.style.centre == null) {
                s.style.centre = RoadStyle.Centre.DASHED;
            }
            if (s.style.yellow == null) {
                s.style.yellow = s.style.doubleYellow ? RoadStyle.Yellow.DOUBLE : RoadStyle.Yellow.NONE;
            }
            if (s.style.footSurface == null || s.style.footSurface.isEmpty()) {
                s.style.footSurface = RoadStyle.FOOTWAYS.get(0);
            }
            nextId = Math.max(nextId, s.id + 1);
        }
        return this;
    }

    public Node node(int id) {
        for (Node n : nodes) {
            if (n.id == id) {
                return n;
            }
        }
        return null;
    }

    public Segment segment(int id) {
        for (Segment s : segments) {
            if (s.id == id) {
                return s;
            }
        }
        return null;
    }

    public Site site(int id) {
        for (Site s : sites) {
            if (s.id == id) {
                return s;
            }
        }
        return null;
    }

    public Site addSite(SiteType type, int x0, int z0, int x1, int z1) {
        Site s = new Site();
        s.id = nextId++;
        s.type = type;
        s.x0 = Math.min(x0, x1);
        s.x1 = Math.max(x0, x1);
        s.z0 = Math.min(z0, z1);
        s.z1 = Math.max(z0, z1);
        sites.add(s);
        return s;
    }

    public List<Segment> segmentsAt(int nodeId) {
        List<Segment> out = new ArrayList<>();
        for (Segment s : segments) {
            if (s.a == nodeId || s.b == nodeId) {
                out.add(s);
            }
        }
        return out;
    }

    public Node addNode(double x, double z) {
        Node n = new Node();
        n.id = nextId++;
        n.x = x;
        n.z = z;
        nodes.add(n);
        return n;
    }

    public Segment addSegment(int a, int b, RoadStyle style) {
        Segment s = new Segment();
        s.id = nextId++;
        s.a = a;
        s.b = b;
        s.style = style.copy();
        segments.add(s);
        return s;
    }

    /** Remove a node and every road joined to it. */
    public void removeNode(int id) {
        segments.removeIf(s -> s.a == id || s.b == id);
        nodes.removeIf(n -> n.id == id);
    }

    /** Remove a road, and any end left with no roads. */
    public void removeSegment(int id) {
        Segment s = segment(id);
        if (s == null) {
            return;
        }
        segments.remove(s);
        busStops.removeIf(b -> b.segment == id);
        crossings.removeIf(x -> x.segment == id);
        for (int end : new int[]{s.a, s.b}) {
            if (segmentsAt(end).isEmpty()) {
                nodes.removeIf(n -> n.id == end);
            }
        }
    }

    /** Mark everything touching this node as needing building again. */
    public void touch(int nodeId) {
        Node n = node(nodeId);
        if (n != null) {
            n.built = false;
        }
        for (Segment s : segmentsAt(nodeId)) {
            s.built = false;
            for (int end : new int[]{s.a, s.b}) {
                Node e = node(end);
                if (e != null) {
                    e.built = false;
                }
            }
        }
    }
}
