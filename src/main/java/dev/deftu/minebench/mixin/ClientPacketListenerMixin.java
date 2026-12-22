package dev.deftu.minebench.mixin;

//? if >=1.21 {
import dev.deftu.minebench.command.MineBenchCommand;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <26.4 {
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
//?}

@Mixin(value = ClientPacketListener.class, priority = 1100)
public abstract class ClientPacketListenerMixin {
    //? if <26.4 {
    // A bare literal has no source, so the dispatcher's source type doesn't matter.
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "handleCommands", at = @At("TAIL"))
    private void minebench$suggestCommand(CallbackInfo ci) {
        ((CommandDispatcher) ((ClientPacketListener) (Object) this).getCommands()).register(LiteralArgumentBuilder.literal(MineBenchCommand.NAME));
    }
    //?}

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void minebench$runCommand(String command, CallbackInfo ci) {
        if (MineBenchCommand.run(command)) ci.cancel();
    }
}
//?}
