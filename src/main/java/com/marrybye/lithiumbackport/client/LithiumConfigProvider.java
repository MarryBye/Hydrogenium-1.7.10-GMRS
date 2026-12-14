package com.marrybye.lithiumbackport.client;

import com.marrybye.configui.api.ConfigCategory;
import com.marrybye.configui.api.ConfigScreenBuilder;
import com.marrybye.configui.api.ConfigScreenProvider;
import com.marrybye.configui.ui.UiIcons;
import com.marrybye.lithiumbackport.Config;
import com.marrybye.lithiumbackport.LithiumBackport;

public class LithiumConfigProvider implements ConfigScreenProvider {

    @Override
    public String getModId() {
        return LithiumBackport.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.lithiumbackport.title";
    }

    @Override
    public void build(ConfigScreenBuilder builder) {
        ConfigCategory general = builder
            .category("general", "config.lithiumbackport.category.general", UiIcons.REDSTONE_TORCH);
        builder.bool(
            general,
            "config.lithiumbackport.enabled",
            "config.lithiumbackport.enabled.tooltip",
            () -> Config.enabled,
            value -> Config.enabled = value,
            true);
        builder.bool(
            general,
            "config.lithiumbackport.debugLogging",
            "config.lithiumbackport.debugLogging.tooltip",
            () -> Config.debugLogging,
            value -> Config.debugLogging = value,
            false);

        ConfigCategory ai = builder.category("ai", "config.lithiumbackport.category.ai", UiIcons.COMPASS);
        builder.bool(
            ai,
            "config.lithiumbackport.optimizeAi",
            "config.lithiumbackport.optimizeAi.tooltip",
            () -> Config.optimizeAi,
            value -> Config.optimizeAi = value,
            true);
        builder.integer(
            ai,
            "config.lithiumbackport.aiThrottleDistance",
            "config.lithiumbackport.aiThrottleDistance.tooltip",
            () -> Config.aiThrottleDistance,
            value -> Config.aiThrottleDistance = value,
            40,
            16,
            128);
        builder.integer(
            ai,
            "config.lithiumbackport.aiThrottleInterval",
            "config.lithiumbackport.aiThrottleInterval.tooltip",
            () -> Config.aiThrottleInterval,
            value -> Config.aiThrottleInterval = value,
            4,
            1,
            20);

        ConfigCategory entities = builder
            .category("entities", "config.lithiumbackport.category.entities", UiIcons.FEATHER);
        builder.bool(
            entities,
            "config.lithiumbackport.optimizeEntityCollisions",
            "config.lithiumbackport.optimizeEntityCollisions.tooltip",
            () -> Config.optimizeEntityCollisions,
            value -> Config.optimizeEntityCollisions = value,
            true);
        builder.bool(
            entities,
            "config.lithiumbackport.optimizeItemMerge",
            "config.lithiumbackport.optimizeItemMerge.tooltip",
            () -> Config.optimizeItemMerge,
            value -> Config.optimizeItemMerge = value,
            true);
        builder.integer(
            entities,
            "config.lithiumbackport.itemMergeInterval",
            "config.lithiumbackport.itemMergeInterval.tooltip",
            () -> Config.itemMergeInterval,
            value -> Config.itemMergeInterval = value,
            20,
            2,
            100);
        builder.bool(
            entities,
            "config.lithiumbackport.optimizeHoppers",
            "config.lithiumbackport.optimizeHoppers.tooltip",
            () -> Config.optimizeHoppers,
            value -> Config.optimizeHoppers = value,
            true);
        builder.integer(
            entities,
            "config.lithiumbackport.hopperIdleCooldown",
            "config.lithiumbackport.hopperIdleCooldown.tooltip",
            () -> Config.hopperIdleCooldown,
            value -> Config.hopperIdleCooldown = value,
            4,
            0,
            20);

        ConfigCategory spawning = builder
            .category("spawning", "config.lithiumbackport.category.spawning", UiIcons.HOPPER);
        builder.bool(
            spawning,
            "config.lithiumbackport.optimizeMobSpawning",
            "config.lithiumbackport.optimizeMobSpawning.tooltip",
            () -> Config.optimizeMobSpawning,
            value -> Config.optimizeMobSpawning = value,
            true);
        builder.integer(
            spawning,
            "config.lithiumbackport.mobSpawnIntervalTicks",
            "config.lithiumbackport.mobSpawnIntervalTicks.tooltip",
            () -> Config.mobSpawnIntervalTicks,
            value -> Config.mobSpawnIntervalTicks = value,
            4,
            1,
            20);

        ConfigCategory client = builder.category("client", "config.lithiumbackport.category.client", UiIcons.MAP);
        builder.bool(
            client,
            "config.lithiumbackport.optimizeClientChunkTick",
            "config.lithiumbackport.optimizeClientChunkTick.tooltip",
            () -> Config.optimizeClientChunkTick,
            value -> Config.optimizeClientChunkTick = value,
            true);
        builder.integer(
            client,
            "config.lithiumbackport.clientChunkTickInterval",
            "config.lithiumbackport.clientChunkTickInterval.tooltip",
            () -> Config.clientChunkTickInterval,
            value -> Config.clientChunkTickInterval = value,
            2,
            1,
            10);

        builder.onSave(Config::save);
    }
}
