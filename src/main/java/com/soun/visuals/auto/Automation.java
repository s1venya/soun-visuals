package com.soun.visuals.auto;

import com.soun.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

import java.util.*;

/** Вся клиентская автоматизация и утилиты. Каждый модуль включается в ClickGUI (Right Shift). */
public final class Automation {
    private Automation() {}

    public record Pickup(String text, long until) {}
    public static final List<Pickup> pickups = new ArrayList<>();
    public static int totems;

    private static long ticks;
    // Auto Eat
    private static int eatPrevSlot = -1, eatTicks;
    // Auto Potion
    private static int potionCd, potionRestore = -1;
    // Auto Reconnect / Leave
    private static ServerInfo lastServer;
    private static boolean leftByAuto;
    private static int reconnectTimer = -1;
    // Tape Mouse
    private static boolean tapeHeld;
    // Item Swap
    private static int lastSlot = -1, prevSlot = -1;
    // Pickup logger
    private static Map<Item, Integer> lastCounts;

    public static void tick(MinecraftClient mc) {
        ticks++;
        if (mc.getCurrentServerEntry() != null) lastServer = mc.getCurrentServerEntry();

        // ---- Auto Reconnect (работает, пока игрока нет, на экране дисконнекта) ----
        if (ModuleManager.isOn("AutoReconnect") && mc.currentScreen instanceof DisconnectedScreen
                && lastServer != null && !leftByAuto) {
            if (reconnectTimer < 0) reconnectTimer = 60; // 3 сек
            if (--reconnectTimer == 0) {
                reconnectTimer = -1;
                ConnectScreen.connect(new MultiplayerScreen(new TitleScreen()), mc,
                        ServerAddress.parse(lastServer.address), lastServer, false, null);
            }
        } else reconnectTimer = -1;

        if (mc.player == null || mc.world == null) { lastCounts = null; return; }
        leftByAuto = false;
        ClientPlayerEntity p = mc.player;

        // ---- Sprint ----
        if (ModuleManager.isOn("Sprint") && mc.options.forwardKey.isPressed() && !p.isSneaking()
                && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6) p.setSprinting(true);

        // ---- Auto Respawn ----
        if (ModuleManager.isOn("AutoRespawn") && p.isDead()) p.requestRespawn();

        // ---- Item Swap: запоминаем прошлый слот ----
        int sel = p.getInventory().selectedSlot;
        if (sel != lastSlot) { prevSlot = lastSlot; lastSlot = sel; }

        autoEat(mc, p);
        autoPotion(mc, p);

        // ---- Auto Leave ----
        if (ModuleManager.isOn("AutoLeave") && !p.isDead() && p.getHealth() <= 5f
                && !mc.isInSingleplayer() && mc.getNetworkHandler() != null) {
            leftByAuto = true;
            mc.getNetworkHandler().getConnection().disconnect(Text.literal("Soun Auto Leave"));
            return;
        }

        // ---- Tape Mouse: зажатая кнопка атаки ----
        boolean tape = ModuleManager.isOn("TapeMouse") && mc.currentScreen == null;
        if (tape) { mc.options.attackKey.setPressed(true); tapeHeld = true; }
        else if (tapeHeld) { mc.options.attackKey.setPressed(false); tapeHeld = false; }

        // ---- Totem Tracker + Pickup Logger (раз в 10 тиков) ----
        if (ticks % 10 == 0) scanInventory(p);
        pickups.removeIf(e -> e.until() < ticks);
    }

