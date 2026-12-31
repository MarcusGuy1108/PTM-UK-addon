package com.ptmuk.client.road;

import com.mojang.math.Axis;
import com.ptmuk.PtmUk;
import com.ptmuk.road.FieldPlanner;
import com.ptmuk.road.ConstructionTool;
import com.ptmuk.road.plan.RoadStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The first mark follows the crosshair until the second click locks the survey. */
@Mod.EventBusSubscriber(modid = PtmUk.MOD_ID, value = Dist.CLIENT)
public final class FieldPreview {


    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        var stack = mc.player.getMainHandItem();
        if (!(stack.getItem() instanceof ConstructionTool)) stack = mc.player.getOffhandItem();
        if (!(stack.getItem() instanceof ConstructionTool) || stack.getTag() == null) return;
        var mark = stack.getTag().getCompound(FieldPlanner.KEY);
        if (!mc.level.dimension().location().toString().equals(mark.getString("dimension"))) return;
        BlockPos a = BlockPos.of(mark.getLong("start"));
        boolean locked = mark.contains("end");
        BlockPos b = locked ? BlockPos.of(mark.getLong("end"))
                : mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : a;
        var cam = event.getCamera().getPosition();
        var pose = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        var lines = buffers.getBuffer(RenderType.lines());
        pose.pushPose();
        pose.translate(-cam.x, b.getY() + 1.08 - cam.y, -cam.z);
        float red = locked ? .2f : 1f;
        if (mark.getBoolean("building")) {
            if (ConstructionTool.Settings.read(stack).polygon()) {
                long[] points = mark.getLongArray("points");
                for (int i=0; i<points.length; i++) {
                    BlockPos from = BlockPos.of(points[i]);
                    BlockPos to = i+1 < points.length ? BlockPos.of(points[i+1]) : locked ? a : b;
                    double dx = to.getX()-from.getX(), dz = to.getZ()-from.getZ();
                    pose.pushPose();
                    pose.translate(from.getX(),0,from.getZ());
                    pose.mulPose(Axis.YP.rotation((float)Math.atan2(dx,dz)));
                    LevelRenderer.renderLineBox(pose,lines,new AABB(-.06,0,0,.06,.2,Math.hypot(dx,dz)),red,.85f,.3f,1f);
                    pose.popPose();
                }
            } else {
                var bounds = new AABB(a.getX(), 0, a.getZ(), b.getX(), .2, b.getZ()).expandTowards(1, 0, 1);
                LevelRenderer.renderLineBox(pose, lines, bounds, red, .85f, .3f, 1f);
            }
            int[] streets = mark.getIntArray("streets");
            for (int i=0; i+4<streets.length; i+=5) {
                double dx = streets[i+2]-streets[i], dz = streets[i+3]-streets[i+1], r = streets[i+4];
                pose.pushPose();
                pose.translate(streets[i]+.5,0,streets[i+1]+.5);
                pose.mulPose(Axis.YP.rotation((float)Math.atan2(dx,dz)));
                LevelRenderer.renderLineBox(pose,lines,new AABB(-r,0,0,r,.2,Math.hypot(dx,dz)),1f,.72f,.2f,1f);
                pose.popPose();
            }
            int[] boxes = mark.getIntArray("boxes");
            for (int i = 0; i + 4 < boxes.length; i += 5) {
                var box = new AABB(boxes[i], 0, boxes[i+1], boxes[i+2], boxes[i+4]-1, boxes[i+3]).expandTowards(1, 0, 1);
                LevelRenderer.renderLineBox(pose, lines, box, .4f, .85f, 1f, 1f);
            }
        } else {
            double halfWidth = ConstructionTool.Settings.read(stack).style().halfOuter();
            double dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ();
            double length = Math.hypot(dx, dz);
            pose.translate(a.getX() + .5, 0, a.getZ() + .5);
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(dx, dz)));
            LevelRenderer.renderLineBox(pose, lines, new AABB(-halfWidth, 0, 0, halfWidth, .2, length), red, .85f, .3f, 1f);
            LevelRenderer.renderLineBox(pose, lines, new AABB(-.08, 0, 0, .08, .2, length), 1f, 1f, 1f, 1f);
        }
        pose.popPose();
        buffers.endBatch(RenderType.lines());
    }
}
