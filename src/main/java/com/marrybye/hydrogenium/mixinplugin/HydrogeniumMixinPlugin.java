package com.marrybye.hydrogenium.mixinplugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.launchwrapper.Launch;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies each Hydrogenium optimization module only when its option is enabled and no known conflicting mod already
 * patches the same target classes. Runs before Minecraft classes are loaded, so only early config and
 * {@link Launch#classLoader} resource probes are used here.
 */
public final class HydrogeniumMixinPlugin implements IMixinConfigPlugin {

    private static final Logger LOG = LogManager.getLogger("hydrogenium");

    private static final String HODGEPODGE = "hodgepodge";
    private static final String ANGELICA = "angelica";
    private static final String ARCHAICFIX = "archaicfix";
    private static final String CUSTOMMOBSPAWNER = "custommobspawner";
    private static final String PROJECTRED = "projectred";
    private static final String REDLOGIC = "redlogic";

    private static final Map<String, String[]> CONFLICT_MARKERS = new HashMap<String, String[]>();
    private static final Map<String, String[]> MODULE_CONFLICTS = new HashMap<String, String[]>();
    private static final Map<String, String> MIXIN_MODULES = new HashMap<String, String>();

    static {
        CONFLICT_MARKERS.put(HODGEPODGE, new String[] { "com/mitchej123/hodgepodge/Hodgepodge.class" });
        CONFLICT_MARKERS.put(
            ANGELICA,
            new String[] { "com/gtnewhorizons/angelica/AngelicaMod.class",
                "com/gtnewhorizons/angelica/AngelicaCore.class" });
        CONFLICT_MARKERS.put(ARCHAICFIX, new String[] { "org/embeddedt/archaicfix/ArchaicFix.class" });
        CONFLICT_MARKERS.put(
            CUSTOMMOBSPAWNER,
            new String[] { "drzhark/customspawner/CustomSpawner.class",
                "drzhark/customspawner/CustomMobSpawner.class" });
        CONFLICT_MARKERS.put(
            PROJECTRED,
            new String[] { "mrtjp/projectred/ProjectRed.class", "mrtjp/projectred/integration/ItemPart.class" });
        CONFLICT_MARKERS.put(REDLOGIC, new String[] { "com/lomeli/redlogic/RedLogic.class" });

        MODULE_CONFLICTS.put(EarlyConfig.OPTIMIZE_ENTITY_LOOKUP, new String[] { HODGEPODGE, ANGELICA });
        MODULE_CONFLICTS.put(EarlyConfig.OPTIMIZE_WORLD_TICKS, new String[] { HODGEPODGE, ANGELICA, ARCHAICFIX });
        MODULE_CONFLICTS.put(EarlyConfig.OPTIMIZE_CHUNK_BLOCK_ACCESS, new String[] { HODGEPODGE, ANGELICA });
        MODULE_CONFLICTS.put(EarlyConfig.OPTIMIZE_HOPPERS, new String[] { HODGEPODGE, ANGELICA });
        MODULE_CONFLICTS.put(EarlyConfig.OPTIMIZE_MATH, new String[] { HODGEPODGE, ANGELICA, ARCHAICFIX });
        MODULE_CONFLICTS.put(EarlyConfig.OPTIMIZE_REDSTONE, new String[] { HODGEPODGE, PROJECTRED, REDLOGIC });
        MODULE_CONFLICTS.put(
            EarlyConfig.OPTIMIZE_MOB_SPAWNING,
            new String[] { HODGEPODGE, ANGELICA, ARCHAICFIX, CUSTOMMOBSPAWNER });
        MODULE_CONFLICTS.put(EarlyConfig.OPTIMIZE_BLOCK_COLLISIONS, new String[] { HODGEPODGE, ANGELICA });

        MIXIN_MODULES.put("MixinEntityLiving", EarlyConfig.OPTIMIZE_AI);
        MIXIN_MODULES.put("MixinEntityLivingBase", EarlyConfig.OPTIMIZE_ENTITY_COLLISIONS);
        MIXIN_MODULES.put("MixinEntityItem", EarlyConfig.OPTIMIZE_ITEM_MERGE);
        MIXIN_MODULES.put("MixinWorldClient", EarlyConfig.OPTIMIZE_CLIENT_CHUNK_TICK);
        MIXIN_MODULES.put("MixinWorldCollisions", EarlyConfig.OPTIMIZE_BLOCK_COLLISIONS);
        MIXIN_MODULES.put("MixinChunkEntityLookup", EarlyConfig.OPTIMIZE_ENTITY_LOOKUP);
        MIXIN_MODULES.put("MixinEntityItemStackSearch", EarlyConfig.OPTIMIZE_ENTITY_LOOKUP);
        MIXIN_MODULES.put("MixinPathFinder", EarlyConfig.OPTIMIZE_PATHFINDING);
        MIXIN_MODULES.put("MixinPath", EarlyConfig.OPTIMIZE_PATHFINDING);
        MIXIN_MODULES.put("PathPointAccessor", EarlyConfig.OPTIMIZE_PATHFINDING);
        MIXIN_MODULES.put("MixinEntityAITasks", EarlyConfig.OPTIMIZE_AI_TASKS);
        MIXIN_MODULES.put("MixinWorldPlayerLookup", EarlyConfig.OPTIMIZE_PLAYER_LOOKUP);
        MIXIN_MODULES.put("MixinSpawnerAnimals", EarlyConfig.OPTIMIZE_MOB_SPAWNING);
        MIXIN_MODULES.put("MixinWorldServerTicks", EarlyConfig.OPTIMIZE_WORLD_TICKS);
        MIXIN_MODULES.put("MixinChunkBlockAccess", EarlyConfig.OPTIMIZE_CHUNK_BLOCK_ACCESS);
        MIXIN_MODULES.put("MixinTileEntityHopper", EarlyConfig.OPTIMIZE_HOPPERS);
        MIXIN_MODULES.put("MixinMathHelper", EarlyConfig.OPTIMIZE_MATH);
        MIXIN_MODULES.put("MixinBlockRedstoneWire", EarlyConfig.OPTIMIZE_REDSTONE);
    }

    private final Map<String, Boolean> loggedSkips = new HashMap<String, Boolean>();
    private Set<String> detectedMods;

    @Override
    public void onLoad(String mixinPackage) {
        EarlyConfig.load();
        detectedMods = detectMods();
        if (EarlyConfig.getBoolean(EarlyConfig.DEBUG_LOGGING)) {
            LOG.info("[debug] Mixin plugin detected compatible mods: {}", detectedMods);
            for (Map.Entry<String, String> entry : MIXIN_MODULES.entrySet()) {
                LOG.info(
                    "[debug] Mixin module {}={} for {}",
                    entry.getValue(),
                    EarlyConfig.getBoolean(entry.getValue()),
                    entry.getKey());
            }
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        int dot = mixinClassName.lastIndexOf('.');
        String simpleName = dot >= 0 ? mixinClassName.substring(dot + 1) : mixinClassName;
        String module = MIXIN_MODULES.get(simpleName);
        if (module == null) {
            return true;
        }
        if (!EarlyConfig.getBoolean(EarlyConfig.ENABLED)) {
            logSkip(mixinClassName, "master switch is disabled");
            return false;
        }
        if (!EarlyConfig.getBoolean(module)) {
            logSkip(mixinClassName, "module " + module + " is disabled");
            return false;
        }
        if (!EarlyConfig.getBoolean(EarlyConfig.FORCE_ENABLE_CONFLICTING_MODS)) {
            String conflict = findConflict(module);
            if (conflict != null) {
                logSkip(mixinClassName, "conflict with " + conflict);
                return false;
            }
        }
        return true;
    }

    private void logSkip(String mixinClassName, String reason) {
        if (!EarlyConfig.getBoolean(EarlyConfig.DEBUG_LOGGING)) {
            return;
        }
        if (loggedSkips.put(mixinClassName, Boolean.TRUE) == null) {
            LOG.info("[debug] Skipping mixin {}: {}", mixinClassName, reason);
        }
    }

    private String findConflict(String module) {
        String[] conflicts = MODULE_CONFLICTS.get(module);
        if (conflicts == null || detectedMods == null) {
            return null;
        }
        for (int i = 0; i < conflicts.length; i++) {
            if (detectedMods.contains(conflicts[i])) {
                return conflicts[i];
            }
        }
        return null;
    }

    private static Set<String> detectMods() {
        Set<String> mods = new HashSet<String>();
        try {
            ClassLoader loader = Launch.classLoader;
            if (loader == null) {
                loader = HydrogeniumMixinPlugin.class.getClassLoader();
            }
            for (Map.Entry<String, String[]> entry : CONFLICT_MARKERS.entrySet()) {
                String[] markers = entry.getValue();
                for (int i = 0; i < markers.length; i++) {
                    if (loader.getResource(markers[i]) != null) {
                        mods.add(entry.getKey());
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
            // If launch classloader is unavailable, skip conflict auto-detection and apply enabled modules.
        }
        return mods;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public java.util.List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, org.spongepowered.asm.lib.tree.ClassNode targetClass,
        String targetMethod, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, org.spongepowered.asm.lib.tree.ClassNode targetClass,
        String targetMethod, IMixinInfo mixinInfo) {}
}
