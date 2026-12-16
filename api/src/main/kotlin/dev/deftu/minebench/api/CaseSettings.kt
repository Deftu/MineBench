package dev.deftu.minebench.api

/**
 * Video settings a case needs. MineBench applies them before the case's setup and puts the
 * player's values back after its cleanup. A null value leaves that setting alone.
 */
public class CaseSettings private constructor(
    public val renderDistance: Int?,
    /** Ignored on 1.8.9, which has no simulation distance. */
    public val simulationDistance: Int?,
    public val graphics: GraphicsLevel?,
) {
    public companion object {
        @JvmStatic
        public fun builder(): Builder = Builder()
    }

    public class Builder internal constructor() {
        private var renderDistance: Int? = null
        private var simulationDistance: Int? = null
        private var graphics: GraphicsLevel? = null

        /** In chunks, from 2 to 32. */
        public fun renderDistance(chunks: Int): Builder = apply {
            require(chunks in 2..32) { "Render distance must be from 2 to 32 chunks" }
            renderDistance = chunks
        }

        /** In chunks, from 5 to 32. */
        public fun simulationDistance(chunks: Int): Builder = apply {
            require(chunks in 5..32) { "Simulation distance must be from 5 to 32 chunks" }
            simulationDistance = chunks
        }

        public fun graphics(level: GraphicsLevel): Builder = apply { graphics = level }

        public fun build(): CaseSettings = CaseSettings(renderDistance, simulationDistance, graphics)
    }
}
