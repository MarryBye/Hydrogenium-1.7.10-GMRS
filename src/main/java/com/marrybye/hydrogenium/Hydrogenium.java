package com.marrybye.hydrogenium;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = Hydrogenium.MODID,
    version = Tags.VERSION,
    name = "Hydrogenium",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib@[0.12.17,);required-after:unimixins;required-after:configui@[1.3.0,)",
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
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}
