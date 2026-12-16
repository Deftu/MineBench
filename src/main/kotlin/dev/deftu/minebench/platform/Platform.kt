package dev.deftu.minebench.platform

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.server.MinecraftServer
import java.io.File
//? if >=1.21 {
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.commands.CommandSource
//?} else {
/*import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.screen.menu.TitleScreen
import org.lwjgl.opengl.Display
import org.lwjgl.opengl.DisplayMode
*///?}
//? if >=1.21.10
import net.minecraft.client.multiplayer.ClientLevel
//? if >=1.21.11
import net.minecraft.server.permissions.LevelBasedPermissionSet
//? if >=26.3 {
import org.lwjgl.sdl.SDLVideo
//?} else if >=1.21 {
/*import org.lwjgl.glfw.GLFW
*///?}

object Platform {
    val mc: Minecraft
        get() = Minecraft.getInstance()

    val minecraftVersion: String
        get() = FabricLoader.getInstance().getModContainer("minecraft").map { it.metadata.version.friendlyString }.orElse("unknown")

    val gameDirectory: File
        //? if >=1.21 {
        get() = mc.gameDirectory
        //?} else {
        /*get() = mc.gameDir
        *///?}

    val screen: Screen?
        //? if >=26.2 {
        get() = mc.gui.screen()
        //?} else {
        /*get() = mc.screen
        *///?}

    fun setScreen(screen: Screen?) {
        //? if >=26.2 {
        mc.gui.setScreen(screen)
        //?} else if >=1.21 {
        /*mc.setScreen(screen)
        *///?} else {
        /*mc.openScreen(screen)
        *///?}
    }

    fun titleScreen(): Screen = TitleScreen()

    val inWorld: Boolean
        //? if >=1.21 {
        get() = mc.level != null && mc.player != null
        //?} else {
        /*get() = mc.world != null && mc.player != null
        *///?}

    val isWindowFocused: Boolean
        //? if >=1.21 {
        get() = mc.isWindowActive
        //?} else {
        /*get() = Display.isActive()
        *///?}

    val windowWidth: Int
        //? if >=1.21 {
        get() = mc.window.width
        //?} else {
        /*get() = mc.width
        *///?}

    val windowHeight: Int
        //? if >=1.21 {
        get() = mc.window.height
        //?} else {
        /*get() = mc.height
        *///?}

    val isFullscreen: Boolean
        //? if >=26.3 {
        get() = mc.window.isExclusiveFullscreen
        //?} else if >=1.21 {
        /*get() = mc.window.isFullscreen
        *///?} else {
        /*get() = Display.isFullscreen()
        *///?}

    fun refreshRate(): Int {
        //? if >=26.3 {
        val display = SDLVideo.SDL_GetDisplayForWindow(windowHandle)
        if (display == 0) return 0
        return SDLVideo.SDL_GetCurrentDisplayMode(display)?.refresh_rate()?.toInt() ?: 0
        //?} else if >=1.21 {
        /*val monitor = mc.window.findBestMonitor() ?: return 0
        return monitor.currentMode.refreshRate
        *///?} else {
        /*return Display.getDisplayMode().frequency
        *///?}
    }

    //? if >=1.21 {
    private val windowHandle: Long
        //? if >=1.21.9 {
        get() = mc.window.handle()
        //?} else {
        /*get() = mc.window.window
        *///?}
    //?}

    fun setWindowSize(width: Int, height: Int): Boolean {
        if (isFullscreen) return false
        //? if >=26.3 {
        if (SDLVideo.SDL_GetWindowFlags(windowHandle) and SDLVideo.SDL_WINDOW_MAXIMIZED != 0L) return false
        //?} else if >=1.21 {
        /*if (GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE) return false
        *///?}
        //? if >=1.21 {
        mc.window.setWindowed(width, height)
        //?} else {
        /*Display.setDisplayMode(DisplayMode(width, height))
        *///?}
        return true
    }

    val integratedServer: MinecraftServer?
        //? if >=1.21 {
        get() = mc.singleplayerServer
        //?} else {
        /*get() = mc.getServer()
        *///?}

    fun executeOnClient(task: Runnable) {
        //? if >=1.21 {
        mc.execute(task)
        //?} else {
        /*mc.executeTask(task)
        *///?}
    }

    fun executeOnServer(server: MinecraftServer, task: Runnable) {
        //? if >=1.21 {
        server.execute(task)
        //?} else {
        /*server.executeTask(task)
        *///?}
    }

    //? if >=1.21.11 {
    private val OWNER = LevelBasedPermissionSet.OWNER
    //?} else if >=1.21 {
    /*private const val OWNER = 4
    *///?}

    fun runCommand(server: MinecraftServer, command: String) {
        //? if >=1.21 {
        val source = server.createCommandSourceStack()?.withSource(CommandSource.NULL)?.withPermission(OWNER) ?: return
        server.commands.performPrefixedCommand(source, command)
        //?} else {
        /*server.getCommandHandler().run(server, command)
        *///?}
    }

    fun openWorld(folder: String) {
        //? if >=1.21 {
        mc.createWorldOpenFlows().openWorld(folder) { setScreen(TitleScreen()) }
        //?} else {
        /*mc.startGame(folder, folder, null)
        *///?}
    }

    fun leaveWorld() {
        //? if >=1.21.10 {
        mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE)
        //?} else if >=1.21 {
        /*mc.level?.disconnect()
        mc.disconnect()
        *///?} else {
        /*mc.world?.disconnect()
        mc.setWorld(null)
        *///?}
    }

    fun releaseMouse() {
        //? if >=1.21 {
        mc.mouseHandler.releaseMouse()
        //?} else {
        /*mc.unlockMouse()
        *///?}
    }

    fun clearToasts() {
        //? if >=26.2 {
        mc.gui.toastManager().clear()
        //?} else if >=1.21.2 {
        /*mc.toastManager.clear()
        *///?} else if >=1.21 {
        /*mc.toasts.clear()
        *///?} else {
        /*mc.toast.clear()
        *///?}
    }

    fun quit() {
        mc.stop()
    }
}
