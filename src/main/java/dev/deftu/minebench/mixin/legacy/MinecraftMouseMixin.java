package dev.deftu.minebench.mixin.legacy;

//? if <1.21 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.deftu.minebench.run.BenchmarkSession;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = 1100)
public class MinecraftMouseMixin {
    @Inject(method = "lockMouse", at = @At("HEAD"), cancellable = true)
    private void minebench$keepCursorFree(CallbackInfo ci) {
        if (BenchmarkSession.blocksMouse()) ci.cancel();
    }

    @AllowInjector.OriginalCall(reason = "Drains blocked events here so the game's event loop never sees them.")
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;next()Z", remap = false))
    private boolean minebench$skipBlockedEvents(Operation<Boolean> original) {
        boolean next = original.call();
        while (next && BenchmarkSession.blocksMouse()) {
            BenchmarkSession.onMouseButton(Mouse.getEventButton(), Mouse.getEventButtonState());
            next = original.call();
        }
        return next;
    }
}
*///?}
