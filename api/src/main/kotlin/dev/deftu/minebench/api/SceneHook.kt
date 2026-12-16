package dev.deftu.minebench.api

/**
 * Adds to a scene. [setup] runs once per repeat, after the world is ready and before the warm-up;
 * [tick] runs every game tick until the timed run ends. Both run on the integrated server thread,
 * so the hook can change the world directly.
 */
public interface SceneHook {
    public fun setup(scene: SceneContext)

    /** Moves the scene along. Keep it cheap: it runs during measurement. */
    public fun tick(scene: SceneContext) {}
}
