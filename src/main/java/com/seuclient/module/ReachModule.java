package com.seuclient.module;

import java.util.Locale;

public class ReachModule extends HudModule {
    private final CombatTracker tracker;

    public ReachModule(CombatTracker tracker) {
        super("Reach", 4, 52);
        this.tracker = tracker;
    }

    @Override
    protected String buildText() {
        double reach = tracker.getReach();
        return reach == 0 ? "-- blocks" : String.format(Locale.US, "%.2f blocks", reach);
    }
}
