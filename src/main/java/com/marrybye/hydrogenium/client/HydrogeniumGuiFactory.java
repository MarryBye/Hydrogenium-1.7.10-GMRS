package com.marrybye.hydrogenium.client;

import com.marrybye.hydrogenium.Hydrogenium;
import com.marrybye.mbui.client.MbUiFactory;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class HydrogeniumGuiFactory extends MbUiFactory {

    public HydrogeniumGuiFactory() {
        super(Hydrogenium.MODID, HydrogeniumConfigScreen.class);
    }
}
