package com.seuclient.module;

public class ComboModule extends HudModule {
    private final CombatTracker tracker;
    private final Setting timeout = add(Setting.number("Timeout (s)", 3, 1, 10, 0.5));

    public ComboModule(CombatTracker tracker) {
        super("Combo", 4, 36);
        this.tracker = tracker;
    }

    @Override
    protected String buildText() {
        tracker.comboTimeout = (long) (timeout.get() * 1000);
        return "Combo: " + tracker.getCombo();
    }
}
