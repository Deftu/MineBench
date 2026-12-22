package dev.deftu.minebench.mixin.legacy;

//? if <1.21 {
/*import dev.deftu.minebench.command.MineBenchCommand;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LocalPlayer.class, priority = 1100)
public abstract class LocalClientPlayerEntityMixin {
    @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
    private void minebench$runCommand(String message, CallbackInfo ci) {
        if (message.startsWith("/") && MineBenchCommand.run(message)) ci.cancel();
    }
}
*///?}
