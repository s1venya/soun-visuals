package com.soun.visuals;

import net.minecraft.client.gui.DrawContext;

/** Палитра: чёрный + яркий красный, полупрозрачные "водяные" панели. */
public final class Theme {
    public static final int BG        = 0xB40A0A0D;
    public static final int PANEL     = 0xCC121216;
    public static final int ROW       = 0x99181820;
    public static final int RED       = 0xFFFF2A3D;
    public static final int RED_DARK  = 0xFF7A0F1C;
    public static final int GLOW      = 0x28FF2A3D;
    public static final int WHITE     = 0xFFF2F2F2;
    public static final int GRAY      = 0xFF8A8A94;

    private Theme() {}

    /** Дешёвый скруглённый прямоугольник: только fill, без шейдеров и блюра. */
    public static void roundRect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { c.fill(x, y, x + w, y + h, color); return; }
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Мягкое свечение: 3 слоя с падающей прозрачностью. */
    public static void glow(DrawContext c, int x, int y, int w, int h, int r, int color) {
        int a = (color >>> 24) & 0xFF;
        for (int i = 3; i >= 1; i--) {
            int al = Math.max(4, a / (i + 1));
            roundRect(c, x - i * 2, y - i * 2, w + i * 4, h + i * 4, r + i * 2, (al << 24) | (color & 0xFFFFFF));
        }
    }

    public static int withAlpha(int rgb, float a) {
        return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | (rgb & 0xFFFFFF);
    }
}
