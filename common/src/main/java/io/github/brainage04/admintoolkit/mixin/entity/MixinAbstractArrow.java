package io.github.brainage04.admintoolkit.mixin.entity;

import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import io.github.brainage04.admintoolkit.config.ToggleChecks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class MixinAbstractArrow {
    @Shadow public AbstractArrow.Pickup pickup;

    @Inject(method = "setOwner(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
    private void setOwner$disallowPickup(final Entity entity, final CallbackInfo ci) {
        if (entity instanceof Player player
                && ToggleChecks.isEnabledFor(player, EnumConfigToggle.DISABLE_ITEM_DECREMENT)) {
            this.pickup = AbstractArrow.Pickup.DISALLOWED;
        }
    }
}
