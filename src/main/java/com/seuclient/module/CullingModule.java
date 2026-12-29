package com.seuclient.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Deixa de DESENHAR mobs e blocos especiais distantes. Jogadores nunca sao escondidos. */
public class CullingModule extends Module {
    private static CullingModule instance;
    private final Setting mobs = add(Setting.number("Dist. mobs", 48, 16, 96, 4));
    private final Setting tiles = add(Setting.number("Dist. baus/placas", 40, 16, 64, 4));

    public CullingModule() {
        super("Culling", true);
        instance = this;
    }

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre event) {
        Entity entity = event.entity;
        if (!isEnabled() || mc.thePlayer == null) return;
        if (entity instanceof EntityPlayer || entity instanceof IBossDisplayData) return;
        double max = mobs.get();
        if (entity.getDistanceSqToEntity(mc.thePlayer) > max * max) event.setCanceled(true);
    }

    /** Chamado pelo mixin. */
    public static boolean skipTile(TileEntity tile) {
        CullingModule m = instance;
        if (m == null || !m.isEnabled() || m.mc.thePlayer == null || tile instanceof TileEntityBeacon) return false;
        double max = m.tiles.get();
        return tile.getDistanceSq(m.mc.thePlayer.posX, m.mc.thePlayer.posY, m.mc.thePlayer.posZ) > max * max;
    }
}
