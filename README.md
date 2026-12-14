# Hydrogenium

An independent Minecraft 1.7.10 implementation of the tick optimization ideas behind
[CaffeineMC Lithium](https://github.com/CaffeineMC/lithium), written against the Forge 1.7.10 API for the GT New
Horizons stack. The mod keeps vanilla behaviour and only changes how often work is scheduled: idle mobs run their AI
less often when far from players, settled dropped items merge less often, idle hoppers sleep between inventory scans,
the vanilla mob spawn pass runs on a paced interval, and client chunk ticking is paced on a separate counter. Every
patch is toggleable in game.

## Requirements

Hydrogenium runs on Minecraft 1.7.10 with Forge 10.13.4.1614 and the GT New Horizons runtime stack. Every entry
below is mandatory: the mod does not work without it.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| lwjgl3ify | 3.1.1 | [Modrinth](https://modrinth.com/mod/lwjgl3ify) |
| UniMixins | 0.3.2-all | [Modrinth](https://modrinth.com/mod/unimixins) |
| GTNHLib | 0.12.17 | [Modrinth](https://modrinth.com/mod/gtnhlib) |
| Hodgepodge | 2.8.23 | [Modrinth](https://modrinth.com/mod/hodgepodge) |
| Angelica | 2.2.52 | [Modrinth](https://modrinth.com/mod/angelica) |
| Config UI | 1.3.0 | [GitHub releases](https://github.com/MarryBye/ConfigUI-1.7.10-GMRS/releases) |

lwjgl3ify provides the Java 25 runtime and UniMixins provides Mixin; neither can be skipped. Config UI is our own
library, so download the release jar rather than adding it as a Gradle dependency.

## Installation

### From a release

1. Download `Hydrogenium-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/Hydrogenium-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance.
3. Add every dependency from the table above to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the mod:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `Hydrogenium-<version>-1.7.10-GMRS.jar`. Gradle resolves the
   dependencies from `dependencies.gradle`; assets are part of the repository, so the build downloads nothing else.
   Do not place dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the dependencies on the classpath.

## Optimizations

| Section | Option | Effect |
| --- | --- | --- |
| General | `enabled` | Master switch for every optimization. |
| General | `debugLogging` | Writes diagnostic messages to the log; off by default. |
| AI | `optimizeAi` | Throttles AI updates for idle mobs far from players. |
| AI | `aiThrottleDistance` | Distance in blocks beyond which a mob is throttled. |
| AI | `aiThrottleInterval` | Tick interval between throttled AI updates. |
| Entities | `optimizeEntityCollisions` | Paces entity-to-entity cramming checks for non-player mobs. |
| Entities | `optimizeItemMerge` | Throttles nearby dropped-item merge scans. |
| Entities | `itemMergeInterval` | Ticks between merge scans for settled items. |
| Entities | `optimizeHoppers` | Paces idle hopper inventory and item-pickup scans. |
| Entities | `hopperIdleCooldown` | Ticks an idle hopper sleeps before checking again. |
| Spawning | `optimizeMobSpawning` | Replaces the vanilla spawn pass with a paced, cached implementation. |
| Spawning | `mobSpawnIntervalTicks` | Run the mob spawn pass every N ticks instead of every tick. |
| Client | `optimizeClientChunkTick` | Paces client-side chunk ticking (relight and ambience). |
| Client | `clientChunkTickInterval` | Run client chunk ticking every N client ticks. |

Active transfers, combat, movement and mob spawning caps keep their vanilla rules; only the scheduling of idle work
changes, so a disabled option restores the exact vanilla behaviour.

## Relationship to Lithium

[Lithium](https://github.com/CaffeineMC/lithium) by CaffeineMC is licensed under the **GNU Lesser General Public
License v3.0**. This project does not include or adapt Lithium source code, assets, sounds or other copyrightable
material: every patch here is written for the Forge 1.7.10 API and the 1.7.10 classes, and the classes that Lithium
optimizes do not exist in 1.7.10 in the same form. The shared ground is the set of optimization ideas, which are not
copyrightable.

The mod name does not reference Lithium and implies no endorsement. Hydrogenium is an unofficial community backport,
not a CaffeineMC project. It is not affiliated with, endorsed by, or supported by CaffeineMC, and Lithium's authors
are not responsible for it. Report bugs here, not on Lithium's issue tracker.

## License

The source code and the released jars of this project are licensed under the MIT License; see `LICENSE` and `NOTICE.txt`.
