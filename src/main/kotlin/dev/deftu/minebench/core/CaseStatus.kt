package dev.deftu.minebench.core

enum class CaseStatus(val id: String) {
    OK("ok"), UNAVAILABLE("unavailable"), SKIPPED("skipped"), FAILED("failed"), CANCELLED("cancelled");

    companion object {
        fun byId(id: String): CaseStatus = entries.firstOrNull { it.id == id } ?: FAILED
    }
}
