package dev.deftu.minebench.api

public fun interface ReadyCheck {
    public fun isReady(context: CaseContext): Boolean
}
