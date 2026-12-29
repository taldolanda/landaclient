package com.seuclient.module;

/** Modulo com texto na tela. O texto e refeito no maximo 10x por segundo. */
public abstract class HudModule extends Module {
    public int x, y;
    private String cached = "";
    private int cachedWidth;
    private long nextUpdate;

    protected HudModule(String name, int x, int y) {
        super(name, true);
        this.x = x;
        this.y = y;
    }

    protected abstract String buildText();

    private void refresh() {
        long now = System.currentTimeMillis();
        if (now < nextUpdate) return;
        nextUpdate = now + 100;
        String text = buildText();
        if (!text.equals(cached)) {
            cached = text;
            cachedWidth = mc.fontRendererObj.getStringWidth(text);
        }
    }

    public int width() { refresh(); return cachedWidth + 6; }
    public int height() { return 13; }

    public void render() {
        refresh();
        if (cached.isEmpty()) return;
        net.minecraft.client.gui.Gui.drawRect(x, y, x + cachedWidth + 6, y + 13, 0x80000000);
        mc.fontRendererObj.drawStringWithShadow(cached, x + 3, y + 3, 0xFFFFFFFF);
    }
}
