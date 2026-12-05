package com.soun.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.soun.visuals.module.Module;
import com.soun.visuals.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Сохранение состояния модулей в config/sounvisuals.json (свои конфиги можно копировать и делиться ими). */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("sounvisuals.json"); }

    private Config() {}

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            Map<String, Boolean> map = GSON.fromJson(Files.readString(file()), new TypeToken<Map<String, Boolean>>() {}.getType());
            if (map == null) return;
            for (Module m : ModuleManager.ALL) if (map.containsKey(m.name)) m.enabled = map.get(m.name);
            ModuleManager.rebuild();
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            Map<String, Boolean> map = new LinkedHashMap<>();
            for (Module m : ModuleManager.ALL) map.put(m.name, m.enabled);
            Files.writeString(file(), GSON.toJson(map));
        } catch (Exception ignored) {}
    }
}
