package dev.lumen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Module {
    public static class Setting {
        public final String name;
        public final double min, max;
        public final String[] modes;
        public double value;
        Setting(String name, double value, double min, double max, String... modes) {
            this.name = name; this.value = value; this.min = min; this.max = max; this.modes = modes;
        }
        public void set(double v) { value = Math.max(min, Math.min(max, Math.round(v * 10) / 10.0)); }
        public String label() { return name + ": " + (modes.length > 0 ? modes[(int) value] : String.valueOf(value)); }
    }

    public final String name, category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    public int key = -1;

    protected Module(String name, String category) { this.name = name; this.category = category; }
    protected Setting number(String n, double def, double min, double max) {
        Setting s = new Setting(n, def, min, max); settings.add(s); return s;
    }
    protected Setting mode(String n, String... modes) {
        Setting s = new Setting(n, 0, 0, modes.length - 1, modes); settings.add(s); return s;
    }
    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        if (on) onEnable(); else onDisable();
    }
    protected void onEnable() {}
    protected void onDisable() {}
    public void tick(Minecraft mc) {}
    public void hud(GuiGraphics g, Minecraft mc) {}
}
