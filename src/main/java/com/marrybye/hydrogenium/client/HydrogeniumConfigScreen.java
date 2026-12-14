package com.marrybye.hydrogenium.client;

import net.minecraft.client.gui.GuiScreen;

import com.marrybye.configui.client.GuiConfigScreen;
import com.marrybye.hydrogenium.Hydrogenium;

public class HydrogeniumConfigScreen extends GuiConfigScreen {

    public HydrogeniumConfigScreen(GuiScreen parent) {
        super(parent, Hydrogenium.MODID);
    }
}
