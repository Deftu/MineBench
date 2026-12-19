package dev.deftu.minebench.mixin;

import dev.deftu.minebench.run.BenchmarkSession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21 {
import net.minecraft.client.renderer.GameRenderer;
//?} else {
/*import net.minecraft.client.renderer.GameRenderer;
*///?}

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    //? if >=26.2 {
    @Inject(method = "extract", at = @At("HEAD"))
    //?} else if >=1.21 {
    /*@Inject(method = "render", at = @At("HEAD"))
    *///?} else {
    /*@Inject(method = "render(FJ)V", at = @At("HEAD"))
    *///?}
    private void minebench$placeCamera(CallbackInfo ci) {
        BenchmarkSession.onBeforeRender();
    }
}
