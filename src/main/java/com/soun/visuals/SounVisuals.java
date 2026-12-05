package com.soun.visuals;

import com.soun.visuals.auto.Automation;
import com.soun.visuals.gui.ClickGui;
import com.soun.visuals.mixin.HandledScreenAccessor;
import com.soun.visuals.module.ModuleManager;
import com.soun.visuals.render.Hud;
import com.soun.visuals.render.HitParticles;
import com.soun.visuals.render.JumpCircles;
import com.soun.visuals.render.WorldFx;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SounVisuals implements ClientModInitializer {
    public static KeyBinding guiKey, elytraKey, swapKey;

    private static KeyBinding key(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(id, InputUtil.Type.KEYSYM, code, "category.sounvisuals"));
    }

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        guiKey    = key("key.sounvisuals.gui", GLFW.GLFW_KEY_RIGHT_SHIFT);
        elytraKey = key("key.sounvisuals.elytra", GLFW.GLFW_KEY_R);
        swapKey   = key("key.sounvisuals.itemswap", GLFW.GLFW_KEY_V);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (guiKey.wasPressed()) mc.setScreen(new ClickGui());
            while (elytraKey.wasPressed()) Automation.elytraSwap(mc);
            while (swapKey.wasPressed()) Automation.itemSwap(mc);
            JumpCircles.tick(mc);
            Automation.tick(mc);
        });

        // Item Scroller
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof HandledScreen<?> hs) {
                ScreenMouseEvents.allowMouseScroll(screen).register((s, mx, my, hx, vy) ->
                        Automation.itemScroll(client, hs, ((HandledScreenAccessor) hs).soun$getFocusedSlot()));
            }
        });

        HudRenderCallback.EVENT.register(Hud::render);
        WorldRenderEvents.LAST.register(WorldFx::render);
        AttackEntityCallback.EVENT.register(HitParticles::onAttack);
    }
}
