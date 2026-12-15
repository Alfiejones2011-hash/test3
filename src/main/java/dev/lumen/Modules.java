package dev.lumen;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class Modules {
    static final int[] COLORS = {0xFF8B7CFF, 0xFF3DD6C6, 0xFFFF8A65};

    public static class Sprint extends Module {
        Sprint() { super("Toggle Sprint", "Movement"); }
        @Override public void tick(Minecraft mc) {
            var p = mc.player;
            if (mc.options.keyUp.isDown() && !p.isShiftKeyDown() && !p.isUsingItem()
                    && !p.horizontalCollision && p.getFoodData().getFoodLevel() > 6) p.setSprinting(true);
        }
        @Override protected void onDisable() {
            var p = Minecraft.getInstance().player;
            if (p != null) p.setSprinting(false);
        }
    }

    public static class Zoom extends Module {
        public final Setting factor = number("Factor", 3, 1.5, 8);
        Zoom() { super("Zoom", "Visuals"); }
    }

    static class Hud extends Module {
        final Setting theme = mode("Theme", "Violet", "Teal", "Coral");
        Hud() { super("Module List", "Visuals"); }
        @Override public void hud(GuiGraphics g, Minecraft mc) {
            int y = 4;
            for (Module m : ALL) if (m.enabled) {
                g.drawString(mc.font, m.name, g.guiWidth() - mc.font.width(m.name) - 4, y, COLORS[(int) theme.value]);
                y += 10;
            }
        }
    }

    static class Info extends Module {
        final Setting x = number("X", 4, 0, 600), y = number("Y", 4, 0, 400);
        Info() { super("Player Info", "Player"); }
        @Override public void hud(GuiGraphics g, Minecraft mc) {
            var p = mc.player;
            String[] lines = {mc.getFps() + " FPS",
                "XYZ " + p.blockPosition().toShortString(), "Facing " + p.getDirection().getName()};
            for (int i = 0; i < lines.length; i++)
                g.drawString(mc.font, lines[i], (int) x.value, (int) y.value + i * 10, -1);
        }
    }

    static class Gear extends Module {
        final Setting warn = number("Warn below %", 15, 1, 50);
        Gear() { super("Armor & Item HUD", "Player"); }
        @Override public void hud(GuiGraphics g, Minecraft mc) {
            int x = g.guiWidth() / 2 + 100, y = g.guiHeight() - 20;
            x = draw(g, mc, mc.player.getMainHandItem(), x, y);
            for (ItemStack s : mc.player.getArmorSlots()) x = draw(g, mc, s, x, y);
        }
        private int draw(GuiGraphics g, Minecraft mc, ItemStack s, int x, int y) {
            if (s.isEmpty()) return x;
            g.renderItem(s, x, y);
            g.renderItemDecorations(mc.font, s, x, y);
            if (s.isDamageableItem() && (s.getMaxDamage() - s.getDamageValue()) * 100.0 / s.getMaxDamage() < warn.value)
                g.drawString(mc.font, "!", x + 6, y - 10, 0xFFFF5555);
            return x + 18;
        }
    }

    static class Crosshair extends Module {
        final Setting size = number("Size", 2, 1, 5), color = mode("Color", "Violet", "Teal", "Coral");
        Crosshair() { super("Crosshair Dot", "Visuals"); }
        @Override public void hud(GuiGraphics g, Minecraft mc) {
            if (!mc.options.getCameraType().isFirstPerson()) return;
            int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, r = (int) size.value;
            g.fill(cx - r / 2, cy - r / 2, cx - r / 2 + r, cy - r / 2 + r, COLORS[(int) color.value]);
        }
    }

    public static final Zoom ZOOM = new Zoom();
    static final Hud HUD = new Hud();
    public static final List<Module> ALL = List.of(new Sprint(), ZOOM, HUD, new Info(), new Gear(), new Crosshair());
}
