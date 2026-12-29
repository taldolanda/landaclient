package com.seuclient.gui;

import com.seuclient.ClientMod;
import com.seuclient.config.ConfigManager;
import com.seuclient.module.Module;
import com.seuclient.module.Setting;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.Locale;

/** Esquerda: clique no modulo para selecionar, no ON/OFF para alternar. Direita: opcoes. */
public class ClickGUI extends GuiScreen {
    private static final int W = 310, H = 214, ROW = 17, LIST = 140;
    private Module selected;
    private Setting dragging;

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int x = left(), y = top();
        drawRect(x, y, x + W, y + H, 0xE0101018);
        fontRendererObj.drawStringWithShadow("SeuClient", x + 6, y + 6, 0x55FFFF);
        drawRect(x + W - 76, y + 3, x + W - 4, y + 17, 0xFF303048);
        fontRendererObj.drawStringWithShadow("Editar HUD", x + W - 68, y + 6, 0xFFFFFF);

        for (int i = 0; i < ClientMod.MODULES.size(); i++) {
            Module m = ClientMod.MODULES.get(i);
            int ry = y + 24 + i * ROW;
            drawRect(x + 4, ry, x + LIST, ry + ROW - 2, m == selected ? 0xFF404060 : 0xFF202030);
            fontRendererObj.drawString(m.name, x + 8, ry + 4, 0xFFFFFF);
            fontRendererObj.drawString(m.isEnabled() ? "ON" : "OFF", x + LIST - 20, ry + 4,
                    m.isEnabled() ? 0x55FF55 : 0xFF5555);
        }

        if (selected == null) return;
        for (int i = 0; i < selected.settings.size(); i++) {
            Setting s = selected.settings.get(i);
            int sx = x + LIST + 6, sy = y + 24 + i * 23, sw = W - LIST - 12;
            String value = s.bool ? (s.isOn() ? "ON" : "OFF") : String.format(Locale.US, "%.2f", s.get());
            fontRendererObj.drawString(s.name + ": " + value, sx, sy, 0xFFFFFF);
            drawRect(sx, sy + 11, sx + sw, sy + 17, 0xFF303040);
            double fill = (s.get() - s.min) / (s.max - s.min);
            drawRect(sx, sy + 11, sx + (int) (sw * fill), sy + 17, 0xFF55AAFF);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button != 0) return;
        int x = left(), y = top();
        if (mouseX >= x + W - 76 && mouseX <= x + W - 4 && mouseY >= y + 3 && mouseY <= y + 17) {
            mc.displayGuiScreen(new HudEditor());
            return;
        }
        for (int i = 0; i < ClientMod.MODULES.size(); i++) {
            int ry = y + 24 + i * ROW;
            if (mouseX >= x + 4 && mouseX <= x + LIST && mouseY >= ry && mouseY < ry + ROW - 2) {
                selected = ClientMod.MODULES.get(i);
                if (mouseX >= x + LIST - 26) selected.setEnabled(!selected.isEnabled());
                return;
            }
        }
        if (selected == null) return;
        for (int i = 0; i < selected.settings.size(); i++) {
            Setting s = selected.settings.get(i);
            int sx = x + LIST + 6, sy = y + 24 + i * 23;
            if (mouseX >= sx && mouseX <= x + W - 6 && mouseY >= sy && mouseY <= sy + 19) {
                if (s.bool) s.set(s.isOn() ? 0 : 1);
                else {
                    dragging = s;
                    slide(mouseX);
                }
                return;
            }
        }
    }

    private void slide(int mouseX) {
        double fraction = (mouseX - (left() + LIST + 6)) / (double) (W - LIST - 12);
        fraction = Math.max(0, Math.min(1, fraction));
        dragging.set(dragging.min + fraction * (dragging.max - dragging.min));
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (dragging != null) slide(mouseX);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) { dragging = null; }

    @Override
    protected void keyTyped(char typed, int code) throws IOException {
        if (code == Keyboard.KEY_RSHIFT) mc.displayGuiScreen(null);
        else super.keyTyped(typed, code);
    }

    @Override
    public void onGuiClosed() { ConfigManager.save(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
