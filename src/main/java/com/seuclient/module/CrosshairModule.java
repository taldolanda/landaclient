package com.seuclient.module;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CrosshairModule extends Module {
    private final Setting size = add(Setting.number("Tamanho", 5, 1, 15, 1));
    private final Setting thickness = add(Setting.number("Espessura", 1, 1, 5, 1));
    private final Setting gap = add(Setting.number("Gap", 2, 0, 10, 1));
    private final Setting red = add(Setting.number("Vermelho", 0, 0, 255, 5));
    private final Setting green = add(Setting.number("Verde", 255, 0, 255, 5));
    private final Setting blue = add(Setting.number("Azul", 0, 0, 255, 5));
    private final Setting outline = add(Setting.toggle("Contorno", true));
    private final Setting dynamic = add(Setting.toggle("Dinamica", false));

    public CrosshairModule() { super("Crosshair", true); }

    @SubscribeEvent
    public void onCrosshair(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS || !isEnabled()) return;
        event.setCanceled(true);

        int cx = event.resolution.getScaledWidth() / 2;
        int cy = event.resolution.getScaledHeight() / 2;
        int s = size.asInt(), t = thickness.asInt(), g = gap.asInt();
        if (dynamic.isOn() && mc.thePlayer != null) {
            if (mc.thePlayer.moveForward != 0 || mc.thePlayer.moveStrafing != 0) g += 2;
            if (mc.thePlayer.isSprinting() || !mc.thePlayer.onGround) g += 2;
        }
        int color = 0xFF000000 | red.asInt() << 16 | green.asInt() << 8 | blue.asInt();
        int left = cx - t / 2, top = cy - t / 2;

        bar(left - g - s, top, left - g, top + t, color);
        bar(left + t + g, top, left + t + g + s, top + t, color);
        bar(left, top - g - s, left + t, top - g, color);
        bar(left, top + t + g, left + t, top + t + g + s, color);

        // Devolve o estado que o resto da HUD vanilla espera
        GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(Gui.icons);
        GlStateManager.enableBlend();
    }

    private void bar(int x1, int y1, int x2, int y2, int color) {
        if (outline.isOn()) Gui.drawRect(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFF000000);
        Gui.drawRect(x1, y1, x2, y2, color);
    }
}
