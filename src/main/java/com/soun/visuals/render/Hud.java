package com.soun.visuals.render;

import com.soun.visuals.Theme;
import com.soun.visuals.module.Module;
import com.soun.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public final class Hud {
    private Hud() {}

    public static void render(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || !ModuleManager.isOn("Hud")) return;
        TextRenderer tr = mc.textRenderer;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();

        // Ватермарк
        String fps = mc.getCurrentFps() + " fps";
        int ww = tr.getWidth("SOUN") + tr.getWidth(" visuals") + tr.getWidth(fps) + 26;
        Theme.glow(ctx, 6, 6, ww, 18, 6, Theme.GLOW);
        Theme.roundRect(ctx, 6, 6, ww, 18, 6, Theme.BG);
        Theme.roundRect(ctx, 6, 6, 3, 18, 1, Theme.RED);
        int x = 14;
        ctx.drawText(tr, "SOUN", x, 11, Theme.RED, true); x += tr.getWidth("SOUN");
        ctx.drawText(tr, " visuals", x, 11, Theme.WHITE, true); x += tr.getWidth(" visuals") + 8;
        ctx.drawText(tr, fps, x, 11, Theme.GRAY, false);

        // Список модулей справа
        int y = 6;
        for (Module m : ModuleManager.active) {
            int w = tr.getWidth(m.name) + 12;
            int rx = sw - w - 6;
            Theme.roundRect(ctx, rx, y, w, 13, 4, Theme.BG);
            ctx.fill(sw - 8, y + 3, sw - 6, y + 10, Theme.RED);
            ctx.drawText(tr, m.name, rx + 5, y + 3, Theme.WHITE, false);
            y += 15;
        }

        // Координаты внизу слева
        String xyz = ModuleManager.isOn("StreamerMode") ? "XYZ  hidden"
                : String.format("XYZ  %.1f  %.1f  %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        int cw = tr.getWidth(xyz) + 12;
        Theme.roundRect(ctx, 6, sh - 22, cw, 16, 5, Theme.BG);
        ctx.drawText(tr, xyz, 12, sh - 18, Theme.WHITE, false);

        // Счётчик тотемов
        if (ModuleManager.isOn("TotemTracker")) {
            String tt = "Totems  " + com.soun.visuals.auto.Automation.totems;
            Theme.roundRect(ctx, 6, sh - 42, tr.getWidth(tt) + 12, 16, 5, Theme.BG);
            ctx.drawText(tr, tt, 12, sh - 38, com.soun.visuals.auto.Automation.totems == 0 ? Theme.RED : Theme.WHITE, false);
        }

        // Лог подобранных предметов
        if (ModuleManager.isOn("PickupLogger")) {
            int py = sh - 24;
            var list = com.soun.visuals.auto.Automation.pickups;
            for (int i = list.size() - 1; i >= 0; i--) {
                String t = list.get(i).text();
                int w = tr.getWidth(t) + 12;
                Theme.roundRect(ctx, sw - w - 6, py, w, 14, 4, Theme.BG);
                ctx.fill(sw - 8, py + 3, sw - 6, py + 11, Theme.RED);
                ctx.drawText(tr, t, sw - w - 1, py + 3, Theme.WHITE, false);
                py -= 16;
            }
        }

        // Target HUD
        if (ModuleManager.isOn("TargetHud")) {
            Entity t = mc.targetedEntity;
            if (t instanceof LivingEntity le) {
                int w = 120, h = 34, tx = sw / 2 + 20, ty = sh / 2 + 20;
                Theme.glow(ctx, tx, ty, w, h, 7, Theme.GLOW);
                Theme.roundRect(ctx, tx, ty, w, h, 7, Theme.BG);
                ctx.drawText(tr, le.getName().getString(), tx + 8, ty + 6, Theme.WHITE, true);
                float hp = Math.max(0, Math.min(1, le.getHealth() / le.getMaxHealth()));
                Theme.roundRect(ctx, tx + 8, ty + 20, w - 16, 6, 3, Theme.ROW);
                Theme.roundRect(ctx, tx + 8, ty + 20, Math.max(4, (int) ((w - 16) * hp)), 6, 3, Theme.RED);
            }
        }
    }
}
