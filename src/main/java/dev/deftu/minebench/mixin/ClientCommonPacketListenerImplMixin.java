package dev.deftu.minebench.mixin;

//? if >=26.4 {
/*import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.deftu.minebench.command.MineBenchCommand;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin {
    // A bare literal has no source, so the dispatcher's source type doesn't matter.
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "handleCommands", at = @At("TAIL"))
    private void minebench$suggestCommand(CallbackInfo ci) {
        ((CommandDispatcher) ((ClientCommonPacketListenerImpl) (Object) this).commandSuggestions().dispatcher).register(LiteralArgumentBuilder.literal(MineBenchCommand.NAME));
    }
}
*///?}
