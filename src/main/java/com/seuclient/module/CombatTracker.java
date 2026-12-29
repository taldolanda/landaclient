package com.seuclient.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * So le informacoes do cliente. Um hit e "confirmado" quando o hurtTime do alvo
 * volta a subir logo depois do seu ataque.
 */
public class CombatTracker {
    private final Minecraft mc = Minecraft.getMinecraft();
    private EntityLivingBase target;
    private Entity comboTarget;
    private long attackTime, hitTime;
    private int targetHurt, selfHurt;
    private double pendingReach;

    private int combo;
    private double reach;
    public long comboTimeout = 3000;

    public int getCombo() { return combo; }
    public double getReach() { return System.currentTimeMillis() - hitTime < 5000 ? reach : 0; }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.entityPlayer != mc.thePlayer || !(event.target instanceof EntityLivingBase)) return;
        if (target != event.target) {
            target = (EntityLivingBase) event.target;
            targetHurt = target.hurtTime;
        }
        attackTime = System.currentTimeMillis();
        MovingObjectPosition over = mc.objectMouseOver;
        if (over != null && over.entityHit == event.target) {
            pendingReach = over.hitVec.distanceTo(mc.thePlayer.getPositionEyes(1.0F));
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null) {
            combo = 0;
            target = null;
            comboTarget = null;
            return;
        }
        long now = System.currentTimeMillis();

        if (mc.thePlayer.hurtTime > selfHurt || mc.thePlayer.getHealth() <= 0) combo = 0;
        selfHurt = mc.thePlayer.hurtTime;

        if (target != null) {
            int hurt = target.hurtTime;
            if (hurt > targetHurt && now - attackTime < 1000) {
                if (comboTarget != target) combo = 0;
                comboTarget = target;
                combo++;
                reach = pendingReach;
                hitTime = now;
            }
            targetHurt = hurt;
            if (now - attackTime > 5000) target = null;
        }
        if (combo > 0 && now - hitTime > comboTimeout) combo = 0;
    }
}
