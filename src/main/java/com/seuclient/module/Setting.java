package com.seuclient.module;

/** Opcao de um modulo. Booleanos usam 0/1 para simplificar a GUI e o config. */
public class Setting {
    public final String name;
    public final double min, max, step;
    public final boolean bool;
    private double value;

    private Setting(String name, double value, double min, double max, double step, boolean bool) {
        this.name = name;
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
        this.bool = bool;
    }

    public static Setting toggle(String name, boolean value) {
        return new Setting(name, value ? 1 : 0, 0, 1, 1, true);
    }

    public static Setting number(String name, double value, double min, double max, double step) {
        return new Setting(name, value, min, max, step, false);
    }

    public double get() { return value; }
    public int asInt() { return (int) Math.round(value); }
    public boolean isOn() { return value >= 0.5; }

    public void set(double v) {
        double snapped = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, snapped));
    }
}
