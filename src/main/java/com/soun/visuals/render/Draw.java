package com.soun.visuals.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public final class Draw {
    private Draw() {}

    /** Плоское кольцо в горизонтальной плоскости. Координаты — относительно камеры. */
    public static void ring(MatrixStack ms, double x, double y, double z,
                            double inner, double outer, int argb, int segments) {
        ms.push();
        ms.translate(x, y, z);
        Matrix4f m = ms.peek().getPositionMatrix();

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= segments; i++) {
            double a = i * (Math.PI * 2 / segments);
            float c = (float) Math.cos(a), s = (float) Math.sin(a);
            b.vertex(m, (float) (c * outer), 0, (float) (s * outer)).color(argb);
            b.vertex(m, (float) (c * inner), 0, (float) (s * inner)).color(argb);
        }
        BufferRenderer.drawWithGlobalProgram(b.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        ms.pop();
    }
}
