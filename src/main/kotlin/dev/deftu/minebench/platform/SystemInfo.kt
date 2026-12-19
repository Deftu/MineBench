package dev.deftu.minebench.platform

import dev.deftu.minebench.MineBench
import net.fabricmc.loader.api.FabricLoader
import com.sun.management.OperatingSystemMXBean
import java.lang.management.ManagementFactory
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.io.File
//? if >=1.21.11
import com.mojang.blaze3d.systems.RenderSystem
//? if >=1.21 && <1.21.11
/*import com.mojang.blaze3d.platform.GlUtil*/
//? if >=1.21 && <26.2 {
/*import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11C as GL11
*///?} else if <1.21 {
/*import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GLContext
*///?}

object SystemInfo {
    //? if <26.2 {
    /*private const val NVX_TOTAL_KB = 0x9048
    private const val NVX_AVAILABLE_KB = 0x9049
    private const val ATI_TEXTURE_FREE = 0x87FC
    *///?}

    @Volatile
    private var nvidiaSmi: Boolean? = null

    fun gpu(): GpuInfo {
        //? if >=26.2 {
        val info = RenderSystem.getDevice().deviceInfo
        val integrated = when (info.type().name) {
            "INTEGRATED" -> true
            "DISCRETE" -> false
            else -> null
        }
        return GpuInfo(info.name(), info.vendorName(), info.driverInfo(), info.backendName(), integrated)
        //?} else if >=1.21.11 {
        /*val device = RenderSystem.getDevice()
        return GpuInfo(device.renderer, device.vendor, device.version, device.backendName, null)
        *///?} else if >=1.21 {
        /*return GpuInfo(GlUtil.getRenderer(), GlUtil.getVendor(), GlUtil.getOpenGLVersion(), "OpenGL", null)
        *///?} else {
        /*return GpuInfo(GL11.glGetString(GL11.GL_RENDERER).orEmpty(), GL11.glGetString(GL11.GL_VENDOR).orEmpty(), GL11.glGetString(GL11.GL_VERSION).orEmpty(), "OpenGL", null)
        *///?}
    }

    fun glVram(): Vram? = runCatching {
        //? if >=26.2 {
        null
        //?} else if >=1.21 {
        /*val caps = GL.getCapabilities()
        *///?} else {
        /*val caps = GLContext.getCapabilities()
        *///?}
        //? if <26.2 {
        /*when {
            caps.GL_NVX_gpu_memory_info -> {
                val total = GL11.glGetInteger(NVX_TOTAL_KB) / 1024.0
                Vram(total - GL11.glGetInteger(NVX_AVAILABLE_KB) / 1024.0, total, "GL_NVX_gpu_memory_info")
            }
            caps.GL_ATI_meminfo -> Vram(null, null, "GL_ATI_meminfo, ${GL11.glGetInteger(ATI_TEXTURE_FREE) / 1024} MB free")
            else -> null
        }
        *///?}
    }.getOrNull()

    fun nvidiaVram(): CompletableFuture<Vram?> {
        if (nvidiaSmi == false) return CompletableFuture.completedFuture(null)
        return CompletableFuture.supplyAsync {
            val line = run("nvidia-smi", "--query-gpu=memory.used,memory.total", "--format=csv,noheader,nounits")
            nvidiaSmi = line != null
            val parts = line?.lineSequence()?.firstOrNull()?.split(",")?.map { it.trim().toDoubleOrNull() }
            if (parts == null || parts.size < 2) null else Vram(parts[0], parts[1], "nvidia-smi")
        }
    }

    fun host(): Map<String, Any?> {
        val os = ManagementFactory.getOperatingSystemMXBean()
        // The replacements only exist on Java 14 and newer.
        @Suppress("DEPRECATION")
            val (totalRam, freeRam) = (os as? OperatingSystemMXBean)?.let { it.totalPhysicalMemorySize to it.freePhysicalMemorySize } ?: (0L to 0L)
        val runtime = Runtime.getRuntime()
        return linkedMapOf(
            "cpu" to cpuName(),
            "cpuThreads" to runtime.availableProcessors(),
            "os" to "${System.getProperty("os.name")} ${System.getProperty("os.version")} (${System.getProperty("os.arch")})",
            "ramTotalMb" to totalRam / 1_048_576,
            "ramUsedMb" to (totalRam - freeRam) / 1_048_576,
            "java" to "${System.getProperty("java.version")} (${System.getProperty("java.vm.name")}, ${System.getProperty("java.vendor")})",
            "heapMaxMb" to runtime.maxMemory() / 1_048_576,
            "jvmArgs" to ManagementFactory.getRuntimeMXBean().inputArguments.filter { !it.startsWith("-Dfabric") && !it.contains("token", true) && !it.contains("password", true) },
            "nvidiaSmi" to run("nvidia-smi", "--query-gpu=name,driver_version,memory.total,memory.used", "--format=csv,noheader"),
        )
    }

    fun report(host: Map<String, Any?>, gpu: GpuInfo?, vram: Vram?, refreshRate: Int, gpuTimer: Boolean, spark: Boolean, modInfo: Map<String, Map<String, String>>): Map<String, Any?> {
        val system = LinkedHashMap(host)
        system["gpu"] = gpu?.let { linkedMapOf("renderer" to it.renderer, "vendor" to it.vendor, "driver" to it.version, "backend" to it.backend, "integrated" to it.integrated) }
        system["vram"] = vram?.let { linkedMapOf("usedMb" to it.usedMb, "totalMb" to it.totalMb, "source" to it.source) }
        system["display"] = linkedMapOf("refreshRate" to refreshRate, "fullscreen" to Platform.isFullscreen)
        system["gpuTimer"] = gpuTimer
        system["spark"] = spark
        if (modInfo.isNotEmpty()) system["modInfo"] = modInfo
        return system
    }

    fun mods(): List<String> = FabricLoader.getInstance().allMods
        .map { "${it.metadata.id} ${it.metadata.version.friendlyString}" }
        .sorted()

    private fun cpuName(): String {
        val os = System.getProperty("os.name").lowercase(Locale.ROOT)
        val name = when {
            "win" in os -> run("reg", "query", "HKLM\\HARDWARE\\DESCRIPTION\\System\\CentralProcessor\\0", "/v", "ProcessorNameString")
                ?.lineSequence()?.firstOrNull { "ProcessorNameString" in it }?.substringAfter("REG_SZ")?.trim()

            "mac" in os -> run("sysctl", "-n", "machdep.cpu.brand_string")?.trim()

            else -> runCatching { File("/proc/cpuinfo").readLines().firstOrNull { it.startsWith("model name") }?.substringAfter(":")?.trim() }.getOrNull()
        }
        return name ?: System.getenv("PROCESSOR_IDENTIFIER") ?: "unknown"
    }

    private fun run(vararg command: String): String? {
        val output = File.createTempFile("minebench", ".txt")
        return try {
            val process = ProcessBuilder(*command).redirectErrorStream(true).redirectOutput(output).start()
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                null
            } else if (process.exitValue() == 0) output.readText().trim() else null
        } catch (error: Exception) {
            MineBench.LOGGER.debug("Couldn't run {}", command[0], error)
            null
        } finally {
            output.delete()
        }
    }
}
