package com.seuclient;

import com.seuclient.config.ConfigManager;
import com.seuclient.gui.ClickGUI;
import com.seuclient.hud.HudManager;
import com.seuclient.module.*;
import com.seuclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

@Mod(modid = "seuclient", name = "SeuClient", version = "1.0.0", clientSideOnly = true)
public class ClientMod {
    public static final List<Module> MODULES = new ArrayList<Module>();

    private final KeyBinding menuKey = new KeyBinding("Abrir SeuClient", Keyboard.KEY_RSHIFT, "SeuClient");

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        CombatTracker tracker = new CombatTracker();
        MODULES.add(new CpsModule());
        MODULES.add(new FpsModule());
        MODULES.add(new ComboModule(tracker));
        MODULES.add(new ReachModule(tracker));
        MODULES.add(new ToggleModule());
        MODULES.add(new MotionBlurModule());
        MODULES.add(new HurtCamModule());
        MODULES.add(new CrosshairModule());
        MODULES.add(new CullingModule());
        MODULES.add(new LowGraphicsModule());

        ConfigManager.load();

        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(tracker);
        MinecraftForge.EVENT_BUS.register(new HudManager());
        for (Module module : MODULES) MinecraftForge.EVENT_BUS.register(module);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (menuKey.isPressed()) Minecraft.getMinecraft().displayGuiScreen(new ClickGUI());
    }
}
