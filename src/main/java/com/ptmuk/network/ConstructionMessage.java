package com.ptmuk.network;

import com.ptmuk.road.ConstructionTool;
import com.ptmuk.road.ConstructionTool.Settings;
import com.ptmuk.road.FieldPlanner;
import com.ptmuk.road.RoadBuilder;
import com.ptmuk.road.RoadPlannerItem;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;

public record ConstructionMessage(InteractionHand hand, Action action, Settings settings, long survey) {
    public enum Action { SAVE, CLEAR, BUILD, UNDO, PREVIEW, BACK }

    static void encode(ConstructionMessage m, FriendlyByteBuf buf) {
        buf.writeEnum(m.hand);
        buf.writeEnum(m.action);
        Settings s = m.settings;
        buf.writeBoolean(s.buildings()).writeByte(s.road()).writeByte(s.site()).writeByte(s.lanes())
                .writeBoolean(s.lights()).writeBoolean(s.parking()).writeByte(s.trees()).writeByte(s.option()).writeBoolean(s.outline()).writeLong(m.survey);
    }

    static ConstructionMessage decode(FriendlyByteBuf buf) {
        return new ConstructionMessage(buf.readEnum(InteractionHand.class), buf.readEnum(Action.class),
                new Settings(buf.readBoolean(), buf.readByte(), buf.readByte(), buf.readByte(),
                        buf.readBoolean(), buf.readBoolean(), buf.readByte(), buf.readByte(), buf.readBoolean()), buf.readLong());
    }

    static void handle(ConstructionMessage m, Supplier<NetworkEvent.Context> ctx) {
        var player = ctx.get().getSender();
        if (player == null || !RoadPlannerItem.allowed(player)) return;
        var stack = player.getItemInHand(m.hand);
        if (!(stack.getItem() instanceof ConstructionTool)) return;
        var marks = ConstructionTool.marks(stack);
        if (marks.getLong("id") != m.survey) return;
        switch (m.action) {
            case BUILD, PREVIEW, BACK -> {
                if (!Settings.read(stack).equals(m.settings)) return;
                String message = FieldPlanner.review(player, m.hand, m.action);
                player.displayClientMessage(Component.literal(message), true);
            }
            case UNDO -> RoadBuilder.undo(player, stack);
            case SAVE, CLEAR -> {
                if (m.action == Action.CLEAR || !Settings.read(stack).equals(m.settings)) stack.removeTagKey(FieldPlanner.KEY);
                m.settings.save(stack);
                player.displayClientMessage(Component.literal(m.settings.title() + " selected"), true);
            }
        }
    }
}
