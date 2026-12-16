package dev.deftu.minebench.api

/**
 * Entry point MineBench loads from every mod that declares it under `"minebench"` in its
 * `fabric.mod.json`:
 *
 * ```json
 * "entrypoints": { "minebench": ["com.example.MyBenchmarks"] }
 * ```
 *
 * MineBench calls it once, on the client thread, after the game has started. Nothing calls it when
 * MineBench isn't installed, so a mod only needs the API at compile time.
 */
public fun interface MineBenchEntrypoint {
    public fun registerSuites(registry: SuiteRegistry)
}
