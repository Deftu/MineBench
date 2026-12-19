package dev.deftu.minebench.platform

object WorldState {
    fun loadedChunks(): Int {
        //? if >=1.21 {
        return Platform.mc.level?.chunkSource?.loadedChunksCount ?: 0
        //?} else {
        /*return Platform.mc.level?.getChunkSource()?.size() ?: 0
        *///?}
    }

    fun renderedSections(): Int {
        //? if >=26.2 {
        return Platform.mc.levelExtractor.countRenderedSections()
        //?} else if >=1.21 {
        /*return Platform.mc.levelRenderer.countRenderedSections()
        *///?} else {
        /*return Platform.mc.levelRenderer.compiledChunks.size
        *///?}
    }

    fun buildQueueEmpty(): Boolean {
        //? if >=1.21 {
        return Platform.mc.levelRenderer.hasRenderedAllSections()
        //?} else {
        /*val renderer = Platform.mc.levelRenderer
        val dispatcher = renderer.chunkRenderDispatcher
        return renderer.dirtyChunks.isEmpty() && dispatcher.pendingTasks.isEmpty() && dispatcher.pendingUploads.isEmpty()
        *///?}
    }

    fun lightIdle(): Boolean {
        //? if >=1.21 {
        val level = Platform.mc.level ?: return false
        return level.lightUpdateQueue.isEmpty() && !level.lightEngine.hasLightWork()
        //?} else {
        /*return true
        *///?}
    }
}
