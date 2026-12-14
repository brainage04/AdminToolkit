package io.github.brainage04.admintoolkit.mixin.item;

import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import net.minecraft.world.item.component.Consumable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Consumable.class)
public class MixinConsumable {
    @Inject(method = "consumeTicks()I", at = @At("HEAD"), cancellable = true)
    private void consumeTicks$injected(final CallbackInfoReturnable<Integer> cir) {
        if (AdminToolkitConfigManager.isEnabled(EnumConfigToggle.INSTANT_CONSUME)) {
            cir.setReturnValue(1);
        }
    }
}
