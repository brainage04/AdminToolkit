package io.github.brainage04.admintoolkit.mixin.entity;

import io.github.brainage04.admintoolkit.config.EnumToggle;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    /// Enchanting-table use still rerolls the enchantment seed but costs no levels.
    @ModifyVariable(
            method = "onEnchantmentPerformed(Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("HEAD"),
            argsOnly = true)
    private int onEnchantmentPerformed$waiveCost(final int enchantmentCost) {
        return EnumToggle.FREE_ENCHANTING.enabledFor((Player) (Object) this) ? 0 : enchantmentCost;
    }
}
