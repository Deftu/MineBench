package dev.deftu.minebench.core

import dev.deftu.minebench.api.MetricDirection
import dev.deftu.minebench.api.MetricKind

class MetricInfo(
    val id: String,
    val name: String,
    val unit: String,
    val kind: MetricKind,
    val direction: MetricDirection = MetricDirection.NEUTRAL,
    val decimals: Int? = null,
)
