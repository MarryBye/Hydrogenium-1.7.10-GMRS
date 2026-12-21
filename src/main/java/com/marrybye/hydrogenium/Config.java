package com.marrybye.hydrogenium;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import net.minecraftforge.common.config.Configuration;

import com.marrybye.hydrogenium.mixinplugin.EarlyConfig;

public class Config {

    public static boolean enabled = true;
    public static boolean debugLogging = false;
    public static boolean forceEnableConflictingMods = false;

    // Module switches read by the mixin plugin at launch. Changing them requires a game restart.
    public static boolean optimizeBlockCollisions = true;
    public static boolean optimizeEntityLookup = true;
    public static boolean optimizePathfinding = true;
    public static boolean optimizeAiTasks = true;
    public static boolean optimizePlayerLookup = true;
    public static boolean optimizeWorldTicks = true;
    public static boolean optimizeChunkBlockAccess = true;
    public static boolean optimizeHoppers = true;
    public static boolean optimizeMath = true;
    public static boolean optimizeRedstone = true;
    public static boolean optimizeMobSpawning = true;
    public static int mobSpawnIntervalTicks = 1;

    // Experimental throttle patches. Disabled by default because they change vanilla scheduling.
    public static boolean optimizeAi = false;
    public static int aiThrottleDistance = 40;
    public static int aiThrottleInterval = 4;
    public static boolean optimizeEntityCollisions = false;
    public static boolean optimizeItemMerge = false;
    public static int itemMergeInterval = 20;
    public static boolean optimizeClientChunkTick = false;
    public static int clientChunkTickInterval = 2;

