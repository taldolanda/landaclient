package com.seuclient.module;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ToggleModule extends HudModule {
    private final Setting sprint = add(Setting.toggle("Toggle Sprint", true));
    private final Setting sneak = add(Setting.toggle("Toggle Sneak", false));
    private boolean sprinting, sneaking;

    public ToggleModule() { super("Toggle Sprint/Sneak", 4, 68); }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) pressed(Keyboard.getEventKey());
    }

    @SubscribeEvent
    public void onMouse(InputEvent.MouseInputEvent event) {
        if (Mouse.getEventButtonState()) pressed(Mouse.getEventButton() - 100);
    }

    private void pressed(int code) {
        if (!isEnabled() || mc.currentScreen != null || code == 0) return;
        KeyBinding sprintKey = mc.gameSettings.keyBindSprint;
        KeyBinding sneakKey = mc.gameSettings.keyBindSneak;
        if (sprint.isOn() && code == sprintKey.getKeyCode()) {
            sprinting = !sprinting;
            if (!sprinting) KeyBinding.setKeyBindState(code, false);
        }
        if (sneak.isOn() && code == sneakKey.getKeyCode()) {
            sneaking = !sneaking;
            if (!sneaking) KeyBinding.setKeyBindState(code, false);
        }
    }

    // Roda antes da leitura de movimento do jogador. Com GUI aberta nao forca nada.
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.player != mc.thePlayer) return;
        if (!isEnabled() || mc.currentScreen != null) return;
        if (sprinting && sprint.isOn()) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
        if (sneaking && sneak.isOn()) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
    }

    @Override
    protected void onDisable() {
        if (sprinting) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
        if (sneaking) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        sprinting = sneaking = false;
    }

    @Override
    protected String buildText() {
        if (sneaking && sneak.isOn()) return "[Sneak: ON]";
        return sprinting && sprint.isOn() ? "[Sprint: ON]" : "[Sprint: OFF]";
    }
}
