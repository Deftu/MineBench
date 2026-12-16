package dev.deftu.minebench.screen

//? if >=1.21 {
import net.minecraft.client.gui.components.Button
import net.minecraft.network.chat.Component
//?} else {
/*import net.minecraft.client.gui.widget.ButtonWidget as Button
*///?}

class BenchButton internal constructor(private val widget: Button) {
    fun label(text: String) {
        //? if >=1.21 {
        widget.message = Component.literal(text)
        //?} else {
        /*widget.message = text
        *///?}
    }

    var active: Boolean
        get() = widget.active
        set(value) {
            widget.active = value
        }
}
