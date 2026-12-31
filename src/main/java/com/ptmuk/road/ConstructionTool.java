package com.ptmuk.road;

import com.ptmuk.road.plan.RoadPlan.SiteType;
import com.ptmuk.road.plan.RoadStyle;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public final class ConstructionTool extends Item {
    public static final List<SiteType> SITES = List.of(SiteType.FLATS, SiteType.TERRACES, SiteType.SEMIS,
            SiteType.DETACHED, SiteType.PARADE, SiteType.CIVIC, SiteType.CAR_PARK,
            SiteType.WINGS, SiteType.HOUSE, SiteType.TOWN, SiteType.RETAIL_PARK, SiteType.DRIVE_THRU);
    public static final List<RoadStyle> ROADS = RoadStyle.presets();

    public record Settings(boolean buildings, int road, int site, int lanes, boolean lights, boolean parking, int trees, int option, boolean outline) {
        public Settings {
            road = Math.floorMod(road, ROADS.size());
            site = Math.floorMod(site, SITES.size());
            lanes = Math.floorMod(lanes, 4);
            trees = Math.floorMod(trees, 3);
            option = Math.floorMod(option, 5);
        }

        public SiteType type() { return SITES.get(site); }

        public boolean polygon() {
            return buildings && (type() == SiteType.WINGS || type() == SiteType.TOWN) && outline;
        }

        public RoadStyle style() {
            RoadStyle s = ROADS.get(road).copy();
            if (lanes != 0) s.lanes = lanes;
            s.lights = lights;
            return s;
        }

        public String title() {
            return buildings ? SITES.get(site).title : ROADS.get(road).name;
        }

        public void save(ItemStack stack) {
            stack.getOrCreateTag().putIntArray("construction", new int[]{buildings ? 1 : 0, road, site, lanes,
                    lights ? 1 : 0, parking ? 1 : 0, trees, option, outline ? 1 : 0});
        }

        public static Settings read(ItemStack stack) {
            int[] a = stack.hasTag() ? stack.getTag().getIntArray("construction") : new int[0];
            return a.length >= 7 ? new Settings(a[0]!=0, a[1], a[2], a[3], a[4]!=0, a[5]!=0, a[6], a.length > 7 ? a[7] : 0, a.length > 8 && a[8]!=0)
                    : new Settings(false, 1, 0, 0, true, true, 1, 0, false);
        }
    }

    public ConstructionTool() {
        super(new Properties().stacksTo(1));
    }

    public static CompoundTag marks(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getCompound(FieldPlanner.KEY) : new CompoundTag();
    }

    private static void menu(InteractionHand hand) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.ptmuk.client.road.ConstructionScreen.open(hand));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        boolean locked = marks(ctx.getItemInHand()).contains("end");
        if (player.isShiftKeyDown() || locked) {
            if (ctx.getLevel().isClientSide) menu(ctx.getHand());
        } else if (player instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.literal(FieldPlanner.mark(sp, ctx.getHand(), ctx.getClickedPos())), true);
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) menu(hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal(Settings.read(stack).title()));
        lines.add(Component.literal("Shift + right-click for settings. Right-click ground to mark points."));
    }
}
