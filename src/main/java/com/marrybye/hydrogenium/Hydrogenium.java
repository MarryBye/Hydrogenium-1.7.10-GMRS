package com.marrybye.hydrogenium;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = Hydrogenium.MODID,
    version = Tags.VERSION,
    name = "Hydrogenium",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:mbui@[2.1.0,);required-after:unimixins",
    guiFactory = "com.marrybye.hydrogenium.client.HydrogeniumGuiFactory")
public class Hydrogenium {

    public static final String MODID = "hydrogenium";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @SidedProxy(
        clientSide = "com.marrybye.hydrogenium.ClientProxy",
        serverSide = "com.marrybye.hydrogenium.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        debug(
            "Configuration loaded: enabled=" + Config.enabled
                + ", debugLogging="
                + Config.debugLogging
                + ", optimizeBlockCollisions="
                + Config.optimizeBlockCollisions
                + ", optimizeEntityLookup="
                + Config.optimizeEntityLookup
                + ", optimizePathfinding="
                + Config.optimizePathfinding
                + ", optimizeAiTasks="
                + Config.optimizeAiTasks
                + ", optimizePlayerLookup="
                + Config.optimizePlayerLookup
                + ", optimizeWorldTicks="
                + Config.optimizeWorldTicks
                + ", optimizeChunkBlockAccess="
                + Config.optimizeChunkBlockAccess
                + ", optimizeHoppers="
                + Config.optimizeHoppers
                + ", optimizeMath="
                + Config.optimizeMath
                + ", optimizeRedstone="
                + Config.optimizeRedstone
                + ", optimizeMobSpawning="
                + Config.optimizeMobSpawning
                + ", optimizeAi="
                + Config.optimizeAi
                + ", optimizeEntityCollisions="
                + Config.optimizeEntityCollisions
                + ", optimizeItemMerge="
                + Config.optimizeItemMerge
                + ", optimizeClientChunkTick="
                + Config.optimizeClientChunkTick);
        proxy.preInit(event);
    }

    public static void debug(String message) {
        if (Config.debugLogging) {
            LOG.info("[debug] " + message);
        }
    }
}
