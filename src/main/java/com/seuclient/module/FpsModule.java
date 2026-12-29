package com.seuclient.module;

import net.minecraft.client.Minecraft;

public class FpsModule extends HudModule {
    public FpsModule() { super("FPS", 4, 20); }

    @Override
    protected String buildText() {
        return Minecraft.getDebugFPS() + " FPS";
    }
}
