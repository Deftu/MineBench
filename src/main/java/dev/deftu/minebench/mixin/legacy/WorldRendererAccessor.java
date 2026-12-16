package dev.deftu.minebench.mixin.legacy;

//? if <1.21 {
/*import java.util.List;
import java.util.Set;
import net.minecraft.client.render.world.ChunkRenderDispatcher;
import net.minecraft.client.render.world.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldRenderer.class)
public interface WorldRendererAccessor {
    @Accessor("dirtyChunks")
    Set<?> minebench$dirtyChunks();

    @Accessor("compiledChunks")
    List<?> minebench$compiledChunks();

    @Accessor("chunkRenderDispatcher")
    ChunkRenderDispatcher minebench$chunkRenderDispatcher();
}
*///?}
