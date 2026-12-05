package com.soun.visuals.gui;

import com.soun.visuals.Theme;
import com.soun.visuals.module.Category;
import com.soun.visuals.module.Module;
import com.soun.visuals.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGui extends Screen {
    private static final int PW = 110, ROW_H = 16, HEAD_H = 20, GAP = 10;

    public ClickGui() { super(Text.literal("Soun Visuals")); }

    private int panelX(int idx) {
        int total = Category.values().length * PW + (Category.values().length - 1) * GAP;
        return (width - total) / 2 + idx * (PW + GAP);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x99000000);
        int idx = 0;
        for (Category cat : Category.values()) {
            int x = panelX(idx++), y = 40;
            int count = 0;
            for (Module m : ModuleManager.ALL) if (m.category == cat) count++;
            int h = HEAD_H + count * ROW_H + 6;

            Theme.glow(ctx, x, y, PW, h, 8, Theme.GLOW);
            Theme.roundRect(ctx, x, y, PW, h, 8, Theme.PANEL);
            Theme.roundRect(ctx, x, y, PW, HEAD_H, 8, Theme.RED_DARK);
            ctx.drawCenteredTextWithShadow(textRenderer, cat.name(), x + PW / 2, y + 6, Theme.WHITE);

            int ry = y + HEAD_H + 3;
            for (Module m : ModuleManager.ALL) {
                if (m.category != cat) continue;
                boolean hover = mx >= x + 4 && mx <= x + PW - 4 && my >= ry && my < ry + ROW_H - 2;
                Theme.roundRect(ctx, x + 4, ry, PW - 8, ROW_H - 2, 4, m.enabled ? Theme.RED : (hover ? 0xCC24242C : Theme.ROW));
                ctx.drawText(textRenderer, m.name, x + 9, ry + 3, m.enabled ? Theme.WHITE : Theme.GRAY, false);
                ry += ROW_H;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int idx = 0;
        for (Category cat : Category.values()) {
            int x = panelX(idx++), ry = 40 + HEAD_H + 3;
            for (Module m : ModuleManager.ALL) {
                if (m.category != cat) continue;
                if (mx >= x + 4 && mx <= x + PW - 4 && my >= ry && my < ry + ROW_H - 2) {
                    m.toggle();
                    return true;
                }
                ry += ROW_H;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
