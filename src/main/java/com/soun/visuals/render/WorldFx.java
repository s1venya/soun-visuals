package com.soun.visuals.render;

import com.soun.visuals.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class WorldFx {
    private WorldFx() {}

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        MatrixStack ms = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float td = ctx.tickCounter().getTickDelta(true);
        double time = (System.currentTimeMillis() % 100000L) / 1000.0;

        if (ctx.consumers() instanceof VertexConsumerProvider.Immediate imm) imm.draw();

        // --- Круги от прыжка ---
        if (ModuleManager.isOn("JumpCircles")) {
            for (JumpCircles.Circle c : JumpCircles.circles) {
                float age = (JumpCircles.now() - c.startTick() + td) / JumpCircles.LIFE;
                if (age < 0 || age > 1) continue;
                double r = 0.3 + age * 1.8;
                int alpha = (int) ((1 - age) * 200);
                double cx = c.pos().x - cam.x, cy = c.pos().y + 0.02 - cam.y, cz = c.pos().z - cam.z;
                Draw.ring(ms, cx, cy, cz, r - 0.07, r, (alpha << 24) | 0xFF2A3D, 40);
                Draw.ring(ms, cx, cy, cz, 0, r - 0.07, ((alpha / 6) << 24) | 0xFF2A3D, 40);
            }
        }

        PlayerEntity p = mc.player;
        double px = MathHelper.lerp(td, p.prevX, p.getX());
        double py = MathHelper.lerp(td, p.prevY, p.getY());
        double pz = MathHelper.lerp(td, p.prevZ, p.getZ());

        // --- Нимб (виден в 3-м лице) ---
        if (ModuleManager.isOn("Halo") && !mc.options.getPerspective().isFirstPerson()) {
            double hy = py + p.getHeight() + 0.18 + Math.sin(time * 2) * 0.03;
            double rx = px - cam.x, ry = hy - cam.y, rz = pz - cam.z;
            Draw.ring(ms, rx, ry, rz, 0.26, 0.34, 0xF0FF2A3D, 32);
            Draw.ring(ms, rx, ry, rz, 0.22, 0.38, 0x40FF2A3D, 32); // мягкое свечение
        }

        VertexConsumerProvider consumers = ctx.consumers();
        if (consumers == null) return;

        // --- Летающий меч ---
        if (ModuleManager.isOn("FlyingSword")) {
            ItemStack held = p.getMainHandStack();
            ItemStack sword = held.isIn(ItemTags.SWORDS) ? held : new ItemStack(Items.NETHERITE_SWORD);
            double a = time * 1.8;
            double sx = px - cam.x + Math.cos(a) * 0.95;
            double sy = py - cam.y + p.getHeight() * 0.85 + Math.sin(time * 2.4) * 0.12;
            double sz = pz - cam.z + Math.sin(a) * 0.95;
            ms.push();
            ms.translate(sx, sy, sz);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) (-Math.toDegrees(a) + 90)));
            ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-45));
            ms.scale(1.25f, 1.25f, 1.25f);
            mc.getItemRenderer().renderItem(sword, ModelTransformationMode.FIXED,
                    LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, ms, consumers, mc.world, 0);
            ms.pop();
        }

        if (ModuleManager.isOn("Hitboxes")) hitboxes(ctx, consumers, mc, cam);

        // --- Event ESP (рамки с проверкой глубины — сквозь стены не светит) ---
        if (ModuleManager.isOn("EventESP")) {
            VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
            for (Entity e : mc.world.getEntities()) {
                if (e == p || e.squaredDistanceTo(p) > 64 * 64) continue;
                float r, g, b;
                if (e instanceof ItemEntity)        { r = 1f; g = 0.75f; b = 0.2f; }
                else if (e instanceof PlayerEntity) { r = 1f; g = 0.16f; b = 0.24f; }
                else if (isEventMarker(e))          { r = 1f; g = 1f;    b = 1f; }
                else continue;
                Box box = e.getBoundingBox().offset(-cam.x, -cam.y, -cam.z);
                WorldRenderer.drawBox(ms, lines, box, r, g, b, 1f);
            }
        }
    }

    private static void hitboxes(WorldRenderContext ctx, VertexConsumerProvider consumers, MinecraftClient mc, Vec3d cam) {
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof net.minecraft.entity.LivingEntity) || e == mc.player || e.squaredDistanceTo(mc.player) > 48 * 48) continue;
            Box box = e.getBoundingBox().offset(-cam.x, -cam.y, -cam.z);
            WorldRenderer.drawBox(ctx.matrixStack(), lines, box, 1f, 0.16f, 0.24f, 1f);
        }
    }

    /** Метки ивентов: именованные сущности, в имени которых есть "ивент"/"event". */
    private static boolean isEventMarker(Entity e) {
        if (!e.hasCustomName()) return false;
        String n = e.getCustomName().getString().toLowerCase();
        return n.contains("ивент") || n.contains("event");
    }
}
