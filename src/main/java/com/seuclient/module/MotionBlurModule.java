package com.seuclient.module;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.ByteBuffer;

/**
 * Blur por acumulacao: mistura o quadro anterior sobre o atual antes da HUD.
 * Nao usa shaders e funciona com ou sem framebuffer (Fast Render).
 */
public class MotionBlurModule extends Module {
    private final Setting strength = add(Setting.number("Intensidade", 0.4, 0.1, 0.85, 0.05));
    private int texture, width, height;
    private boolean hasFrame;
    private Object world;

    public MotionBlurModule() { super("Motion Blur", false); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !isEnabled()) return;
        if (width != mc.displayWidth || height != mc.displayHeight) allocate();
        if (world != mc.theWorld) {
            world = mc.theWorld;
            hasFrame = false;
        }
        mc.entityRenderer.setupOverlayRendering();
        GlStateManager.bindTexture(texture);
        if (hasFrame) draw(event.resolution.getScaledWidth_double(), event.resolution.getScaledHeight_double());
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
        hasFrame = true;
    }

    private void allocate() {
        if (texture == 0) texture = GL11.glGenTextures();
        width = mc.displayWidth;
        height = mc.displayHeight;
        hasFrame = false;
        GlStateManager.bindTexture(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB, width, height, 0,
                GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
    }

    private void draw(double w, double h) {
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(1F, 1F, 1F, (float) strength.get());
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(0, h, 0).tex(0, 0).endVertex();
        buffer.pos(w, h, 0).tex(1, 0).endVertex();
        buffer.pos(w, 0, 0).tex(1, 1).endVertex();
        buffer.pos(0, 0, 0).tex(0, 1).endVertex();
        tessellator.draw();
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.enableAlpha();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
    }

    @Override
    protected void onDisable() { hasFrame = false; }
}
