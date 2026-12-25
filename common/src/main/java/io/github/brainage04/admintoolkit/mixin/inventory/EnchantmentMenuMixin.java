package io.github.brainage04.admintoolkit.mixin.inventory;

import io.github.brainage04.admintoolkit.config.EnumToggle;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    /// A free enchantment is paid with lapis from nowhere, so the slot may be empty and keeps what
    /// is in it.
    @Redirect(
            method = "clickMenuButton(Lnet/minecraft/world/entity/player/Player;I)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/Container;getItem(I)Lnet/minecraft/world/item/ItemStack;",
                            ordinal = 1))
    private ItemStack clickMenuButton$needNoLapis(
            final Container enchantSlots, final int slot, final Player player, final int buttonId) {
        return EnumToggle.FREE_ENCHANTING.enabledFor(player)
                ? new ItemStack(Items.LAPIS_LAZULI, Items.LAPIS_LAZULI.getDefaultMaxStackSize())
                : enchantSlots.getItem(slot);
    }

    /// The second `hasInfiniteMaterials` check is the level requirement.
    @Redirect(
            method = "clickMenuButton(Lnet/minecraft/world/entity/player/Player;I)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z",
                            ordinal = 1))
    private boolean clickMenuButton$waiveLevelRequirement(final Player player) {
        return player.hasInfiniteMaterials() || EnumToggle.FREE_ENCHANTING.enabledFor(player);
    }
}
