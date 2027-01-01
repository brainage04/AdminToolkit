package io.github.brainage04.admintoolkit.mixin.item;

import io.github.brainage04.admintoolkit.config.EnumToggle;
import io.github.brainage04.admintoolkit.util.PlayerUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    public abstract Item getItem();

    @Inject(
            method = "consume(ILnet/minecraft/world/entity/LivingEntity;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void consume$injected(
            final int amount, final LivingEntity entity, final CallbackInfo ci) {
        if (this.getItem() instanceof BucketItem) {
            return;
        }

        if (!EnumToggle.USE_UP_ITEMS.disabledFor(entity)) {
            return;
        }

        if (entity instanceof ServerPlayer player) {
            PlayerUtils.updateSelectedSlot(player);
        }

        ci.cancel();
    }
}
