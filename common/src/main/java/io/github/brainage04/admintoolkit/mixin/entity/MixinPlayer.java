package io.github.brainage04.admintoolkit.mixin.entity;

import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import io.github.brainage04.admintoolkit.config.ToggleChecks;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class MixinPlayer {
    /// Enchanting-table use still rerolls the enchantment seed but costs no levels.
    @ModifyVariable(
            method = "onEnchantmentPerformed(Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("HEAD"),
            argsOnly = true)
    private int onEnchantmentPerformed$waiveCost(final int enchantmentCost) {
        return ToggleChecks.isEnabledFor((Player) (Object) this, EnumConfigToggle.FREE_ENCHANTING)
                ? 0
                : enchantmentCost;
    }
}
