package dev.deftu.minebench.mixin;

//? if >=1.21 {
import dev.deftu.minebench.config.MineBenchConfig;
import dev.deftu.minebench.screen.MineBenchScreens;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(OptionsScreen.class)
public class OptionsScreenMixin {
    @ModifyArg(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToContents(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    private LayoutElement minebench$addButton(LayoutElement contents) {
        if (MineBenchConfig.getOptionsButton() && contents instanceof GridLayout grid) {
            MineBenchScreens.addOptionsButton((Screen) (Object) this, grid);
        }
        return contents;
    }
}
//?}
