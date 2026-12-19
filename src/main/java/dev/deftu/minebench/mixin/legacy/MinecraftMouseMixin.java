package dev.deftu.minebench.mixin.legacy;

//? if <1.21 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.deftu.minebench.run.BenchmarkSession;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MinecraftMouseMixin {
    @WrapMethod(method = "lockMouse")
    private void minebench$keepCursorFree(Operation<Void> original) {
        if (!BenchmarkSession.blocksMouse()) original.call();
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
