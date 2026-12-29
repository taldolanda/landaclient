package com.seuclient.module;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected final Minecraft mc = Minecraft.getMinecraft();
    public final String name;
    public final List<Setting> settings = new ArrayList<Setting>();
    private boolean enabled;

    protected Module(String name, boolean enabledByDefault) {
        this.name = name;
        this.enabled = enabledByDefault;
    }

    protected Setting add(Setting setting) {
        settings.add(setting);
        return setting;
    }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    /** Usado pelo config: muda o estado sem disparar efeitos. */
    public void restoreEnabled(boolean value) { enabled = value; }

    protected void onEnable() {}
    protected void onDisable() {}
}
