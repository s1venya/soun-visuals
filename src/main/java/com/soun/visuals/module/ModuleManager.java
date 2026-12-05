package com.soun.visuals.module;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();
    /** Включённые модули, отсортированные по ширине — пересобирается только при переключении (экономия FPS). */
    public static List<Module> active = new ArrayList<>();

    private ModuleManager() {}

    public static void init() {
        ALL.add(new Module("Halo",         Category.VISUALS, true));
        ALL.add(new Module("FlyingSword",  Category.VISUALS, true));
        ALL.add(new Module("EventESP",     Category.VISUALS, true));
        ALL.add(new Module("HitParticles", Category.VISUALS, true));
        ALL.add(new Module("Hitboxes",     Category.VISUALS, false));
        ALL.add(new Module("Sky",          Category.WORLD,   true));
        ALL.add(new Module("JumpCircles",  Category.WORLD,   true));
        ALL.add(new Module("Hud",          Category.HUD,     true));
        ALL.add(new Module("TargetHud",    Category.HUD,     true));
        // Автоматизация — по умолчанию выключена
        ALL.add(new Module("AutoEat",       Category.AUTO,  false));
        ALL.add(new Module("AutoPotion",    Category.AUTO,  false));
        ALL.add(new Module("AutoRespawn",   Category.AUTO,  false));
        ALL.add(new Module("AutoReconnect", Category.AUTO,  false));
        ALL.add(new Module("AutoLeave",     Category.AUTO,  false));
        ALL.add(new Module("TapeMouse",     Category.AUTO,  false));
        // Утилиты
        ALL.add(new Module("Sprint",        Category.UTILS, false));
        ALL.add(new Module("ItemScroller",  Category.UTILS, true));
        ALL.add(new Module("ElytraSwap",    Category.UTILS, true));
        ALL.add(new Module("ItemSwap",      Category.UTILS, true));
        ALL.add(new Module("TotemTracker",  Category.UTILS, true));
        ALL.add(new Module("PickupLogger",  Category.UTILS, true));
        ALL.add(new Module("StreamerMode",  Category.UTILS, false));
        com.soun.visuals.Config.load();
        rebuild();
    }

    public static boolean isOn(String name) {
        for (Module m : ALL) if (m.name.equals(name)) return m.enabled;
        return false;
    }

    public static void rebuild() {
        var tr = MinecraftClient.getInstance().textRenderer;
        List<Module> list = new ArrayList<>();
        for (Module m : ALL) if (m.enabled && m.category != Category.HUD) list.add(m);
        if (tr != null) list.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.name)).reversed());
        active = list;
    }
}
