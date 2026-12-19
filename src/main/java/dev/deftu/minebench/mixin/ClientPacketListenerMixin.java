package dev.deftu.minebench.mixin;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.deftu.minebench.command.MineBenchCommand;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
//? if <26.4 {
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    //? if <26.4 {
    // A bare literal has no source, so the dispatcher's source type doesn't matter.
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "handleCommands", at = @At("TAIL"))
    private void minebench$suggestCommand(CallbackInfo ci) {
        ((CommandDispatcher) ((ClientPacketListener) (Object) this).getCommands()).register(LiteralArgumentBuilder.literal(MineBenchCommand.NAME));
    }
    //?}

    @WrapMethod(method = "sendCommand")
    private void minebench$runCommand(String command, Operation<Void> original) {
        if (!MineBenchCommand.run(command)) original.call(command);
    }
}
//?}
