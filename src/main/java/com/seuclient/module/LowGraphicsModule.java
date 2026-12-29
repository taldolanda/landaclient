package com.seuclient.module;

/** Aplica opcoes de video leves e devolve as antigas ao desligar. */
public class LowGraphicsModule extends Module {
    // Valores anteriores, salvos no config (nao aparecem na GUI)
    public final Setting oldParticles = Setting.number("oldParticles", 0, 0, 2, 1);
    public final Setting oldClouds = Setting.number("oldClouds", 2, 0, 2, 1);
    public final Setting oldAo = Setting.number("oldAo", 2, 0, 2, 1);
    public final Setting oldFancy = Setting.toggle("oldFancy", true);

    public LowGraphicsModule() { super("Graficos leves", false); }

    @Override
    protected void onEnable() {
        oldParticles.set(mc.gameSettings.particleSetting);
        oldClouds.set(mc.gameSettings.clouds);
        oldAo.set(mc.gameSettings.ambientOcclusion);
        oldFancy.set(mc.gameSettings.fancyGraphics ? 1 : 0);
        apply(2, 0, 0, false);
    }

    @Override
    protected void onDisable() {
        apply(oldParticles.asInt(), oldClouds.asInt(), oldAo.asInt(), oldFancy.isOn());
    }

    private void apply(int particles, int clouds, int ao, boolean fancy) {
        mc.gameSettings.particleSetting = particles;
        mc.gameSettings.clouds = clouds;
        mc.gameSettings.ambientOcclusion = ao;
        mc.gameSettings.fancyGraphics = fancy;
        mc.gameSettings.saveOptions();
        mc.renderGlobal.loadRenderers();
    }
}
