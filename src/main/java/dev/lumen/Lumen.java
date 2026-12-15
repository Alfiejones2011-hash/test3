package dev.lumen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class Lumen implements ClientModInitializer {
    private final Set<Module> held = new HashSet<>();

    @Override public void onInitializeClient() {
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Open Lumen", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Lumen"));
        Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new ClickGui());
            if (mc.player == null) return;
            for (Module m : Modules.ALL) {
                boolean down = m.key > 0 && InputConstants.isKeyDown(mc.getWindow().getWindow(), m.key);
                if (down && held.add(m) && mc.screen == null) { m.setEnabled(!m.enabled); Config.save(); }
                if (!down) held.remove(m);
                if (m.enabled) m.tick(mc);
            }
        });
        HudRenderCallback.EVENT.register((g, delta) -> {
            var mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            for (Module m : Modules.ALL) if (m.enabled) m.hud(g, mc);
        });
    }
}
