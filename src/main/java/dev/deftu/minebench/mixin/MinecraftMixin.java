package dev.deftu.minebench.mixin;

import dev.deftu.minebench.command.MineBenchCommand;
import dev.deftu.minebench.run.BenchmarkSession;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    //? if >=1.21 {
    @Inject(method = "runTick", at = @At("HEAD"))
    //?} else {
    /*@Inject(method = "runGame", at = @At("HEAD"))
    *///?}
    private void minebench$frameStart(CallbackInfo ci) {
        BenchmarkSession.onFrameStart();
        MineBenchCommand.onFrameStart();
    }

    //? if >=26.3 {
    @Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;submit()V"))
    //?} else if >=26.2 {
    /*@Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;submit()V"))
    *///?} else if >=26.1 {
    /*@Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;flipFrame(Lcom/mojang/blaze3d/TracyFrameCapture;)V"))
    *///?} else if >=1.21.11 {
    /*@Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;updateDisplay(Lcom/mojang/blaze3d/TracyFrameCapture;)V"))
    *///?} else if >=1.21 {
    /*@Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;updateDisplay()V"))
    *///?} else {
    /*@Inject(method = "runGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;updateDisplay()V"))
    *///?}
    private void minebench$frameEnd(CallbackInfo ci) {
        BenchmarkSession.onFrameEnd();
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void minebench$stop(CallbackInfo ci) {
        BenchmarkSession.onGameStop();
    }
}
