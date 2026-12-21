package com.marrybye.hydrogenium;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.hydrogenium.common.WorldEventHandler;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new WorldEventHandler());
    }
}
