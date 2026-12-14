package io.github.brainage04.admintoolkit.mixin.item;

import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import io.github.brainage04.admintoolkit.config.ToggleChecks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class MixinItem {
    /// Decided per user, so only a user on a server level with the toggle on consumes instantly.
    @Inject(
            method =
                    "getUseDuration(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)I",
            at = @At("HEAD"),
            cancellable = true)
    private void getUseDuration$instantConsume(
            final ItemStack stack,
            final LivingEntity user,
            final CallbackInfoReturnable<Integer> cir) {
        if (stack.has(DataComponents.CONSUMABLE)
                && ToggleChecks.isEnabledFor(user, EnumConfigToggle.INSTANT_CONSUME)) {
            cir.setReturnValue(1);
        }
    }
}
