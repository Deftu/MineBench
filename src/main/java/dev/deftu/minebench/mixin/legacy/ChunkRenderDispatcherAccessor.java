package dev.deftu.minebench.mixin.legacy;

//? if <1.21 {
/*import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import net.minecraft.client.render.world.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkRenderDispatcher.class)
public interface ChunkRenderDispatcherAccessor {
    @Accessor("pendingTasks")
    BlockingQueue<?> minebench$pendingTasks();

    @Accessor("pendingUploads")
    Queue<?> minebench$pendingUploads();
}
*///?}
