package com.ptmuk.client.road;

import com.ptmuk.network.ConstructionMessage;
import com.ptmuk.network.ConstructionMessage.Action;
import com.ptmuk.network.PtmUkNetwork;
import com.ptmuk.road.ConstructionTool;
import com.ptmuk.road.ConstructionTool.Settings;
import com.ptmuk.road.plan.RoadPlan.SiteType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class ConstructionScreen extends Screen {
    private final InteractionHand hand;
    private final Settings initial;
    private final CompoundTag marks;
    private boolean buildings, lights, parking, undo, outline;
    private int road, site, lanes, trees, option;

    public static void open(InteractionHand hand) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.setScreen(new ConstructionScreen(hand, mc.player.getItemInHand(hand)));
    }

    private ConstructionScreen(InteractionHand hand, ItemStack stack) {
        super(Component.literal("Construction Tool"));
        this.hand = hand;
        marks = ConstructionTool.marks(stack).copy();
        initial = Settings.read(stack);
        buildings = initial.buildings();
        road = initial.road();
        site = initial.site();
        lights = initial.lights();
        parking = initial.parking();
        lanes = initial.lanes();
        trees = initial.trees();
        option = initial.option();
        outline = initial.outline();
    }

    private Settings settings() {
        return new Settings(buildings, road, site, lanes, lights, parking, trees, option, outline);
    }

    private void send(Action action) {
        PtmUkNetwork.CHANNEL.sendToServer(new ConstructionMessage(hand, action, settings(), marks.getLong("id")));
        onClose();
    }

    private Button button(int x, int y, int w, String label, Runnable click) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> {
            click.run();
            if (minecraft.screen == this) rebuildWidgets();
        }).bounds(width / 2 + x, height / 2 + y, w, 20).build());
    }

    @Override
    protected void init() {
        if (undo) {
            button(-125, 5, 122, "Undo last build", () -> send(Action.UNDO));
            button(3, 5, 122, "Back", () -> undo = false);
            return;
        }
        button(-125, -78, 122, "Roads", () -> buildings = false).active = buildings;
        button(3, -78, 122, "Buildings", () -> buildings = true).active = !buildings;
        button(-125, -54, 250, settings().title() + "  >", () -> {
            if (buildings) { site = (site + 1) % ConstructionTool.SITES.size(); option = 0; outline = false; }
            else {
                road = (road + 1) % ConstructionTool.ROADS.size();
                lights = ConstructionTool.ROADS.get(road).lights;
                lanes = 0;
            }
        });
        button(-125, -30, 122, "Lights " + (lights ? "on" : "off"), () -> lights = !lights);
        if (buildings) {
            SiteType type = settings().type();
            boolean town = type == SiteType.TOWN;
            boolean shape = town || type == SiteType.WINGS;
            if (town) button(3,-30,122,"Shops " + (parking ? "on" : "off"), () -> parking = !parking);
            else if (type != SiteType.WINGS)
                button(3,-30,122,"Trees " + new String[]{"off","normal","extra"}[trees], () -> trees = (trees+1)%3);
            String detail = switch (type) {
                case WINGS -> "Floors " + (2+option);
                case HOUSE -> "Size " + (1+option);
                case TOWN -> new String[]{outline ? "Mixed" : "Mixed grid","Winding","Terraces","Detached","Flats"}[option];
                case DRIVE_THRU -> new String[]{"Burgers","Coffee","Chicken","Bakery"}[option % 4];
                case RETAIL_PARK, PARADE -> "Shop mix " + (option+1);
                default -> null;
            };
            if (detail != null) button(-125,-6,122,detail, () -> option = (option+1) % (type == SiteType.DRIVE_THRU ? 4 : 5));
            else if (type != SiteType.CAR_PARK)
                button(-125,-6,122,"Car park " + (parking ? "auto" : "off"), () -> parking = !parking);
            button(3,-6,122,shape ? (outline ? "Outline" : "Rectangle") : "Front road " + (outline ? "on" : "off"), () -> outline = !outline);
        } else {
            button(3, -30, 122, "Lanes " + (lanes == 0 ? "preset" : lanes), () -> lanes = (lanes + 1) % 4);
        }
        boolean changed = !initial.equals(settings());
        boolean locked = marks.contains("end") && !changed;
        boolean preview = !changed && !locked && settings().polygon() && marks.getLongArray("points").length >= 3;
        button(-125, 47, 250, preview ? "Preview outline" : locked ? "Build on marked ground" : changed && !marks.isEmpty()
                ? "Apply and clear marks" : "Apply", () -> send(preview ? Action.PREVIEW : locked ? Action.BUILD : Action.SAVE));
        button(-125, 71, 122, "Clear marks", () -> send(Action.CLEAR)).active = !marks.isEmpty();
        if (!changed && !marks.isEmpty()) button(3,71,122,"Remove point", () -> send(Action.BACK));
        else button(3, 71, 122, "Undo build...", () -> undo = true);
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float partial) {
        renderBackground(g);
        int cx = width / 2, cy = height / 2;
        g.fill(cx-133, cy-104, cx+133, cy+100, 0xf514202d);
        g.fill(cx-133, cy-104, cx+133, cy-102, 0xffffbf47);
        g.drawCenteredString(font, title, cx, cy-95, 0xffffbf47);
        if (undo) {
            g.drawCenteredString(font, "Undo your last road or site build?", cx, cy-19, 0xffffff);
        } else {
            if (!buildings) {
                var style = settings().style();
                g.drawCenteredString(font, style.lanes + (style.oneWay ? " lanes one way" : " lanes each way")
                        + " / " + style.totalWidth() + " blocks wide", cx, cy, 0xc4deec);
            }
            boolean locked = marks.contains("end") && initial.equals(settings());
            g.drawCenteredString(font, locked ? marks.getString("summary") : settings().polygon() ? "Mark 3–24 corners in order" : "Right-click two ground blocks to mark", cx, cy+19, 0xffffff);
            g.drawCenteredString(font, locked ? buildings && outline && !settings().polygon() ? "Road extends outside the plot" : "Existing blocks may be replaced" : "Shift + right-click to return here", cx, cy+32, 0xffffbf47);
        }
        super.render(g, x, y, partial);
    }
}
