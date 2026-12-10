package io.github.brainage04.brainageserverutils.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;

public final class PlayerUtils {
    private PlayerUtils() {}

    public static void updateHotbar(final ServerPlayer player) {
        for (int i = 0; i < Inventory.SELECTION_SIZE; i++) {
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
