package dev.lumen.mixin;

import dev.lumen.Modules;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void lumen$zoom(Camera camera, float tick, boolean useSetting, CallbackInfoReturnable<Double> cir) {
        if (useSetting && Modules.ZOOM.enabled) cir.setReturnValue(cir.getReturnValue() / Modules.ZOOM.factor.value);
    }
}
