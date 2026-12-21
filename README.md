# Hydrogenium

An independent Minecraft 1.7.10 implementation of the tick optimization ideas behind
[CaffeineMC Lithium](https://github.com/CaffeineMC/lithium), written against the Forge 1.7.10 API. The mod keeps
vanilla behaviour and only changes how often work is scheduled: idle mobs run their AI less often when far from
players, settled dropped items merge less often, idle hoppers sleep between inventory scans, the vanilla mob spawn
pass runs on a paced interval, and client chunk ticking is paced on a separate counter. Every patch is toggleable in
game.

## Requirements

Hydrogenium runs on Minecraft 1.7.10 with Forge 10.13.4.1614. Every entry below is mandatory.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| MBUI | 2.1.0 | [GitHub releases](https://github.com/MarryBye/MBUI-1.7.10-GMRS/releases) |
| UniMixins | 0.3.2 | [GitHub releases](https://github.com/LegacyModdingMC/UniMixins/releases) |

MBUI provides the in-game configuration screen and UniMixins provides Mixin. Download the release jars for both
mods rather than adding them as loose libraries.

## Compatible and tested mods

- Minecraft Forge 10.13.4.1614
- MBUI 2.1.0
- UniMixins 0.3.2

Hydrogenium has no optional mod dependencies.

## Installation

### From Releases

1. Download `Hydrogenium-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/Hydrogenium-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance.
3. Add every dependency from the Requirements table to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From Source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the mod:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `Hydrogenium-<version>-1.7.10-GMRS.jar`. Gradle resolves the
   dependencies from `dependencies.gradle`; assets are part of the repository. Do not place dependency jars in
   `libs/`.
4. `./gradlew runClient` starts a development client with the dependencies on the classpath.

## Configuration

Every option is available in the in-game configuration screen opened from the Forge mod list. Changes are staged
until Apply and are then saved to the config file.

| Section | Option | Effect |
| --- | --- | --- |
| General | `enabled` | Master switch for every optimization. |
| General | `debugLogging` | Writes diagnostic messages to the log. Off by default. |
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
| Client | `optimizeClientChunkTick` | Paces client-side chunk ticking and relight checks. |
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

MIT. See [LICENSE](LICENSE) and [NOTICE.txt](NOTICE.txt).
