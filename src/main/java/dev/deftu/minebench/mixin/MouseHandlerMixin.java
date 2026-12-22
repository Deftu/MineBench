package dev.deftu.minebench.mixin;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.deftu.minebench.run.BenchmarkSession;
import net.minecraft.client.MouseHandler;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21.11
import net.minecraft.client.input.MouseButtonInfo;

@Mixin(value = MouseHandler.class, priority = 1100)
public class MouseHandlerMixin {
    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void minebench$keepCursorFree(CallbackInfo ci) {
        if (BenchmarkSession.blocksMouse()) ci.cancel();
    }

    //? if >=1.21.11 {
    @AllowInjector.OriginalCall(reason = "Other mods must not act on clicks that would disturb a benchmark")
    @WrapMethod(method = "onButton")
    private void minebench$ignoreButton(long window, MouseButtonInfo info, int action, Operation<Void> original) {
        if (!BenchmarkSession.onMouseButton(info.button(), action == 1)) original.call(window, info, action);
    }
    //?} else {
    /*@AllowInjector.OriginalCall(reason = "Other mods must not act on clicks that would disturb a benchmark")
    @WrapMethod(method = "onPress")
    private void minebench$ignoreButton(long window, int button, int action, int modifiers, Operation<Void> original) {
        if (!BenchmarkSession.onMouseButton(button, action == 1)) original.call(window, button, action, modifiers);
    }
    *///?}

    @AllowInjector.OriginalCall(reason = "Other mods must not act on scrolling that would disturb a benchmark")
    @WrapMethod(method = "onScroll")
    private void minebench$ignoreScroll(long window, double x, double y, Operation<Void> original) {
        if (!BenchmarkSession.blocksMouse()) original.call(window, x, y);
    }
}
//?}
