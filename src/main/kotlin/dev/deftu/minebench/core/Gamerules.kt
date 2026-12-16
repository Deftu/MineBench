package dev.deftu.minebench.core

import dev.deftu.minebench.api.Weather

object Gamerules {
    private enum class Rule { DAYLIGHT, WEATHER, RANDOM_TICK, FIRE, MOBS, PHANTOMS, PATROLS, TRADERS, WARDENS }

    private val names: Map<RuleSet, Map<Rule, Pair<String, String>>> = mapOf(
        RuleSet.LEGACY to mapOf(
            Rule.DAYLIGHT to ("doDaylightCycle" to "false"),
            Rule.RANDOM_TICK to ("randomTickSpeed" to "0"),
            Rule.FIRE to ("doFireTick" to "false"),
            Rule.MOBS to ("doMobSpawning" to "false"),
        ),
        RuleSet.CAMEL_CASE to mapOf(
            Rule.DAYLIGHT to ("doDaylightCycle" to "false"),
            Rule.WEATHER to ("doWeatherCycle" to "false"),
            Rule.RANDOM_TICK to ("randomTickSpeed" to "0"),
            Rule.FIRE to ("doFireTick" to "false"),
            Rule.MOBS to ("doMobSpawning" to "false"),
            Rule.PHANTOMS to ("doInsomnia" to "false"),
            Rule.PATROLS to ("doPatrolSpawning" to "false"),
            Rule.TRADERS to ("doTraderSpawning" to "false"),
            Rule.WARDENS to ("doWardenSpawning" to "false"),
        ),
        RuleSet.SNAKE_CASE to mapOf(
            Rule.DAYLIGHT to ("advance_time" to "false"),
            Rule.WEATHER to ("advance_weather" to "false"),
            Rule.RANDOM_TICK to ("random_tick_speed" to "0"),
            Rule.FIRE to ("fire_spread_radius_around_player" to "0"),
            Rule.MOBS to ("spawn_mobs" to "false"),
            Rule.PHANTOMS to ("spawn_phantoms" to "false"),
            Rule.PATROLS to ("spawn_patrols" to "false"),
            Rule.TRADERS to ("spawn_wandering_traders" to "false"),
            Rule.WARDENS to ("spawn_wardens" to "false"),
        ),
    )

    const val NOON = 6000

    fun commands(set: RuleSet): List<String> {
        val rules = names.getValue(set).values.map { (name, value) -> "gamerule $name $value" }
        return rules + listOf(time(NOON), weather(set, Weather.CLEAR))
    }

    fun time(ticks: Int): String = "time set $ticks"

    fun weather(set: RuleSet, weather: Weather): String {
        val name = weather.name.lowercase()
        return if (set == RuleSet.LEGACY) "weather $name 1000000" else "weather $name"
    }

    fun spectator(set: RuleSet): String = if (set == RuleSet.LEGACY) "gamemode 3 @a" else "gamemode spectator @a"

    fun teleport(x: Double, y: Double, z: Double, yaw: Float, pitch: Float): String = "tp @a $x $y $z $yaw $pitch"

    fun clearEntities(set: RuleSet): String = if (set == RuleSet.LEGACY) "kill @e[type=!Player]" else "kill @e[type=!player]"
}
