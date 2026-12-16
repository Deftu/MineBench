package dev.deftu.minebench.core

import com.google.gson.Gson
import com.google.gson.GsonBuilder

object Json {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().serializeNulls().disableHtmlEscaping().create()

    fun write(value: Any?): String = gson.toJson(value) + "\n"

    fun parse(text: String): Any? = gson.fromJson(text, Any::class.java)
}
