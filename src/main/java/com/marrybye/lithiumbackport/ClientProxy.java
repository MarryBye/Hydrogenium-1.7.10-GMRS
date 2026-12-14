package com.marrybye.lithiumbackport;

import com.marrybye.configui.api.ConfigUiRegistry;
import com.marrybye.lithiumbackport.client.LithiumConfigProvider;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ConfigUiRegistry.register(new LithiumConfigProvider());
    }
}
