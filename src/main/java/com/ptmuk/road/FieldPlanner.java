package com.ptmuk.road;

import com.ptmuk.building.PrefabCatalog;
import com.ptmuk.road.layout.SiteFrame;
import com.ptmuk.road.layout.SiteLayout;
import com.ptmuk.road.plan.RoadPlan;
import com.ptmuk.road.plan.RoadStyle;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;


/** Short, server-side surveys on a blank planner. No terrain changes until confirmation. */
public final class FieldPlanner {
    public static final String KEY = "fieldSurvey";

    public static String click(ServerPlayer player, InteractionHand hand, BlockPos pos, boolean confirm) {
        ItemStack stack = player.getItemInHand(hand);
        if (!RoadPlannerItem.allowed(player)) return "Creative only";
        if (RoadBuilder.busy(player.getUUID())) return "Wait for construction to finish";
        var settings = ConstructionTool.Settings.read(stack);
        RoadPlan plan = new RoadPlan();
        CompoundTag tag = stack.getOrCreateTag();
        String dim = player.level().dimension().location().toString();
        CompoundTag mark = tag.getCompound(KEY);
        if (!dim.equals(mark.getString("dimension"))) {
            if (confirm) return "Return to the marked dimension";
            mark = new CompoundTag();
            mark.putString("dimension", dim);
            mark.putLong("start", pos.asLong());
            mark.putBoolean("building", settings.buildings());
            mark.putLong("id", player.getRandom().nextLong());
            mark.putInt("front", player.getDirection().getOpposite().get2DDataValue());
            tag.put(KEY, mark);
            return settings.title() + (settings.buildings() ? " - mark the opposite corner" : " - mark the end");
        }
        if (confirm != mark.contains("end")) return "Open the tool menu to confirm";
        BlockPos a = BlockPos.of(mark.getLong("start"));
        BlockPos b = confirm ? BlockPos.of(mark.getLong("end")) : pos;
        if (a.distSqr(b) > 128 * 128 || player.distanceToSqr(a.getCenter()) > 144 * 144
                || player.distanceToSqr(b.getCenter()) > 144 * 144) return "Keep both marks within 128 blocks";
        String summary;
        if (settings.buildings()) {
            var site = plan.addSite(ConstructionTool.SITES.get(settings.site()), a.getX(), a.getZ(), b.getX(), b.getZ());
            site.lights = settings.lights();
            site.trees = settings.trees();
            site.forecourt = settings.parking();
            site.front = Math.floorMod(mark.getInt("front"), 4);
            var frame = new SiteFrame(site.x0, site.z0, site.x1, site.z1, site.front);
            var layout = new SiteLayout(site, frame, List.of());
            if (layout.warning != null) return layout.warning;
            if (site.type == RoadPlan.SiteType.CAR_PARK && layout.bayCount() == 0) return "Mark a larger car park";
            summary = frame.width() + " x " + frame.depth() + " / " + layout.buildings.size() + " buildings";
            if (!confirm) {
                int[] boxes = new int[5 * layout.buildings.size()];
                int i = 0;
                for (var building : layout.buildings) {
                    boxes[i++] = frame.x(building.u0(), building.v0());
                    boxes[i++] = frame.z(building.u0(), building.v0());
                    boxes[i++] = frame.x(building.u1(), building.v1());
                    boxes[i++] = frame.z(building.u1(), building.v1());
                    boxes[i++] = PrefabCatalog.get(SiteLayout.UNITS.get(building.brand())).height();
                }
                mark.putIntArray("boxes", boxes);
                summary += " / " + layout.bayCount() + " bays";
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
            mark.putLong("end", b.asLong());
            mark.putString("summary", summary);
            return summary + " / Shift + right-click to review";
        }
        tag.remove(KEY);

        RoadBuilder.start(player, hand, plan);
        return "Submitted " + summary;
    }
}
