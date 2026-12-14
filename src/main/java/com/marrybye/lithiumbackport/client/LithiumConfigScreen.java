package com.marrybye.lithiumbackport.client;

import net.minecraft.client.gui.GuiScreen;

import com.marrybye.configui.client.GuiConfigScreen;
import com.marrybye.lithiumbackport.LithiumBackport;

public class LithiumConfigScreen extends GuiConfigScreen {

    public LithiumConfigScreen(GuiScreen parent) {
        super(parent, LithiumBackport.MODID);
    }
}
