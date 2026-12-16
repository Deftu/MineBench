package dev.deftu.minebench.mixin;

import dev.deftu.minebench.run.Headless;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21 {
import net.minecraft.client.gui.screens.TitleScreen;
//?} else {
/*import net.minecraft.client.gui.screen.menu.TitleScreen;
*///?}

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void minebench$startHeadless(CallbackInfo ci) {
        Headless.onTitleScreen();
    }
}
