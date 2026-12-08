package io.github.brainage04.brainageserverutils.util;

import net.minecraft.server.level.ServerPlayer;

public final class PlayerUtils {
    private static final int HOTBAR_SLOTS = 9;

    private PlayerUtils() {}

    public static void updateHotbar(final ServerPlayer player) {
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            updateHotbarSlot(player, i);
        }
    }

    public static void updateSelectedSlot(final ServerPlayer player) {
        updateHotbarSlot(player, player.getInventory().getSelectedSlot());
    }

    public static void updateHotbarSlot(final ServerPlayer player, final int slot) {
        player.connection.send(player.getInventory().createInventoryUpdatePacket(slot));
    }
}
