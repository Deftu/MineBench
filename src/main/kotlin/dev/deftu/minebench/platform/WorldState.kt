package dev.deftu.minebench.platform

//? if >=1.21 {
import dev.deftu.minebench.mixin.ClientLevelAccessor
//?} else {
/*import dev.deftu.minebench.mixin.legacy.ChunkRenderDispatcherAccessor
import dev.deftu.minebench.mixin.legacy.WorldRendererAccessor
*///?}

object WorldState {
    fun loadedChunks(): Int {
        //? if >=1.21 {
        return Platform.mc.level?.chunkSource?.loadedChunksCount ?: 0
        //?} else {
        /*return Platform.mc.world?.getChunkSource()?.size() ?: 0
        *///?}
    }

    fun renderedSections(): Int {
        //? if >=26.2 {
        return Platform.mc.levelExtractor.countRenderedSections()
        //?} else if >=1.21 {
        /*return Platform.mc.levelRenderer.countRenderedSections()
        *///?} else {
        /*return (Platform.mc.worldRenderer as WorldRendererAccessor).`minebench$compiledChunks`().size
        *///?}
    }

    fun buildQueueEmpty(): Boolean {
        //? if >=1.21 {
        return Platform.mc.levelRenderer.hasRenderedAllSections()
        //?} else {
        /*val renderer = Platform.mc.worldRenderer as WorldRendererAccessor
        val dispatcher = renderer.`minebench$chunkRenderDispatcher`() as ChunkRenderDispatcherAccessor
        return renderer.`minebench$dirtyChunks`().isEmpty() && dispatcher.`minebench$pendingTasks`().isEmpty() && dispatcher.`minebench$pendingUploads`().isEmpty()
        *///?}
    }

    fun lightIdle(): Boolean {
        //? if >=1.21 {
        val level = Platform.mc.level ?: return false
        return (level as ClientLevelAccessor).`minebench$lightUpdateQueue`().isEmpty() && !level.lightEngine.hasLightWork()
        //?} else {
        /*return true
        *///?}
    }
}
