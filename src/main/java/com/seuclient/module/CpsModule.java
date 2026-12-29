package com.seuclient.module;

import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CpsModule extends HudModule {
    // Buffers circulares: nenhum objeto e criado por clique
    private final long[] left = new long[64];
    private final long[] right = new long[64];
    private int leftIndex, rightIndex;

    public CpsModule() { super("CPS", 4, 4); }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        if (event.button == 0) left[leftIndex++ & 63] = System.currentTimeMillis();
        else if (event.button == 1) right[rightIndex++ & 63] = System.currentTimeMillis();
    }

    private static int count(long[] clicks, long now) {
        int total = 0;
        for (long time : clicks) if (now - time < 1000) total++;
        return total;
    }

    @Override
    protected String buildText() {
        long now = System.currentTimeMillis();
        return "LMB: " + count(left, now) + " | RMB: " + count(right, now);
    }
}
