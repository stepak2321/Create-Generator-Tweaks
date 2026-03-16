package net.stepak2321.creategeneratortweaks.util;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.stepak2321.creategeneratortweaks.content.ModItems;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class ExpertGoggles {
    private ExpertGoggles() {
    }

    public static boolean isWearing(Player player) {
        if (player == null) {
            return false;
        }
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        return !head.isEmpty() && head.is(ModItems.EXPERT_GOGGLES.get());
    }

    /**
     * Server-safe way to check whether the local (client) player is wearing Expert Goggles.
     * Uses reflection so this class can be loaded on dedicated servers without client classes present.
     */
    public static boolean isWearingLocalPlayer() {
        try {
            Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
            Method getInstance = minecraftClass.getMethod("getInstance");
            Object mc = getInstance.invoke(null);
            if (mc == null) {
                return false;
            }

            Field playerField;
            try {
                playerField = minecraftClass.getField("player");
            } catch (NoSuchFieldException e) {
                playerField = minecraftClass.getDeclaredField("player");
                playerField.setAccessible(true);
            }
            Object player = playerField.get(mc);
            return player instanceof Player p && isWearing(p);
        } catch (Throwable ignored) {
            return false;
        }
    }
}