# MineBench

A repeatable benchmark for Minecraft. Every run uses the same world, settings and camera paths, so two results compare directly.

---

[![Discord Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/social/discord-singular_64h.png)](https://discord.gg/ubpYRpUknB)
[![Ko-Fi Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/donate/kofi-singular_64h.png)](https://go.deftu.dev/kofi)
[![Modrinth Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/modrinth_64h.png)](https://modrinth.com/mod/xOqdRaTD)
[![CurseForge Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/curseforge_64h.png)](https://www.curseforge.com/projects/1881513)

---

## What it does
FPS numbers from two people, or from one person on two different days, rarely compare. Each test happens in a different world, looking at different things with different settings, and those change the result more than the mod being tested does.

MineBench runs every test in the same world, with the same settings and the same camera. A result from before a mod update lines up with one from after it, and a result from one PC lines up with one from another.

### The benchmark
MineBench ships its own pre-set worlds, and three kinds of case:
- Flight: the camera flies a fixed path over the terrain and a village.
- Static terrain: the camera holds still on the busiest scene.
- Sky: the camera looks at an empty sky, which shows the fixed cost per frame.

Each case waits until every chunk is built and fully lit, warms up for 5 seconds and then measures for 20 seconds. This ensures as little ingame variance per run as possible. Every case runs 3 times, interleaved with the others, and the results show the median.

During a run, VSync, the frame rate cap, clouds and the HUD are off. You choose between your own video settings and MineBench's preset (Fancy graphics, 12 chunks, a 1920x1080 window). MineBench puts back everything it changes, even if the run fails or the game closes/crashes mid-run.

### What it records
- Average FPS, 1% and 0.1% lows, and frame time percentiles
- GPU time per frame, where possible (some GPU drivers may not support it)
- Heap use, garbage collection, and VRAM where possible (some GPU drivers may not support it)
- CPU use and server tick time when [spark][spark] is installed
- Your CPU, GPU, driver, OS, Java, RAM, mod list and every video setting
- Warnings when the window lost focus, the driver forced VSync on, the game ran on an integrated GPU, or runs disagree by more than 5%

MineBench saves results to `minebench/results` in the game folder as JSON and CSV. You can mark one result as a baseline and compare others against it.

---

## How do I use it?
Run `/minebench`, pick a benchmark and press **Run**. If you're in a world, MineBench leaves it first. You can also turn on a MineBench button in the Options screen from there.

MineBench ignores your mouse during a run, so accidentally clicking can't move the camera or open a menu, which would taint the run. Middle-clicking gives you access to your mouse again.

**Copy system info** puts your hardware, settings and mod list on the clipboard.

### From the command line
Start Minecraft with `-Dminebench.run=<suite>` to run a benchmark as soon as the title screen shows. MineBench saves the results and automatically closes the game when it's done.

| Property | Meaning |
| --- | --- |
| `minebench.run` | Suite id, `default` for the built-in one. Add `:case,case` to run only some cases, for example `minebench:default:sky,static`. |
| `minebench.settings` | `own` (default) or `preset` |
| `minebench.repeats` | Runs per case, 3 by default |
| `minebench.warmup` | Warm-up seconds, 5 by default |
| `minebench.measure` | Timed seconds, 20 by default |

---

## Adding your own benchmarks
Other mods can add suites through the API, a separate artifact under the MIT licence:

```kotlin
dependencies {
    compileOnly("dev.deftu:minebench-api:0.1.0")
}
```

Register a `minebench` entrypoint in your `fabric.mod.json`. It works on Fabric and Ornithe:

```json
"entrypoints": {
    "minebench": ["com.example.ExampleBenchmarks"]
}
```

```kotlin
object ExampleBenchmarks : MineBenchEntrypoint {
    override fun registerSuites(registry: SuiteRegistry) {
        registry.register(
            BenchmarkSuite.builder("example:mobs", "Example: mobs")
                .description("Static terrain with and without 50 cows.")
                .addCase(BenchmarkCase.builder("empty", "No mobs").scene(Scene.staticTerrain()).build())
                .addCase(
                    BenchmarkCase.builder("cows", "50 cows")
                        .scene(Scene.staticTerrain().withHook(object : SceneHook {
                            override fun setup(scene: SceneContext) {
                                for (i in 0 until 50) {
                                    scene.spawnEntity("minecraft:cow", scene.cameraX + (i % 10) * 2, scene.cameraY - 10, scene.cameraZ + 8 + (i / 10) * 2, 0f)
                                }
                            }
                        }))
                        .build()
                )
                .build()
        )
    }
}
```

- A case that can't run returns `Availability.unavailable("reason")` from `.availability { }`, or lists the mods it needs with `.requiresMod("modid")`. MineBench skips it and shows the reason.
- `.ready { }` holds back the timed run until your mod is ready, for example while shaders compile. If it isn't ready within the ready timeout, the case fails with a reason.
- `.onFrame { }` runs once per measured frame, after the frame is drawn. Its time counts toward the frame, so keep it cheap and don't allocate.
- `context.skip(reason)` and `context.fail(reason)` stop a case from setup, the ready check, `onFrame` or a scene hook. The suite moves on to the next case.
- `context.metric(...)` gives you a per-frame, per-run or counter metric. Pass a `MetricSpec` to say whether higher or lower is better and how many decimals to show.
- `context.gpuTimer(id, name)` and `context.cpuTimer(id, name)` time your own work in milliseconds per frame.
- `context.warn(message)` and `context.note(key, value)` add lines under the case in the results.
- `.timing(...)` changes the warm-up, timed run and repeats for one case. `.settings(...)` changes its render distance, simulation distance or graphics.
- `Scene.path(cameraPath)` flies your own camera path and `Scene.fixed(...)` holds the camera still. `.withTime(...)` and `.withWeather(...)` set the time of day and weather.
- After every run, MineBench removes the entities a scene hook spawned, puts back the blocks it placed with `scene.setBlock`, and runs the actions passed to `scene.onCleanup`.
- `.reference(caseId)` on a suite shows the other cases as a change from that one.
- `registry.addListener(...)` hears when suites start and finish, with each case's numbers. `registry.addSystemInfo { }` adds your mod's details to the system report.
- `BenchmarkControl.get()` starts and stops runs from code, and `BenchmarkStatus.isMeasuring` tells your mod when a timed run is in progress.

---

## Requirements
- Fabric Loader, or Ornithe on 1.8.9
- Fabric Language Kotlin

## Supported versions
1.8.9, 1.21.1, 1.21.11, 26.1, 26.2, 26.3 and 26.4.

---

[![BisectHosting](https://www.bisecthosting.com/partners/custom-banners/8fb6621b-811a-473b-9087-c8c42b50e74c.png)](https://go.deftu.dev/bisect)

---

**This project is licensed under [AGPL-3.0-or-later][agpl]. The API in `api/` is licensed under [MIT](api/LICENSE.md).**

**&copy; 2026 Deftu**

[spark]: https://spark.lucko.me
[agpl]: https://www.gnu.org/licenses/agpl-3.0.en.html
