# Hydrogenium

Hydrogenium is an independent Minecraft 1.7.10 implementation of tick optimization ideas inspired by
[CaffeineMC Lithium](https://github.com/CaffeineMC/lithium). It keeps vanilla mechanics and targets specific hot
paths: block collision collection, chunk entity lookup, pathfinding, AI task scheduling, nearest player search,
scheduled block ticks, chunk block access, hopper transfers, math lookups, redstone wire updates and mob spawning.
Every module is controlled by an early mixin configuration plugin and can be disabled individually.

## Requirements

Hydrogenium runs on Minecraft 1.7.10 with Forge 10.13.4.1614. Every entry below is mandatory.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| MBUI | 2.1.0 | [GitHub releases](https://github.com/MarryBye/MBUI-1.7.10-GMRS/releases) |
| UniMixins | 0.3.2 | [GitHub releases](https://github.com/LegacyModdingMC/UniMixins/releases) |

MBUI provides the in-game configuration screen and UniMixins provides Mixin and MixinExtras.

## Compatible and tested mods

- Minecraft Forge 10.13.4.1614
- MBUI 2.1.0
- UniMixins 0.3.2

Hydrogenium has no optional mod dependencies. The mixin plugin detects Hodgepodge, Angelica, ArchaicFix,
CustomMobSpawner, ProjectRed and RedLogic through classpath resources and automatically skips modules that patch the
same classes. The general force option overrides this detection.

## Installation

### From Releases

1. Download `Hydrogenium-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/Hydrogenium-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not playable.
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
4. `./gradlew runClient` starts a development client and `./gradlew runServer25` starts a development dedicated
   server.

## Configuration

Every option is available in the in-game configuration screen opened from the Forge mod list. Changes are staged
until Apply and are then saved to the config file. Module switches are written to `config/hydrogenium-mixins.properties`
and take effect on the next game launch.

| Section | Option | Default | Effect |
| --- | --- | --- | --- |
| General | `enabled` | on | Master switch for every optimization. |
| General | `debugLogging` | off | Writes diagnostics and mixin module decisions to the log. |
| General | `forceEnableConflictingMods` | off | Applies modules even when a conflicting mod is detected. Restart required. |
| Block Collisions | `optimizeBlockCollisions` | on | Caches chunks and empty sections during block collision collection. Restart required. |
| Entities | `optimizeEntityLookup` | on | Uses indexed chunk entity scans and skips full-stack merge searches. Restart required. |
| Entities | `optimizePlayerLookup` | on | Rejects distant players before squared distance calculation. Restart required. |
| Entities | `optimizeHoppers` | on | Skips impossible hopper searches while preserving vanilla cooldowns. Restart required. |
| AI | `optimizePathfinding` | on | Reduces block lookups in path obstacle checks and simplifies heap sorting. Restart required. |
| AI | `optimizeAiTasks` | on | Removes iterators from AI task updates and uses active mutex masks. Restart required. |
| World | `optimizeWorldTicks` | on | Indexes scheduled block ticks by chunk for fast chunk saves and unloads. Restart required. |
| World | `optimizeChunkBlockAccess` | on | Simplifies chunk block and metadata lookups. Restart required. |
| Math | `optimizeMath` | on | Uses a compact sine table for MathHelper sine and cosine. Restart required. |
| Redstone | `optimizeRedstone` | on | Batches redstone wire neighbor updates in a deduplicated primitive buffer. Restart required. |
| Spawning | `optimizeMobSpawning` | on | Replaces the vanilla spawn pass with a cached allocation-free implementation. Restart required. |
| Spawning | `mobSpawnIntervalTicks` | 1 | Runs the mob spawn pass every N ticks. Animal spawn ticks are never skipped. |
| Experimental | `optimizeAi` | off | Skips AI updates for distant idle mobs. Changes vanilla movement and despawn timing. |
| Experimental | `aiThrottleDistance` | 40 | Distance in blocks beyond which idle mobs skip AI updates. |
| Experimental | `aiThrottleInterval` | 4 | Tick interval for throttled distant mob AI. |
| Experimental | `optimizeEntityCollisions` | off | Skips mob-to-mob pushing checks every second tick. |
| Experimental | `optimizeItemMerge` | off | Delays nearby dropped-item merge scans. |
| Experimental | `itemMergeInterval` | 20 | Ticks between nearby item merge scans for settled items. |
| Experimental | `optimizeClientChunkTick` | off | Skips client chunk ticking on some ticks. |
| Experimental | `clientChunkTickInterval` | 2 | Runs client chunk ticking every N client ticks. |

A disabled option restores the exact vanilla behaviour for that path. Experimental options change vanilla scheduling
and are disabled by default.

## Relationship to Lithium

[Lithium](https://github.com/CaffeineMC/lithium) by CaffeineMC is licensed under the GNU Lesser General Public
License v3.0. This project does not include or adapt Lithium source code, assets, sounds or other copyrightable
material: every patch here is written for the Forge 1.7.10 API and the 1.7.10 classes, and the classes that Lithium
optimizes do not exist in 1.7.10 in the same form. The shared ground is the set of optimization ideas, which are not
copyrightable.

The mod name does not reference Lithium and implies no endorsement. Hydrogenium is an unofficial community backport,
not a CaffeineMC project. It is not affiliated with, endorsed by, or supported by CaffeineMC, and Lithium's authors
are not responsible for it. Report bugs here, not on Lithium's issue tracker.

## License

MIT. See [LICENSE](LICENSE) and [NOTICE.txt](NOTICE.txt).
