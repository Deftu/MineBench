package dev.deftu.minebench.platform

class Knob(val id: String, private val reader: () -> Any, private val writer: (Any) -> Unit) {
    fun read(): Any = reader()

    fun write(value: Any) {
        if (read() != value) writer(value)
    }
}
