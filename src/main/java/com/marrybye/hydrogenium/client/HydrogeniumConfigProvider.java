package com.marrybye.hydrogenium.client;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.Hydrogenium;
import com.marrybye.mbui.api.MbConfigCategory;
import com.marrybye.mbui.api.MbConfigScreenBuilder;
import com.marrybye.mbui.api.MbConfigScreenProvider;
import com.marrybye.mbui.ui.UiIcons;

public class HydrogeniumConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModId() {
        return Hydrogenium.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.hydrogenium.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder
            .category("general", "config.hydrogenium.category.general", UiIcons.REDSTONE_TORCH);
        builder.bool(
            general,
            "config.hydrogenium.enabled",
            "config.hydrogenium.enabled.tooltip",
            () -> Config.enabled,
            value -> Config.enabled = value,
            true);
        builder.bool(
            general,
            "config.hydrogenium.debugLogging",
            "config.hydrogenium.debugLogging.tooltip",
            () -> Config.debugLogging,
            value -> Config.debugLogging = value,
            false);

        MbConfigCategory ai = builder.category("ai", "config.hydrogenium.category.ai", UiIcons.COMPASS);
        builder.bool(
            ai,
            "config.hydrogenium.optimizeAi",
            "config.hydrogenium.optimizeAi.tooltip",
            () -> Config.optimizeAi,
            value -> Config.optimizeAi = value,
            true);
        builder.integer(
            ai,
            "config.hydrogenium.aiThrottleDistance",
            "config.hydrogenium.aiThrottleDistance.tooltip",
            () -> Config.aiThrottleDistance,
            value -> Config.aiThrottleDistance = value,
            40,
            16,
            128);
        builder.integer(
            ai,
            "config.hydrogenium.aiThrottleInterval",
            "config.hydrogenium.aiThrottleInterval.tooltip",
            () -> Config.aiThrottleInterval,
            value -> Config.aiThrottleInterval = value,
            4,
            1,
            20);

        MbConfigCategory entities = builder
            .category("entities", "config.hydrogenium.category.entities", UiIcons.FEATHER);
        builder.bool(
            entities,
            "config.hydrogenium.optimizeEntityCollisions",
            "config.hydrogenium.optimizeEntityCollisions.tooltip",
            () -> Config.optimizeEntityCollisions,
            value -> Config.optimizeEntityCollisions = value,
            true);
        builder.bool(
            entities,
            "config.hydrogenium.optimizeItemMerge",
            "config.hydrogenium.optimizeItemMerge.tooltip",
            () -> Config.optimizeItemMerge,
            value -> Config.optimizeItemMerge = value,
            true);
        builder.integer(
            entities,
            "config.hydrogenium.itemMergeInterval",
            "config.hydrogenium.itemMergeInterval.tooltip",
            () -> Config.itemMergeInterval,
            value -> Config.itemMergeInterval = value,
            20,
            2,
            100);
        builder.bool(
            entities,
            "config.hydrogenium.optimizeHoppers",
            "config.hydrogenium.optimizeHoppers.tooltip",
            () -> Config.optimizeHoppers,
            value -> Config.optimizeHoppers = value,
            true);
        builder.integer(
            entities,
            "config.hydrogenium.hopperIdleCooldown",
            "config.hydrogenium.hopperIdleCooldown.tooltip",
            () -> Config.hopperIdleCooldown,
            value -> Config.hopperIdleCooldown = value,
            4,
            0,
            20);

        MbConfigCategory spawning = builder
            .category("spawning", "config.hydrogenium.category.spawning", UiIcons.HOPPER);
        builder.bool(
            spawning,
            "config.hydrogenium.optimizeMobSpawning",
            "config.hydrogenium.optimizeMobSpawning.tooltip",
            () -> Config.optimizeMobSpawning,
            value -> Config.optimizeMobSpawning = value,
            true);
        builder.integer(
            spawning,
            "config.hydrogenium.mobSpawnIntervalTicks",
            "config.hydrogenium.mobSpawnIntervalTicks.tooltip",
            () -> Config.mobSpawnIntervalTicks,
            value -> Config.mobSpawnIntervalTicks = value,
            4,
            1,
            20);

        MbConfigCategory client = builder.category("client", "config.hydrogenium.category.client", UiIcons.MAP);
        builder.bool(
            client,
            "config.hydrogenium.optimizeClientChunkTick",
            "config.hydrogenium.optimizeClientChunkTick.tooltip",
            () -> Config.optimizeClientChunkTick,
            value -> Config.optimizeClientChunkTick = value,
            true);
        builder.integer(
            client,
            "config.hydrogenium.clientChunkTickInterval",
            "config.hydrogenium.clientChunkTickInterval.tooltip",
            () -> Config.clientChunkTickInterval,
            value -> Config.clientChunkTickInterval = value,
            2,
            1,
            10);

        builder.onSave(Config::save);
    }
}
