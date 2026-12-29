package com.seuclient.module;

public class HurtCamModule extends Module {
    private static HurtCamModule instance;
    private final Setting intensity = add(Setting.number("Intensidade", 0.3, 0, 1, 0.05));

    public HurtCamModule() {
        super("Hurt Cam", true);
        instance = this;
    }

    /** Chamado pelo mixin: 14 graus e o balanco vanilla. */
    public static float scale(float vanilla) {
        if (instance == null || !instance.isEnabled()) return vanilla;
        return vanilla * (float) instance.intensity.get();
    }
}
