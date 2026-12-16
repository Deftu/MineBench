package dev.deftu.minebench.screen

import dev.deftu.minebench.platform.Platform
import java.io.File
//? if >=1.21 {
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
//?} else {
/*import net.minecraft.client.gui.GuiElement
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.widget.ButtonWidget as Button
import java.awt.Desktop
*///?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor
//?} else if >=1.21 {
/*import net.minecraft.client.gui.GuiGraphics
*///?}
//? if >=26.3 {
import com.mojang.blaze3d.Blaze3D
//?} else if >=1.21.11 {
/*import net.minecraft.util.Util
*///?} else if >=1.21 {
/*import net.minecraft.Util
*///?}

//? if >=1.21 {
abstract class BenchScreen(title: String, protected val parent: Screen?) : Screen(Component.literal(title)) {
//?} else {
/*abstract class BenchScreen(title: String, protected val parent: Screen?) : Screen() {
*///?}
    //? if >=26.1 {
    private var graphics: GuiGraphicsExtractor? = null
    //?} else if >=1.21 {
    /*private var graphics: GuiGraphics? = null
    *///?} else {
    /*private val actions = HashMap<Int, () -> Unit>()
    *///?}

    protected abstract fun build()

    protected abstract fun draw()

    override fun init() {
        //? if <1.21
        /*actions.clear()*/
        build()
    }

    //? if >=26.4 {
    /*override fun extractRenderState(graphics: GuiGraphicsExtractor) {
        super.extractRenderState(graphics)
    *///?} else if >=26.1 {
    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, delta)
    //?} else if >=1.21 {
    /*override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.render(graphics, mouseX, mouseY, delta)
    *///?} else {
    /*override fun render(mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground()
        super.render(mouseX, mouseY, delta)
    *///?}
        //? if >=1.21
        this.graphics = graphics
        draw()
        //? if >=1.21
        this.graphics = null
    }

    protected fun button(x: Int, y: Int, width: Int, height: Int, label: String, action: () -> Unit): BenchButton {
        //? if >=1.21 {
        val widget = Button.builder(Component.literal(label)) { action() }.bounds(x, y, width, height).build()
        addRenderableWidget(widget)
        //?} else {
        /*val widget = Button(buttons.size, x, y, width, height, label)
        buttons.add(widget)
        actions[widget.id] = action
        *///?}
        return BenchButton(widget)
    }

    //? if >=1.21 {
    override fun onClose() {
        close()
    }
    //?} else {
    /*override fun buttonClicked(button: Button) {
        actions[button.id]?.invoke()
    }

    override fun keyPressed(character: Char, key: Int) {
        if (key == 1) close() else super.keyPressed(character, key)
    }
    *///?}

    protected fun refresh() {
        //? if >=1.21 {
        rebuildWidgets()
        //?} else {
        /*buttons.clear()
        init()
        *///?}
    }

    protected fun close() {
        Platform.setScreen(parent)
    }

    protected fun textWidth(text: String): Int {
        //? if >=1.21 {
        return font.width(text)
        //?} else {
        /*return textRenderer.getWidth(text)
        *///?}
    }

    protected fun text(text: String, x: Int, y: Int, color: Int = WHITE) {
        //? if >=26.1 {
        graphics?.text(font, text, x, y, color)
        //?} else if >=1.21 {
        /*graphics?.drawString(font, text, x, y, color)
        *///?} else {
        /*textRenderer.drawWithShadow(text, x.toFloat(), y.toFloat(), color)
        *///?}
    }

    protected fun centered(text: String, y: Int, color: Int = WHITE) {
        text(text, (width - textWidth(text)) / 2, y, color)
    }

    protected fun rect(x1: Int, y1: Int, x2: Int, y2: Int, color: Int) {
        //? if >=1.21 {
        graphics?.fill(x1, y1, x2, y2, color)
        //?} else {
        /*GuiElement.fill(x1, y1, x2, y2, color)
        *///?}
    }

    protected fun copyToClipboard(text: String) {
        //? if >=1.21 {
        Platform.mc.keyboardHandler.setClipboard(text)
        //?} else {
        /*setClipboard(text)
        *///?}
    }

    protected fun openFolder(folder: File) {
        folder.mkdirs()
        //? if >=26.3 {
        Blaze3D.openPath(folder.toPath())
        //?} else if >=1.21 {
        /*Util.getPlatform().openFile(folder)
        *///?} else {
        /*runCatching { Desktop.getDesktop().open(folder) }
        *///?}
    }

    companion object {
        const val WHITE = 0xFFFFFFFF.toInt()
        const val GRAY = 0xFFA0A0A0.toInt()
        const val RED = 0xFFFF5555.toInt()
        const val YELLOW = 0xFFFFFF55.toInt()
        const val GREEN = 0xFF55FF55.toInt()
    }
}
