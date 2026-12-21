package com.marrybye.hydrogenium.client;

import net.minecraft.client.gui.GuiScreen;

import com.marrybye.hydrogenium.Hydrogenium;
import com.marrybye.mbui.client.MbConfigScreen;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class HydrogeniumConfigScreen extends MbConfigScreen {

    public HydrogeniumConfigScreen(GuiScreen parent) {
        super(parent, Hydrogenium.MODID);
    }
}
