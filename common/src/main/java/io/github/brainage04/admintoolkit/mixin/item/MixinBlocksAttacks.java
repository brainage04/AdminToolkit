package io.github.brainage04.admintoolkit.mixin.item;

import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import io.github.brainage04.admintoolkit.config.ToggleChecks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlocksAttacks.class)
public abstract class MixinBlocksAttacks {
    @Inject(
            method =
                    "disable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void disable$injected(
            final ServerLevel level,
            final LivingEntity user,
            final float baseSeconds,
            final ItemStack blockingWith,
            final CallbackInfo ci) {
        if (user instanceof Player player
                && ToggleChecks.isEnabledFor(player, EnumConfigToggle.DISABLE_ITEM_COOLDOWNS)) {
            ci.cancel();
        }
    }
}
