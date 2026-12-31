package com.ptmuk.road;

import com.ptmuk.building.PrefabCatalog;
import com.ptmuk.road.layout.SiteFrame;
import com.ptmuk.road.layout.SiteLayout;
import com.ptmuk.road.plan.RoadPlan;
import com.ptmuk.road.plan.RoadStyle;
import java.util.List;
import com.ptmuk.network.ConstructionMessage.Action;
import com.ptmuk.road.layout.TownLayout;
import com.ptmuk.road.plan.RoadPlan.SiteType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;


/** Short, server-side surveys on a blank planner. No terrain changes until confirmation. */
public final class FieldPlanner {
    public static final String KEY = "fieldSurvey";

    public static String mark(ServerPlayer player, InteractionHand hand, BlockPos pos) {
        return survey(player, hand, pos, null);
    }

    public static String review(ServerPlayer player, InteractionHand hand, Action action) {
        return survey(player, hand, null, action);
    }

    private static String survey(ServerPlayer player, InteractionHand hand, BlockPos pos, Action action) {
        boolean confirm = action == Action.BUILD;
        ItemStack stack = player.getItemInHand(hand);
        if (!RoadPlannerItem.allowed(player)) return "Creative only";
        if (RoadBuilder.busy(player.getUUID())) return "Wait for construction to finish";
        var settings = ConstructionTool.Settings.read(stack);
        RoadPlan plan = new RoadPlan();
        CompoundTag tag = stack.getOrCreateTag();
        String dim = player.level().dimension().location().toString();
        CompoundTag mark = tag.getCompound(KEY);
        if (!dim.equals(mark.getString("dimension"))) {
            if (action != null) return "Return to the marked dimension";
            mark = new CompoundTag();
            mark.putString("dimension", dim);
            mark.putLong("start", pos.asLong());
            mark.putLongArray("points", new long[]{pos.asLong()});
            mark.putBoolean("building", settings.buildings());
            mark.putLong("id", player.getRandom().nextLong());
            mark.putInt("front", player.getDirection().getOpposite().get2DDataValue());
            tag.put(KEY, mark);
            if (settings.polygon()) return "Mark each corner, then Shift + right-click";
            return settings.title() + (settings.buildings() ? " - mark the opposite corner" : " - mark the end");
        }
        long[] points = mark.getLongArray("points");
        if (points.length == 0) points = new long[]{mark.getLong("start")};
        if (points.length > 24) return "Clear marks first";
        if (action == Action.BACK) {
            mark.remove("end");
            mark.remove("boxes");
            mark.remove("streets");
            mark.remove("summary");
            mark.putLong("id", player.getRandom().nextLong());
            if (points.length == 1) tag.remove(KEY);
            else mark.putLongArray("points", java.util.Arrays.copyOf(points, points.length - 1));
            return "Removed last point";
        }
        if (confirm != mark.contains("end")) return "Review your marks";
        if (pos != null) {
            if (points.length >= 24) return "Limit of 24 points";
            points = java.util.Arrays.copyOf(points, points.length + 1);
            points[points.length - 1] = pos.asLong();
        }
        BlockPos a = BlockPos.of(points[0]), b = BlockPos.of(points[points.length-1]);
        int x0 = a.getX(), x1 = x0, z0 = a.getZ(), z1 = z0;
        int[] outline = new int[2 * points.length];
        int limit = settings.buildings() && settings.type() == SiteType.TOWN ? 280 : 128;
        for (int i = 0; i < points.length; i++) {
            BlockPos p = BlockPos.of(points[i]);
            if (p.distSqr(a) > limit * limit || player.distanceToSqr(p.getCenter()) > (limit+16)*(limit+16))
                return "Keep marks within " + limit + " blocks";
            int x = p.getX(), z = p.getZ();
            for (int j = 0; j < i; j++)
                if (outline[2*j] == x && outline[2*j+1] == z) return "Point already marked";
            outline[2*i] = x;
            outline[2*i+1] = z;
            x0 = Math.min(x0,x); x1 = Math.max(x1,x);
            z0 = Math.min(z0,z); z1 = Math.max(z1,z);
        }
        if (settings.polygon()) {
            if (pos != null) {
                mark.putLongArray("points", points);
                mark.putLong("id", player.getRandom().nextLong());
                return points.length + " corners / Shift + right-click to preview";
            }
            if (points.length < 3) return "Mark at least three corners";
            for (int i = 0; i < outline.length; i += 2) {
                int k = (i+2) % outline.length;
                for (int j = i+4; j < outline.length; j += 2) {
                    int l = (j+2) % outline.length;
                    if (l != i && java.awt.geom.Line2D.linesIntersect(outline[i],outline[i+1],outline[k],outline[k+1],
                            outline[j],outline[j+1],outline[l],outline[l+1])) return "Outline crosses itself";
                }
            }
        } else if (points.length != 2) return "Mark two points";
        String summary;
        if (settings.buildings()) {
            var site = plan.addSite(settings.type(), x0, z0, x1, z1);
            if (site.width() > 200 || site.depth() > 200) return "Maximum side is 200 blocks";
            if (settings.polygon()) site.outline = outline;
            site.design = site.brand = settings.option();
            site.lights = settings.lights();
            site.trees = settings.trees();
            site.forecourt = settings.parking();
            site.front = Math.floorMod(mark.getInt("front"), 4);
            var frame = new SiteFrame(site.x0, site.z0, site.x1, site.z1, site.front);
            if (site.type == SiteType.TOWN) {
                site.houses = new int[]{3,3,0,2,4}[settings.option()];
                site.winding = settings.option() == 1 || settings.polygon();
                site.civic = site.highStreet = settings.parking();
                String result = TownLayout.layOut(plan, site, net.minecraft.util.RandomSource.create(points[0]));
                if (site.type == SiteType.TOWN) return result;
                for (var segment : plan.segments) segment.style.lights = settings.lights();
                for (var plot : plan.sites) plot.lights = settings.lights();
                summary = result.replace(" Press Build.", "");
            } else {
                var layout = new SiteLayout(site, frame, List.of());
                if (layout.warning != null) return layout.warning;
                if (site.type == SiteType.CAR_PARK && layout.bayCount() == 0) return "Mark a larger car park";
                if (site.type == SiteType.WINGS && layout.buildings.size() > 16) return "Use at most 16 bays per build";
                summary = frame.width() + " x " + frame.depth() + " / " + layout.buildings.size() + " units / " + layout.bayCount() + " bays";
                if (settings.outline() && !settings.polygon()) {
                    var street = RoadStyle.residential();
                    street.lights = settings.lights();
                    int offset = -(int)Math.ceil(street.halfOuter()) - 1;
                    int last = frame.width()-1;
                    var left = plan.addNode(frame.x(0,offset)+.5, frame.z(0,offset)+.5);
                    var right = plan.addNode(frame.x(last,offset)+.5, frame.z(last,offset)+.5);
                    plan.addSegment(left.id,right.id,street);
                }
                int[] boxes = new int[5 * layout.buildings.size()];
                int i = 0;
                for (var building : layout.buildings) {
                    boxes[i++] = frame.x(building.u0(), building.v0());
                    boxes[i++] = frame.z(building.u0(), building.v0());
                    boxes[i++] = frame.x(building.u1(), building.v1());
                    boxes[i++] = frame.z(building.u1(), building.v1());
                    boxes[i++] = switch (building.kind()) {
                        case "home" -> (building.brand() & 15)*5+2;
                        case "prefab" -> PrefabCatalog.get(SiteLayout.UNITS.get(building.brand())).height();
                        default -> 9;
                    };
                }
                mark.putIntArray("boxes", boxes);
            }
        } else {
            double length = Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
            if (length < 12) return "Mark a road at least 12 blocks long";
            var start = plan.addNode(a.getX() + .5, a.getZ() + .5);
            var end = plan.addNode(b.getX() + .5, b.getZ() + .5);
            plan.addSegment(start.id, end.id, settings.style());
            summary = Math.round(length) + " blocks / " + settings.title();
        }
        if (!confirm) {
            int[] streets = new int[plan.segments.size()*5];
            int index = 0;
            for (var segment : plan.segments) {
                var from = plan.node(segment.a);
                var to = plan.node(segment.b);
                streets[index++] = (int)Math.floor(from.x);
                streets[index++] = (int)Math.floor(from.z);
                streets[index++] = (int)Math.floor(to.x);
                streets[index++] = (int)Math.floor(to.z);
                streets[index++] = (int)Math.ceil(segment.style.halfOuter());
            }
            mark.putIntArray("streets", streets);
            mark.putLongArray("points", points);
            mark.putLong("id", player.getRandom().nextLong());
            mark.putLong("end", b.asLong());
            mark.putString("summary", summary);
            return summary + " / Shift + right-click to review";
        }
        tag.remove(KEY);

        RoadBuilder.start(player, hand, plan);
        return "Submitted " + summary;
    }
}
