package com.seuclient.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.seuclient.ClientMod;
import com.seuclient.module.HudModule;
import com.seuclient.module.LowGraphicsModule;
import com.seuclient.module.Module;
import com.seuclient.module.Setting;
import net.minecraft.client.Minecraft;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private static File file() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/seuclient.json");
    }

    private static List<Setting> saved(Module module) {
        List<Setting> list = new ArrayList<Setting>(module.settings);
        if (module instanceof LowGraphicsModule) {
            LowGraphicsModule low = (LowGraphicsModule) module;
            list.add(low.oldParticles);
            list.add(low.oldClouds);
            list.add(low.oldAo);
            list.add(low.oldFancy);
        }
        return list;
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module module : ClientMod.MODULES) {
            JsonObject json = new JsonObject();
            json.addProperty("enabled", module.isEnabled());
            if (module instanceof HudModule) {
                json.addProperty("x", ((HudModule) module).x);
                json.addProperty("y", ((HudModule) module).y);
            }
            for (Setting s : saved(module)) json.addProperty(s.name, s.get());
            root.add(module.name, json);
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file()), "UTF-8")) {
            writer.write(new GsonBuilder().setPrettyPrinting().create().toJson(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!file().exists()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file()), "UTF-8")) {
            JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
            for (Module module : ClientMod.MODULES) {
                if (!root.has(module.name)) continue;
                JsonObject json = root.getAsJsonObject(module.name);
                if (json.has("enabled")) module.restoreEnabled(json.get("enabled").getAsBoolean());
                if (module instanceof HudModule && json.has("x") && json.has("y")) {
                    ((HudModule) module).x = json.get("x").getAsInt();
                    ((HudModule) module).y = json.get("y").getAsInt();
                }
                for (Setting s : saved(module)) if (json.has(s.name)) s.set(json.get(s.name).getAsDouble());
            }
        } catch (Exception e) {
            // Config corrompido nao deve impedir o jogo de abrir
            e.printStackTrace();
        }
    }
}
