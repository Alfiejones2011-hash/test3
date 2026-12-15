package dev.lumen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
    private record Row(Module m, Module.Setting s, boolean bind) {}
    private static final int W = 200, H = 16, TOP = 48;
    private String search = "";
    private Module expanded, binding;
    private Module.Setting dragging;
    private int scroll;

    ClickGui() { super(Component.literal("Lumen")); }

    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if (!(m.name + " " + m.category).toLowerCase().contains(search.toLowerCase())) continue;
            out.add(new Row(m, null, false));
            if (m == expanded) {
                for (var s : m.settings) out.add(new Row(m, s, false));
                out.add(new Row(m, null, true));
            }
        }
        return out;
    }

    private int left() { return (width - W) / 2; }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int x = left(), y = TOP - scroll, accent = Modules.COLORS[(int) Modules.HUD.theme.value];
        g.fill(x, 12, x + W, TOP, 0xF0121218);
        g.drawString(font, "LUMEN", x + 6, 18, accent);
        g.drawString(font, "Profile " + Config.profile, x + W - 52, 18, -1);
        g.drawString(font, search.isEmpty() ? "Type to search..." : search, x + 6, 34, 0xFFAAAAAA);
        g.enableScissor(x, TOP, x + W, height - 8);
        for (Row r : rows()) {
            boolean child = r.s != null || r.bind;
            g.fill(x, y, x + W, y + H, child ? 0xE01C1C26 : 0xE0181820);
            if (r.s != null) {
                if (r.s.modes.length == 0)
                    g.fill(x, y + H - 2, x + (int) (W * (r.s.value - r.s.min) / (r.s.max - r.s.min)), y + H, accent);
                g.drawString(font, r.s.label(), x + 14, y + 4, -1);
            } else if (r.bind) {
                String k = binding == r.m ? "press a key (Del clears)" : r.m.key < 0 ? "none"
                        : com.mojang.blaze3d.platform.InputConstants.getKey(r.m.key, 0).getDisplayName().getString();
                g.drawString(font, "Keybind: " + k, x + 14, y + 4, -1);
            } else {
                g.drawString(font, r.m.name, x + 6, y + 4, r.m.enabled ? accent : -1);
                g.drawString(font, r.m.category, x + W - font.width(r.m.category) - 6, y + 4, 0xFF777788);
            }
            y += H;
        }
        g.disableScissor();
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int x = left();
        if (mx < x || mx > x + W) return false;
        if (my >= 14 && my < 30 && mx > x + W - 56) {
            Config.save(); Config.profile = Config.profile % 3 + 1; Config.load();
            return true;
        }
        if (my < TOP) return false;
        int i = (int) (my - TOP + scroll) / H;
        List<Row> rows = rows();
        if (i >= rows.size()) return false;
        Row r = rows.get(i);
        if (r.bind) binding = r.m;
        else if (r.s == null) {
            if (button == 1) expanded = expanded == r.m ? null : r.m;
            else r.m.setEnabled(!r.m.enabled);
        } else if (r.s.modes.length > 0) r.s.value = (r.s.value + 1) % r.s.modes.length;
        else { dragging = r.s; slide(mx); }
        return true;
    }

    private void slide(double mx) { dragging.set(dragging.min + (mx - left()) / W * (dragging.max - dragging.min)); }

    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragging != null) slide(mx);
        return dragging != null;
    }
    @Override public boolean mouseReleased(double mx, double my, int b) { dragging = null; return true; }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(rows().size() * H - H, scroll - (int) (sy * H)));
        return true;
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (binding != null) {
            binding.key = key == 256 || key == 261 ? -1 : key;
            binding = null;
            return true;
        }
        if (key == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        return super.keyPressed(key, scan, mods);
    }
    @Override public boolean charTyped(char c, int mods) { search += c; scroll = 0; return true; }
    @Override public void removed() { Config.save(); }
    @Override public boolean isPauseScreen() { return false; }
}
