package com.seuclient.gui;

import com.seuclient.ClientMod;
import com.seuclient.config.ConfigManager;
import com.seuclient.module.HudModule;
import com.seuclient.module.Module;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class HudEditor extends GuiScreen {
    private HudModule dragging;
    private int offsetX, offsetY;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, width, height, 0x60000000);
        drawCenteredString(fontRendererObj, "Arraste os elementos. ESC para salvar.", width / 2, height / 2 - 30, 0xFFFFFF);
        for (Module module : ClientMod.MODULES) {
            if (!(module instanceof HudModule) || !module.isEnabled()) continue;
            HudModule hud = (HudModule) module;
            drawRect(hud.x - 1, hud.y - 1, hud.x + hud.width() + 1, hud.y + hud.height() + 1, 0xFF55AAFF);
            hud.render();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button != 0) return;
        for (Module module : ClientMod.MODULES) {
            if (!(module instanceof HudModule) || !module.isEnabled()) continue;
            HudModule hud = (HudModule) module;
            if (mouseX >= hud.x && mouseX <= hud.x + hud.width() && mouseY >= hud.y && mouseY <= hud.y + hud.height()) {
                dragging = hud;
                offsetX = mouseX - hud.x;
                offsetY = mouseY - hud.y;
                return;
            }
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (dragging == null) return;
        dragging.x = Math.max(0, Math.min(width - dragging.width(), mouseX - offsetX));
        dragging.y = Math.max(0, Math.min(height - dragging.height(), mouseY - offsetY));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) { dragging = null; }

    @Override
    public void onGuiClosed() { ConfigManager.save(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
