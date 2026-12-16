package dev.deftu.minebench.api

/**
 * Times spans of work inside a frame. Call [begin] and [end] on the render thread around the work;
 * several spans in one frame add up to that frame's value. Spans outside the timed run are
 * ignored, and neither call allocates.
 *
 * A GPU timer counts up to 8 spans per frame and ignores the rest. Its results arrive a few frames
 * late, so the last frames of a run may be missing.
 */
public interface FrameTimer {
    public fun begin()

    public fun end()
}
