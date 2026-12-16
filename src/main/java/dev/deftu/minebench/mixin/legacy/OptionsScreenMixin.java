package dev.deftu.minebench.mixin.legacy;

//? if <1.21 {
/*import dev.deftu.minebench.config.MineBenchConfig;
import dev.deftu.minebench.screen.MineBenchScreens;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.options.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    @Inject(method = "init", at = @At("TAIL"))
    private void minebench$addButton(CallbackInfo ci) {
        if (MineBenchConfig.getOptionsButton()) this.buttons.add(MineBenchScreens.legacyOptionsButton(this.width, this.height));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"))
    private void minebench$click(ButtonWidget button, CallbackInfo ci) {
        MineBenchScreens.onLegacyOptionsClick(this, button);
    }
}
*///?}
