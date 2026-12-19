package dev.deftu.minebench.platform

import dev.deftu.minebench.run.SampleBuffer
//? if >=26.2 {
import com.mojang.blaze3d.systems.RenderSystem
//?} else if >=1.21 {
/*import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL15C as GL15
import org.lwjgl.opengl.GL33C as GL33
*///?} else {
/*import org.lwjgl.opengl.GL15
import org.lwjgl.opengl.GL33
import org.lwjgl.opengl.GLContext
*///?}
//? if >=26.3 {
import com.mojang.renderpearl.api.commands.GpuQueryPool
//?} else if >=26.2 {
/*import com.mojang.blaze3d.systems.GpuQueryPool
*///?}

// Results arrive a few frames late, so each frame takes one of SLOTS slots that stays busy until read.
class GpuQueries(private val spans: Int) {
    private val pending = BooleanArray(SLOTS)
    private val counted = BooleanArray(SLOTS)
    private val used = IntArray(SLOTS)
    private var slot = -1
    private var open = false
    private var initialized = false

    var supported = false
        private set

    var samples: SampleBuffer? = null

    //? if >=26.2 {
    private var pool: GpuQueryPool? = null
    private var periodNanos = 1f
    //?} else {
    /*private val queries = IntArray(SLOTS * spans * 2)
    *///?}

    private fun init() {
        initialized = true
        supported = runCatching {
            //? if >=26.2 {
            val device = RenderSystem.getDevice()
            pool = device.createTimestampQueryPool(SLOTS * spans * 2)
            periodNanos = device.deviceInfo.timestampPeriod()
            true
            //?} else if >=1.21 {
            /*val caps = GL.getCapabilities()
            *///?} else {
            /*val caps = GLContext.getCapabilities()
            *///?}
            //? if <26.2 {
            /*if (!caps.OpenGL33 && !caps.GL_ARB_timer_query) return@runCatching false
            for (i in queries.indices) queries[i] = GL15.glGenQueries()
            true
            *///?}
        }.getOrDefault(false)
    }

    fun frameStart(measuring: Boolean) {
        if (!initialized) init()
        if (!supported) return
        poll()
        val next = (slot + 1) % SLOTS
        open = false
        if (pending[next]) {
            slot = -1
            return
        }
        slot = next
        used[next] = 0
        counted[next] = measuring
    }

    fun begin() {
        val current = slot
        if (current < 0 || open || used[current] == spans) return
        timestamp(index(current, used[current]))
        open = true
    }

    fun end() {
        val current = slot
        if (current < 0 || !open) return
        timestamp(index(current, used[current]) + 1)
        used[current]++
        open = false
    }

    fun frameEnd() {
        val current = slot
        if (current < 0) return
        end()
        if (used[current] > 0) pending[current] = true
        slot = -1
    }

    fun discard() {
        pending.fill(false)
        slot = -1
        open = false
    }

    fun close() {
        if (!supported) return
        supported = false
        //? if >=26.2 {
        pool?.close()
        pool = null
        //?} else {
        /*for (query in queries) GL15.glDeleteQueries(query)
        *///?}
    }

    private fun index(slot: Int, span: Int): Int = (slot * spans + span) * 2

    private fun poll() {
        for (i in 0 until SLOTS) {
            if (!pending[i]) continue
            var total = 0L
            var ready = true
            for (span in 0 until used[i]) {
                val nanos = result(index(i, span))
                if (nanos < 0) {
                    ready = false
                    break
                }
                total += nanos
            }
            if (!ready) continue
            pending[i] = false
            if (counted[i]) samples?.add(total / 1_000_000.0)
        }
    }

    private fun timestamp(index: Int) {
        //? if >=26.2 {
        RenderSystem.getDevice().createCommandEncoder().writeTimestamp(checkNotNull(pool), index)
        //?} else {
        /*GL33.glQueryCounter(queries[index], GL33.GL_TIMESTAMP)
        *///?}
    }

    private fun result(start: Int): Long {
        //? if >=26.2 {
        // The 26.2+ query pool only hands out OptionalLong results; there is no allocation-free read.
        val pool = checkNotNull(pool)
        val end = pool.getValue(start + 1)
        if (!end.isPresent) return -1
        val begin = pool.getValue(start)
        if (!begin.isPresent) return -1
        return ((end.asLong - begin.asLong) * periodNanos).toLong()
        //?} else {
        /*if (GL15.glGetQueryObjecti(queries[start + 1], GL15.GL_QUERY_RESULT_AVAILABLE) == 0) return -1
        return GL33.glGetQueryObjecti64(queries[start + 1], GL15.GL_QUERY_RESULT) - GL33.glGetQueryObjecti64(queries[start], GL15.GL_QUERY_RESULT)
        *///?}
    }

    companion object {
        const val SLOTS = 8
    }
}
