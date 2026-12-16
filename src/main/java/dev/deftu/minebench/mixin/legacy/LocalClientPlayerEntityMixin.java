package dev.deftu.minebench.mixin.legacy;

//? if <1.21 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.deftu.minebench.command.MineBenchCommand;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LocalClientPlayerEntity.class)
public abstract class LocalClientPlayerEntityMixin {
    @WrapMethod(method = "sendChat")
    private void minebench$runCommand(String message, Operation<Void> original) {
        if (!message.startsWith("/") || !MineBenchCommand.run(message)) original.call(message);
    }
}
*///?}