    private static void autoEat(MinecraftClient mc, ClientPlayerEntity p) {
        boolean on = ModuleManager.isOn("AutoEat");
        if (eatPrevSlot >= 0) { // идёт приём пищи
            eatTicks++;
            boolean finished = !on || p.getHungerManager().getFoodLevel() >= 20
                    || (eatTicks > 3 && !p.isUsingItem()) || eatTicks > 120;
            if (finished) {
                mc.options.useKey.setPressed(false);
                p.getInventory().selectedSlot = eatPrevSlot;
                eatPrevSlot = -1;
            } else mc.options.useKey.setPressed(true);
            return;
        }
        if (!on || mc.currentScreen != null || p.isUsingItem() || p.getHungerManager().getFoodLevel() > 14) return;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.contains(DataComponentTypes.FOOD) && !isBadFood(s)) {
                eatPrevSlot = p.getInventory().selectedSlot;
                eatTicks = 0;
                p.getInventory().selectedSlot = i;
                mc.options.useKey.setPressed(true);
                return;
            }
        }
    }

    private static boolean isBadFood(ItemStack s) {
        return s.isOf(Items.ROTTEN_FLESH) || s.isOf(Items.SPIDER_EYE) || s.isOf(Items.POISONOUS_POTATO)
                || s.isOf(Items.PUFFERFISH) || s.isOf(Items.CHORUS_FRUIT);
    }

    /** Лечебное взрывное зелье при низком HP. */
    private static void autoPotion(MinecraftClient mc, ClientPlayerEntity p) {
        if (potionRestore >= 0) { p.getInventory().selectedSlot = potionRestore; potionRestore = -1; return; }
        if (potionCd > 0) potionCd--;
        if (!ModuleManager.isOn("AutoPotion") || potionCd > 0 || mc.currentScreen != null
                || p.isDead() || p.getHealth() > 8f || mc.interactionManager == null) return;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (!s.isOf(Items.SPLASH_POTION) || !isHealing(s)) continue;
            int old = p.getInventory().selectedSlot;
            float oldPitch = p.getPitch();
            p.getInventory().selectedSlot = i;
            p.setPitch(90f);
            mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            p.setPitch(oldPitch);
            potionRestore = old;
            potionCd = 20;
            return;
        }
    }

    private static boolean isHealing(ItemStack s) {
        PotionContentsComponent pc = s.get(DataComponentTypes.POTION_CONTENTS);
        if (pc == null) return false;
        for (StatusEffectInstance e : pc.getEffects()) {
            if (e.getEffectType().equals(StatusEffects.INSTANT_HEALTH)) return true;
        }
        return false;
    }

    private static void scanInventory(ClientPlayerEntity p) {
        Map<Item, Integer> cur = new HashMap<>();
        int t = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isEmpty()) continue;
            cur.merge(s.getItem(), s.getCount(), Integer::sum);
            if (s.isOf(Items.TOTEM_OF_UNDYING)) t += s.getCount();
        }
        totems = t;
        if (lastCounts != null && ModuleManager.isOn("PickupLogger")) {
            for (var e : cur.entrySet()) {
                int d = e.getValue() - lastCounts.getOrDefault(e.getKey(), 0);
                if (d > 0) {
                    pickups.add(new Pickup("+" + d + " " + e.getKey().getName().getString(), ticks + 80));
                    if (pickups.size() > 6) pickups.remove(0);
                }
            }
        }
        lastCounts = cur;
    }

    // ---------- Клавиши ----------

    /** Быстро надеть элитры, а если они уже надеты — вернуть нагрудник. */
    public static void elytraSwap(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || !ModuleManager.isOn("ElytraSwap")) return;
        boolean wearingElytra = p.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        var inv = p.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getStack(i);
            boolean match = wearingElytra
                    ? (s.getItem() instanceof ArmorItem a && a.getType() == ArmorItem.Type.CHESTPLATE)
                    : s.isOf(Items.ELYTRA);
            if (!match) continue;
            int slot = i < 9 ? 36 + i : i; // индекс в playerScreenHandler
            int id = p.playerScreenHandler.syncId;
            mc.interactionManager.clickSlot(id, slot, 0, SlotActionType.PICKUP, p);
            mc.interactionManager.clickSlot(id, 6, 0, SlotActionType.PICKUP, p);
            mc.interactionManager.clickSlot(id, slot, 0, SlotActionType.PICKUP, p);
            return;
        }
    }

    /** Мгновенно вернуться на предыдущий слот хотбара. */
    public static void itemSwap(MinecraftClient mc) {
        if (mc.player == null || !ModuleManager.isOn("ItemSwap") || prevSlot < 0 || prevSlot > 8) return;
        mc.player.getInventory().selectedSlot = prevSlot;
    }

    /** Shift + колесо над слотом = быстро переложить стак (сундуки, инвентарь). */
    public static boolean itemScroll(MinecraftClient mc, HandledScreen<?> screen,
                                     net.minecraft.screen.slot.Slot slot) {
        if (!ModuleManager.isOn("ItemScroller") || slot == null || !slot.hasStack()
                || !net.minecraft.client.gui.screen.Screen.hasShiftDown()
                || mc.interactionManager == null || mc.player == null) return true;
        mc.interactionManager.clickSlot(screen.getScreenHandler().syncId, slot.id, 0,
                SlotActionType.QUICK_MOVE, mc.player);
        return false; // съесть событие прокрутки
    }
}
