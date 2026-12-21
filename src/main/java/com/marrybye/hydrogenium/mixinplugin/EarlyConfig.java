package com.marrybye.hydrogenium.mixinplugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Reads the module switches before any mod class is loaded. The mixin plugin runs during class transformation, long
 * before Forge pre-initialization, so module flags live in a small properties file next to the Forge config. The Forge
 * config facade writes this file on startup and whenever the MBUI screen applies changes.
 */
public final class EarlyConfig {

    public static final String FILE_NAME = "hydrogenium-mixins.properties";

    public static final String ENABLED = "enabled";
    public static final String DEBUG_LOGGING = "debugLogging";

    public static final String OPTIMIZE_AI = "optimizeAi";
    public static final String OPTIMIZE_ENTITY_COLLISIONS = "optimizeEntityCollisions";
    public static final String OPTIMIZE_ITEM_MERGE = "optimizeItemMerge";
    public static final String OPTIMIZE_CLIENT_CHUNK_TICK = "optimizeClientChunkTick";
    public static final String OPTIMIZE_MOB_SPAWNING = "optimizeMobSpawning";
    public static final String OPTIMIZE_BLOCK_COLLISIONS = "optimizeBlockCollisions";
    public static final String OPTIMIZE_ENTITY_LOOKUP = "optimizeEntityLookup";
    public static final String OPTIMIZE_PATHFINDING = "optimizePathfinding";
    public static final String OPTIMIZE_AI_TASKS = "optimizeAiTasks";
    public static final String OPTIMIZE_PLAYER_LOOKUP = "optimizePlayerLookup";
    public static final String OPTIMIZE_WORLD_TICKS = "optimizeWorldTicks";
    public static final String OPTIMIZE_CHUNK_BLOCK_ACCESS = "optimizeChunkBlockAccess";
    public static final String OPTIMIZE_HOPPERS = "optimizeHoppers";
    public static final String OPTIMIZE_MATH = "optimizeMath";
    public static final String OPTIMIZE_REDSTONE = "optimizeRedstone";
    public static final String FORCE_ENABLE_CONFLICTING_MODS = "forceEnableConflictingMods";

    private static final Map<String, Boolean> DEFAULTS = new LinkedHashMap<String, Boolean>();
    private static final Properties PROPERTIES = new Properties();
    private static File file;
    private static boolean loaded;

    static {
        DEFAULTS.put(ENABLED, Boolean.TRUE);
        DEFAULTS.put(DEBUG_LOGGING, Boolean.FALSE);
        DEFAULTS.put(OPTIMIZE_AI, Boolean.FALSE);
        DEFAULTS.put(OPTIMIZE_ENTITY_COLLISIONS, Boolean.FALSE);
        DEFAULTS.put(OPTIMIZE_ITEM_MERGE, Boolean.FALSE);
        DEFAULTS.put(OPTIMIZE_CLIENT_CHUNK_TICK, Boolean.FALSE);
        DEFAULTS.put(OPTIMIZE_MOB_SPAWNING, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_BLOCK_COLLISIONS, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_ENTITY_LOOKUP, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_PATHFINDING, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_AI_TASKS, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_PLAYER_LOOKUP, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_WORLD_TICKS, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_CHUNK_BLOCK_ACCESS, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_HOPPERS, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_MATH, Boolean.TRUE);
        DEFAULTS.put(OPTIMIZE_REDSTONE, Boolean.TRUE);
        DEFAULTS.put(FORCE_ENABLE_CONFLICTING_MODS, Boolean.FALSE);
    }

    private EarlyConfig() {}

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        file = new File(new File("config"), FILE_NAME);
        if (file.isFile()) {
            InputStream in = null;
            try {
                in = new FileInputStream(file);
                PROPERTIES.load(in);
            } catch (IOException ignored) {
                // Missing or unreadable early config falls back to defaults.
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException ignored) {
                        // Ignore close failures.
                    }
                }
            }
        }
    }

    public static synchronized boolean getBoolean(String key) {
        load();
        String value = PROPERTIES.getProperty(key);
        if (value != null) {
            return Boolean.parseBoolean(value.trim());
        }
        Boolean fallback = DEFAULTS.get(key);
        return fallback != null && fallback.booleanValue();
    }

    public static synchronized void save(Map<String, Boolean> values) {
        load();
        for (Map.Entry<String, Boolean> entry : DEFAULTS.entrySet()) {
            String key = entry.getKey();
            Boolean value = values.get(key);
            PROPERTIES.setProperty(key, String.valueOf(value != null ? value : entry.getValue()));
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory()) {
            parent.mkdirs();
        }
        OutputStream out = null;
        try {
            out = new FileOutputStream(file);
            PROPERTIES.store(out, "Hydrogenium early mixin configuration. Changes require a restart.");
        } catch (IOException ignored) {
            // If the file cannot be written, the defaults remain active next launch.
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                    // Ignore close failures.
                }
            }
        }
    }
}
