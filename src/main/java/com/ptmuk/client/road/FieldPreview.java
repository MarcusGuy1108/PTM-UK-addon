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
            var bounds = new AABB(a.getX(), 0, a.getZ(), b.getX(), .2, b.getZ()).expandTowards(1, 0, 1);
            LevelRenderer.renderLineBox(pose, lines, bounds, red, .85f, .3f, 1f);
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
