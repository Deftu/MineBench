package dev.deftu.minebench.run

import me.lucko.spark.api.SparkProvider
import me.lucko.spark.api.statistic.StatisticWindow.CpuUsage
import me.lucko.spark.api.statistic.StatisticWindow.MillisPerTick

object SparkStats {
    fun record(metrics: CaseMetrics, cpuProcess: String, cpuSystem: String, mspt: String) {
        val spark = SparkProvider.get()
        metrics[cpuProcess]?.record(spark.cpuProcess().poll(CpuUsage.SECONDS_10) * 100)
        metrics[cpuSystem]?.record(spark.cpuSystem().poll(CpuUsage.SECONDS_10) * 100)
        val tick = spark.mspt()?.poll(MillisPerTick.SECONDS_10) ?: return
        metrics[mspt]?.record(tick.mean())
    }
}
