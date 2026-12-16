package dev.deftu.minebench.mixin;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.deftu.minebench.run.BenchmarkSession;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11
import net.minecraft.client.input.MouseButtonInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @WrapMethod(method = "grabMouse")
    private void minebench$keepCursorFree(Operation<Void> original) {
        if (!BenchmarkSession.blocksMouse()) original.call();
    }

    //? if >=1.21.11 {
    @WrapMethod(method = "onButton")
    private void minebench$ignoreButton(long window, MouseButtonInfo info, int action, Operation<Void> original) {
        if (!BenchmarkSession.onMouseButton(info.button(), action == 1)) original.call(window, info, action);
    }
    //?} else {
    /*@WrapMethod(method = "onPress")
    private void minebench$ignoreButton(long window, int button, int action, int modifiers, Operation<Void> original) {
        if (!BenchmarkSession.onMouseButton(button, action == 1)) original.call(window, button, action, modifiers);
    }
    *///?}

    @WrapMethod(method = "onScroll")
    private void minebench$ignoreScroll(long window, double x, double y, Operation<Void> original) {
        if (!BenchmarkSession.blocksMouse()) original.call(window, x, y);
    }
}
//?}
