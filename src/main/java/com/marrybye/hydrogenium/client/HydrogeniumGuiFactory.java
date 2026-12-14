package com.marrybye.hydrogenium.client;

import com.marrybye.configui.client.ConfigUiFactory;
import com.marrybye.hydrogenium.Hydrogenium;

public class HydrogeniumGuiFactory extends ConfigUiFactory {

    public HydrogeniumGuiFactory() {
        super(Hydrogenium.MODID, HydrogeniumConfigScreen.class);
    }
}
