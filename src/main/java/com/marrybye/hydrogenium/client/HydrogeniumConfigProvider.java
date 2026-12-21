package com.marrybye.hydrogenium.client;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.Hydrogenium;
import com.marrybye.mbui.api.MbConfigCategory;
import com.marrybye.mbui.api.MbConfigScreenBuilder;
import com.marrybye.mbui.api.MbConfigScreenProvider;
import com.marrybye.mbui.ui.UiIcons;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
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
        builder.bool(
            general,
            "config.hydrogenium.forceEnableConflictingMods",
            "config.hydrogenium.forceEnableConflictingMods.tooltip",
            () -> Config.forceEnableConflictingMods,
            value -> Config.forceEnableConflictingMods = value,
            false);

        MbConfigCategory collisions = builder
            .category("collisions", "config.hydrogenium.category.collisions", UiIcons.PLACE);
        builder.bool(
            collisions,
            "config.hydrogenium.optimizeBlockCollisions",
            "config.hydrogenium.optimizeBlockCollisions.tooltip",
            () -> Config.optimizeBlockCollisions,
            value -> Config.optimizeBlockCollisions = value,
            true);

        MbConfigCategory entities = builder
            .category("entities", "config.hydrogenium.category.entities", UiIcons.FEATHER);
        builder.bool(
            entities,
            "config.hydrogenium.optimizeEntityLookup",
            "config.hydrogenium.optimizeEntityLookup.tooltip",
            () -> Config.optimizeEntityLookup,
            value -> Config.optimizeEntityLookup = value,
            true);
        builder.bool(
            entities,
            "config.hydrogenium.optimizePlayerLookup",
            "config.hydrogenium.optimizePlayerLookup.tooltip",
            () -> Config.optimizePlayerLookup,
            value -> Config.optimizePlayerLookup = value,
            true);
        builder.bool(
            entities,
            "config.hydrogenium.optimizeHoppers",
            "config.hydrogenium.optimizeHoppers.tooltip",
            () -> Config.optimizeHoppers,
            value -> Config.optimizeHoppers = value,
            true);

        MbConfigCategory ai = builder.category("ai", "config.hydrogenium.category.ai", UiIcons.COMPASS);
        builder.bool(
            ai,
            "config.hydrogenium.optimizePathfinding",
            "config.hydrogenium.optimizePathfinding.tooltip",
            () -> Config.optimizePathfinding,
            value -> Config.optimizePathfinding = value,
            true);
        builder.bool(
            ai,
            "config.hydrogenium.optimizeAiTasks",
            "config.hydrogenium.optimizeAiTasks.tooltip",
            () -> Config.optimizeAiTasks,
            value -> Config.optimizeAiTasks = value,
            true);

        MbConfigCategory world = builder.category("world", "config.hydrogenium.category.world", UiIcons.TERRAIN);
        builder.bool(
            world,
            "config.hydrogenium.optimizeWorldTicks",
            "config.hydrogenium.optimizeWorldTicks.tooltip",
            () -> Config.optimizeWorldTicks,
            value -> Config.optimizeWorldTicks = value,
            true);
        builder.bool(
            world,
            "config.hydrogenium.optimizeChunkBlockAccess",
            "config.hydrogenium.optimizeChunkBlockAccess.tooltip",
            () -> Config.optimizeChunkBlockAccess,
            value -> Config.optimizeChunkBlockAccess = value,
            true);

        MbConfigCategory math = builder.category("math", "config.hydrogenium.category.math", UiIcons.CHECK);
        builder.bool(
            math,
            "config.hydrogenium.optimizeMath",
            "config.hydrogenium.optimizeMath.tooltip",
            () -> Config.optimizeMath,
            value -> Config.optimizeMath = value,
            true);

        MbConfigCategory redstone = builder
            .category("redstone", "config.hydrogenium.category.redstone", UiIcons.REDSTONE_TORCH);
        builder.bool(
            redstone,
            "config.hydrogenium.optimizeRedstone",
            "config.hydrogenium.optimizeRedstone.tooltip",
            () -> Config.optimizeRedstone,
            value -> Config.optimizeRedstone = value,
            true);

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
            1,
            1,
            20);

        MbConfigCategory experimental = builder
            .category("experimental", "config.hydrogenium.category.experimental", UiIcons.WARNING);
        builder.bool(
            experimental,
            "config.hydrogenium.optimizeAi",
            "config.hydrogenium.optimizeAi.tooltip",
            () -> Config.optimizeAi,
            value -> Config.optimizeAi = value,
            false);
        builder.integer(
            experimental,
            "config.hydrogenium.aiThrottleDistance",
            "config.hydrogenium.aiThrottleDistance.tooltip",
            () -> Config.aiThrottleDistance,
            value -> Config.aiThrottleDistance = value,
            40,
            16,
            128);
        builder.integer(
            experimental,
            "config.hydrogenium.aiThrottleInterval",
            "config.hydrogenium.aiThrottleInterval.tooltip",
            () -> Config.aiThrottleInterval,
            value -> Config.aiThrottleInterval = value,
            4,
            1,
            20);
        builder.bool(
            experimental,
            "config.hydrogenium.optimizeEntityCollisions",
            "config.hydrogenium.optimizeEntityCollisions.tooltip",
            () -> Config.optimizeEntityCollisions,
            value -> Config.optimizeEntityCollisions = value,
            false);
        builder.bool(
            experimental,
            "config.hydrogenium.optimizeItemMerge",
            "config.hydrogenium.optimizeItemMerge.tooltip",
            () -> Config.optimizeItemMerge,
            value -> Config.optimizeItemMerge = value,
            false);
        builder.integer(
            experimental,
            "config.hydrogenium.itemMergeInterval",
            "config.hydrogenium.itemMergeInterval.tooltip",
            () -> Config.itemMergeInterval,
            value -> Config.itemMergeInterval = value,
            20,
            2,
            100);
        builder.bool(
            experimental,
            "config.hydrogenium.optimizeClientChunkTick",
            "config.hydrogenium.optimizeClientChunkTick.tooltip",
            () -> Config.optimizeClientChunkTick,
            value -> Config.optimizeClientChunkTick = value,
            false);
        builder.integer(
            experimental,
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
