package io.github.brainage04.admintoolkit.command.player;

import io.github.brainage04.brainagelib.kit.KitOrder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/// Puts a kit on a player: the armour is worn, and the rest goes where `KitOrder` wants it. What
/// was worn or stood in the hotbar there moves to the last free slots of the inventory.
final class KitGiver {
    // The client predicted nothing: the server alone hands out the kit (as advancement rewards do).
    private static final Prediction SERVER_ONLY = Prediction.SERVER_ONLY;

    private final ServerPlayer player;
    private final Inventory inventory;
    private final boolean[] wanted = new boolean[Inventory.SLOT_OFFHAND + 1];

    private KitGiver(final ServerPlayer player) {
        this.player = player;
        this.inventory = player.getInventory();
    }

    static void give(final ServerPlayer player, final List<ItemStack> kit) {
        new KitGiver(player).give(kit);
    }

    private void give(final List<ItemStack> kit) {
        final List<ItemStack> takenOff = new ArrayList<>();
        final List<ItemStack> carried = new ArrayList<>();
        for (final ItemStack stack : kit) {
            final EquipmentSlot slot = this.player.getEquipmentSlotForItem(stack);
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && this.mayChange(slot)) {
                takenOff.addFirst(this.player.getItemBySlot(slot));
                this.player.setItemSlot(slot, slot.limit(stack));
            }
            if (!stack.isEmpty()) {
                carried.add(stack);
            }
        }

        final int[] slots = KitOrder.slots(carried);
        for (final int slot : slots) {
            if (slot != Inventory.NOT_FOUND_INDEX) {
                this.wanted[slot] = true;
            }
        }
        final List<ItemStack> rest = new ArrayList<>();
        for (final ItemStack worn : takenOff) {
            if (!worn.isEmpty() && !this.moveToEnd(worn, false) && !this.moveToEnd(worn, true)) {
                rest.add(worn);
            }
        }
        for (int index = 0; index < slots.length; index++) {
            final ItemStack stack = carried.get(index);
            if (slots[index] != Inventory.NOT_FOUND_INDEX && this.clear(slots[index], stack)) {
                this.inventory.setItem(slots[index], stack);
            } else {
                rest.add(stack);
            }
        }
        for (final ItemStack stack : rest) {
            this.fillStartedStacks(stack);
            if (!stack.isEmpty() && !this.moveToEnd(stack, true)) {
                this.inventory.placeItemBackInInventory(stack, SERVER_ONLY);
            }
        }
    }

    private void fillStartedStacks(final ItemStack stack) {
        int slot = this.inventory.getSlotWithRemainingSpace(stack);
        while (slot != Inventory.NOT_FOUND_INDEX && !stack.isEmpty()) {
            final int space = stack.getMaxStackSize() - this.inventory.getItem(slot).getCount();
            this.inventory.add(slot, stack.split(space));
            slot = this.inventory.getSlotWithRemainingSpace(stack);
        }
    }

    /// Curse of Binding holds worn armour, except in creative mode (`Equippable.java:132`).
    private boolean mayChange(final EquipmentSlot slot) {
        return this.player.isCreative()
                || !EnchantmentHelper.has(
                        this.player.getItemBySlot(slot),
                        EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
    }

    /// Whether the slot is free for the stack now. Only the hotbar is cleared for a kit, and the
    /// same item stays, so that the two can share a stack.
    private boolean clear(final int slot, final ItemStack stack) {
        final ItemStack there = this.inventory.getItem(slot);
        return there.isEmpty()
                || Inventory.isHotbarSlot(slot)
                        && !ItemStack.isSameItemSameComponents(there, stack)
                        && this.moveToEnd(there, false);
    }

    private boolean moveToEnd(final ItemStack stack, final boolean evenIfWanted) {
        for (int slot = Inventory.INVENTORY_SIZE - 1; slot >= Inventory.SELECTION_SIZE; slot--) {
            if (this.inventory.getItem(slot).isEmpty() && (evenIfWanted || !this.wanted[slot])) {
                this.inventory.setItem(slot, stack);
                return true;
            }
        }
        return false;
    }
}
