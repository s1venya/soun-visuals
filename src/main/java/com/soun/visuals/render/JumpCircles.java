package com.soun.visuals.render;

import com.soun.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public final class JumpCircles {
    public static final int LIFE = 24; // тиков
    public record Circle(Vec3d pos, long startTick) {}
    public static final List<Circle> circles = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static long tick;

    private JumpCircles() {}

    public static void tick(MinecraftClient mc) {
        tick++;
        circles.removeIf(c -> tick - c.startTick() > LIFE);
        if (mc.player == null) return;
        boolean g = mc.player.isOnGround();
        if (wasOnGround && !g && mc.player.getVelocity().y > 0.1 && ModuleManager.isOn("JumpCircles")) {
            circles.add(new Circle(mc.player.getPos(), tick));
        }
        wasOnGround = g;
    }

    public static long now() { return tick; }
}
