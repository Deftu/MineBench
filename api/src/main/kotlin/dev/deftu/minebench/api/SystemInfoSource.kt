package dev.deftu.minebench.api

/**
 * Adds a mod's own details to MineBench's system report, under the mod's id. MineBench calls it on
 * the client thread when it saves a result and when the player copies the system info.
 */
public fun interface SystemInfoSource {
    public fun collect(): Map<String, String>
}
