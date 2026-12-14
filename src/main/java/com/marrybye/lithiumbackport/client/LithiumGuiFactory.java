package com.marrybye.lithiumbackport.client;

import com.marrybye.configui.client.ConfigUiFactory;
import com.marrybye.lithiumbackport.LithiumBackport;

public class LithiumGuiFactory extends ConfigUiFactory {

    public LithiumGuiFactory() {
        super(LithiumBackport.MODID, LithiumConfigScreen.class);
    }
}
