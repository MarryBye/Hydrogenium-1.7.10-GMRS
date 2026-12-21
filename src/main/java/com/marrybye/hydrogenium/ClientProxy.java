package com.marrybye.hydrogenium;

import com.marrybye.hydrogenium.client.HydrogeniumConfigProvider;
import com.marrybye.mbui.api.MbUiRegistry;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new HydrogeniumConfigProvider());
    }
}
