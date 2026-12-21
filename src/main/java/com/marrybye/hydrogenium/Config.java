package com.marrybye.hydrogenium;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    public static boolean enabled = true;
    public static boolean debugLogging = false;

    public static boolean optimizeAi = true;
    public static int aiThrottleDistance = 40;
    public static int aiThrottleInterval = 4;

    public static boolean optimizeEntityCollisions = true;
    public static boolean optimizeItemMerge = true;
    public static int itemMergeInterval = 20;
    public static boolean optimizeHoppers = true;
    public static int hopperIdleCooldown = 4;

    public static boolean optimizeMobSpawning = true;
    public static int mobSpawnIntervalTicks = 4;

    public static boolean optimizeClientChunkTick = true;
    public static int clientChunkTickInterval = 2;

    private static Configuration configuration;

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);
        loadFromConfig();
        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    private static void loadFromConfig() {
        enabled = configuration
            .getBoolean("enabled", Configuration.CATEGORY_GENERAL, true, "Master switch for all optimizations.");
        debugLogging = configuration.getBoolean(
            "debugLogging",
            Configuration.CATEGORY_GENERAL,
            false,
            "Write diagnostic messages to the log (off by default).");

        optimizeAi = configuration.getBoolean(
            "optimizeAi",
            "ai",
            true,
            "Throttle AI updates for idle mobs far from players (Lithium-style).");
        aiThrottleDistance = configuration.getInt(
            "aiThrottleDistance",
            "ai",
            40,
            16,
            128,
            "Distance in blocks beyond which idle mobs run AI less frequently.");
        aiThrottleInterval = configuration
            .getInt("aiThrottleInterval", "ai", 4, 1, 20, "Tick interval for throttled distant mob AI.");

        optimizeEntityCollisions = configuration.getBoolean(
            "optimizeEntityCollisions",
            "entities",
            true,
            "Pace entity-to-entity cramming collision checks for non-player mobs.");
        optimizeItemMerge = configuration.getBoolean(
            "optimizeItemMerge",
            "entities",
            true,
            "Throttle nearby dropped-item merge AABB scans to reduce GC and chunk lookups.");
        itemMergeInterval = configuration.getInt(
            "itemMergeInterval",
            "entities",
            20,
            2,
            100,
            "Tick interval between nearby item merge scans for settled items.");
        optimizeHoppers = configuration.getBoolean(
            "optimizeHoppers",
            "entities",
            true,
            "Pace idle hopper inventory and item-pickup scans (active transfers keep vanilla 8-tick speed).");
        hopperIdleCooldown = configuration.getInt(
            "hopperIdleCooldown",
            "entities",
            4,
            0,
            20,
            "Ticks an idle hopper sleeps before checking for items again.");

        optimizeMobSpawning = configuration.getBoolean(
            "optimizeMobSpawning",
            "spawning",
            true,
            "Pace vanilla SpawnerAnimals chunk-map rebuilds to reduce GC churn while flying.");
        mobSpawnIntervalTicks = configuration.getInt(
            "mobSpawnIntervalTicks",
            "spawning",
            4,
            1,
            20,
            "Run vanilla mob spawning pass every N ticks instead of every tick.");

        optimizeClientChunkTick = configuration.getBoolean(
            "optimizeClientChunkTick",
            "client",
            true,
            "Pace client-side chunk ticking (relight/ambiance) to reduce flight frame spikes.");
        clientChunkTickInterval = configuration.getInt(
            "clientChunkTickInterval",
            "client",
            2,
            1,
            10,
            "Run WorldClient chunk ticking every N client ticks.");
    }

    public static void save() {
        if (configuration == null) return;
        configuration.get(Configuration.CATEGORY_GENERAL, "enabled", true)
            .set(enabled);
        configuration.get(Configuration.CATEGORY_GENERAL, "debugLogging", false)
            .set(debugLogging);

        configuration.get("ai", "optimizeAi", true)
            .set(optimizeAi);
        configuration.get("ai", "aiThrottleDistance", 40)
            .set(aiThrottleDistance);
        configuration.get("ai", "aiThrottleInterval", 4)
            .set(aiThrottleInterval);

        configuration.get("entities", "optimizeEntityCollisions", true)
            .set(optimizeEntityCollisions);
        configuration.get("entities", "optimizeItemMerge", true)
            .set(optimizeItemMerge);
        configuration.get("entities", "itemMergeInterval", 20)
            .set(itemMergeInterval);
        configuration.get("entities", "optimizeHoppers", true)
            .set(optimizeHoppers);
        configuration.get("entities", "hopperIdleCooldown", 4)
            .set(hopperIdleCooldown);

        configuration.get("spawning", "optimizeMobSpawning", true)
            .set(optimizeMobSpawning);
        configuration.get("spawning", "mobSpawnIntervalTicks", 4)
            .set(mobSpawnIntervalTicks);

        configuration.get("client", "optimizeClientChunkTick", true)
            .set(optimizeClientChunkTick);
        configuration.get("client", "clientChunkTickInterval", 2)
            .set(clientChunkTickInterval);

        configuration.save();
        Hydrogenium.debug("Configuration saved.");
    }
}
