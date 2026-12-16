package dev.deftu.minebench.screen

import dev.deftu.minebench.platform.Platform
//? if >=1.21 {
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.layouts.GridLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
//?} else {
/*import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.widget.ButtonWidget
*///?}

object MineBenchScreens {
    //? if >=1.21 {
    @JvmStatic
    fun addOptionsButton(screen: Screen, grid: GridLayout) {
        val button = Button.builder(Component.literal("MineBench")) { Platform.setScreen(MainScreen(screen)) }.width(150).build()
        grid.addChild(button, 5, 0)
    }
    //?} else {
    /*private const val LEGACY_BUTTON_ID = 0x4D42

    @JvmStatic
    fun legacyOptionsButton(width: Int, height: Int): ButtonWidget = ButtonWidget(LEGACY_BUTTON_ID, width / 2 - 155, height / 6 + 18, 150, 20, "MineBench")

    @JvmStatic
    fun onLegacyOptionsClick(screen: Screen, button: ButtonWidget) {
        if (button.id == LEGACY_BUTTON_ID) Platform.setScreen(MainScreen(screen))
    }
    *///?}
}