    private static Configuration configuration;

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);
        loadFromConfig();
        if (configuration.hasChanged()) {
            configuration.save();
        }
        writeEarlyConfig();
    }

    private static void loadFromConfig() {
        enabled = configuration
            .getBoolean("enabled", Configuration.CATEGORY_GENERAL, true, "Master switch for all optimizations.");
        debugLogging = configuration.getBoolean(
            "debugLogging",
            Configuration.CATEGORY_GENERAL,
            false,
            "Write diagnostic messages to the log (off by default).");
        forceEnableConflictingMods = configuration.getBoolean(
            "forceEnableConflictingMods",
            Configuration.CATEGORY_GENERAL,
            false,
            "Apply Hydrogenium mixins even when Hodgepodge, Angelica, ArchaicFix, CustomMobSpawner or a redstone mod is installed. Requires restart.");

        optimizeBlockCollisions = module(
            "optimizeBlockCollisions",
            "collisions",
            true,
            "Cache chunks and empty block sections while collecting block collision boxes. Requires restart.");
        optimizeEntityLookup = module(
            "optimizeEntityLookup",
            "entities",
            true,
            "Use index loops for chunk entity lookup and skip full-stack item merge searches. Requires restart.");
        optimizePathfinding = module(
            "optimizePathfinding",
            "ai",
            true,
            "Optimize block passability checks and path heap sorting. Requires restart.");
        optimizeAiTasks = module(
            "optimizeAiTasks",
            "ai",
            true,
            "Remove iterators from entity AI task scheduling and cache active mutex masks. Requires restart.");
        optimizePlayerLookup = module(
            "optimizePlayerLookup",
            "entities",
            true,
            "Use coordinate prechecks in nearest-player searches. Requires restart.");
        optimizeWorldTicks = module(
            "optimizeWorldTicks",
            "world",
            true,
            "Index scheduled block ticks by chunk for fast chunk saves and unloads. Requires restart.");
        optimizeChunkBlockAccess = module(
            "optimizeChunkBlockAccess",
            "world",
            true,
            "Simplify chunk block and metadata lookups. Requires restart.");
        optimizeHoppers = module(
            "optimizeHoppers",
            "entities",
            true,
            "Skip unnecessary hopper inventory and item searches without changing transfer cooldowns. Requires restart.");
        optimizeMath = module(
            "optimizeMath",
            "math",
            true,
            "Use a compact sine table for MathHelper sine and cosine. Requires restart.");
        optimizeRedstone = module(
            "optimizeRedstone",
            "redstone",
            true,
            "Batch redstone wire neighbor updates in a deduplicated primitive buffer. Requires restart.");
        optimizeMobSpawning = module(
            "optimizeMobSpawning",
            "spawning",
            true,
            "Replace the vanilla mob spawn pass with a cached allocation-free implementation. Requires restart.");
        mobSpawnIntervalTicks = configuration.getInt(
            "mobSpawnIntervalTicks",
            "spawning",
            1,
            1,
            20,
            "Run the mob spawn pass every N ticks. Ticks where animals should spawn are never skipped.");

        optimizeAi = configuration.getBoolean(
            "optimizeAi",
            "experimental",
            false,
            "Experimental: skip AI updates for idle mobs far from players. Changes vanilla spawning and despawn timing.");
        aiThrottleDistance = configuration.getInt(
            "aiThrottleDistance",
            "experimental",
            40,
            16,
            128,
            "Experimental: distance in blocks beyond which idle mobs skip AI updates.");
        aiThrottleInterval = configuration
            .getInt("aiThrottleInterval", "experimental", 4, 1, 20, "Experimental: tick interval for distant mob AI.");

        optimizeEntityCollisions = configuration.getBoolean(
            "optimizeEntityCollisions",
            "experimental",
            false,
            "Experimental: skip mob-to-mob cramming collision checks every second tick. Changes vanilla pushing.");
        optimizeItemMerge = configuration.getBoolean(
            "optimizeItemMerge",
            "experimental",
            false,
            "Experimental: skip nearby dropped-item merge scans on most ticks. Delays vanilla merging.");
        itemMergeInterval = configuration.getInt(
            "itemMergeInterval",
            "experimental",
            20,
            2,
            100,
            "Experimental: ticks between nearby item merge scans for settled items.");
        optimizeClientChunkTick = configuration.getBoolean(
            "optimizeClientChunkTick",
            "experimental",
            false,
            "Experimental: skip WorldClient chunk ticking on some ticks. Slows client chunk updates.");
        clientChunkTickInterval = configuration.getInt(
            "clientChunkTickInterval",
            "experimental",
            2,
            1,
            10,
            "Experimental: run WorldClient chunk ticking every N client ticks.");
    }

    private static boolean module(String name, String category, boolean defaultValue, String comment) {
        return configuration.getBoolean(name, category, defaultValue, comment);
    }

    public static void save() {
        if (configuration == null) return;
        configuration.get(Configuration.CATEGORY_GENERAL, "enabled", true)
            .set(enabled);
        configuration.get(Configuration.CATEGORY_GENERAL, "debugLogging", false)
            .set(debugLogging);
        configuration.get(Configuration.CATEGORY_GENERAL, "forceEnableConflictingMods", false)
            .set(forceEnableConflictingMods);

        configuration.get("collisions", "optimizeBlockCollisions", true)
            .set(optimizeBlockCollisions);
        configuration.get("entities", "optimizeEntityLookup", true)
            .set(optimizeEntityLookup);
        configuration.get("ai", "optimizePathfinding", true)
            .set(optimizePathfinding);
        configuration.get("ai", "optimizeAiTasks", true)
            .set(optimizeAiTasks);
        configuration.get("entities", "optimizePlayerLookup", true)
            .set(optimizePlayerLookup);
        configuration.get("world", "optimizeWorldTicks", true)
            .set(optimizeWorldTicks);
        configuration.get("world", "optimizeChunkBlockAccess", true)
            .set(optimizeChunkBlockAccess);
        configuration.get("entities", "optimizeHoppers", true)
            .set(optimizeHoppers);
        configuration.get("math", "optimizeMath", true)
            .set(optimizeMath);
        configuration.get("redstone", "optimizeRedstone", true)
            .set(optimizeRedstone);
        configuration.get("spawning", "optimizeMobSpawning", true)
            .set(optimizeMobSpawning);
        configuration.get("spawning", "mobSpawnIntervalTicks", 1)
            .set(mobSpawnIntervalTicks);

        configuration.get("experimental", "optimizeAi", false)
            .set(optimizeAi);
        configuration.get("experimental", "aiThrottleDistance", 40)
            .set(aiThrottleDistance);
        configuration.get("experimental", "aiThrottleInterval", 4)
            .set(aiThrottleInterval);
        configuration.get("experimental", "optimizeEntityCollisions", false)
            .set(optimizeEntityCollisions);
        configuration.get("experimental", "optimizeItemMerge", false)
            .set(optimizeItemMerge);
        configuration.get("experimental", "itemMergeInterval", 20)
            .set(itemMergeInterval);
        configuration.get("experimental", "optimizeClientChunkTick", false)
            .set(optimizeClientChunkTick);
        configuration.get("experimental", "clientChunkTickInterval", 2)
            .set(clientChunkTickInterval);

        configuration.save();
        writeEarlyConfig();
        Hydrogenium.debug("Configuration saved.");
    }

    private static void writeEarlyConfig() {
        Map<String, Boolean> values = new HashMap<String, Boolean>();
        values.put(EarlyConfig.ENABLED, Boolean.valueOf(enabled));
        values.put(EarlyConfig.DEBUG_LOGGING, Boolean.valueOf(debugLogging));
        values.put(EarlyConfig.FORCE_ENABLE_CONFLICTING_MODS, Boolean.valueOf(forceEnableConflictingMods));
        values.put(EarlyConfig.OPTIMIZE_AI, Boolean.valueOf(optimizeAi));
        values.put(EarlyConfig.OPTIMIZE_ENTITY_COLLISIONS, Boolean.valueOf(optimizeEntityCollisions));
        values.put(EarlyConfig.OPTIMIZE_ITEM_MERGE, Boolean.valueOf(optimizeItemMerge));
        values.put(EarlyConfig.OPTIMIZE_CLIENT_CHUNK_TICK, Boolean.valueOf(optimizeClientChunkTick));
        values.put(EarlyConfig.OPTIMIZE_MOB_SPAWNING, Boolean.valueOf(optimizeMobSpawning));
        values.put(EarlyConfig.OPTIMIZE_BLOCK_COLLISIONS, Boolean.valueOf(optimizeBlockCollisions));
        values.put(EarlyConfig.OPTIMIZE_ENTITY_LOOKUP, Boolean.valueOf(optimizeEntityLookup));
        values.put(EarlyConfig.OPTIMIZE_PATHFINDING, Boolean.valueOf(optimizePathfinding));
        values.put(EarlyConfig.OPTIMIZE_AI_TASKS, Boolean.valueOf(optimizeAiTasks));
        values.put(EarlyConfig.OPTIMIZE_PLAYER_LOOKUP, Boolean.valueOf(optimizePlayerLookup));
        values.put(EarlyConfig.OPTIMIZE_WORLD_TICKS, Boolean.valueOf(optimizeWorldTicks));
        values.put(EarlyConfig.OPTIMIZE_CHUNK_BLOCK_ACCESS, Boolean.valueOf(optimizeChunkBlockAccess));
        values.put(EarlyConfig.OPTIMIZE_HOPPERS, Boolean.valueOf(optimizeHoppers));
        values.put(EarlyConfig.OPTIMIZE_MATH, Boolean.valueOf(optimizeMath));
        values.put(EarlyConfig.OPTIMIZE_REDSTONE, Boolean.valueOf(optimizeRedstone));
        EarlyConfig.save(values);
    }
}
