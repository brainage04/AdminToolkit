package io.github.brainage04.admintoolkit.mixin.item;

import io.github.brainage04.admintoolkit.config.EnumToggle;
import io.github.brainage04.brainagelib.server.CurrentServer;
import net.minecraft.world.item.component.Consumable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Consumable.class)
public class ConsumableMixin {
    @Inject(method = "consumeTicks()I", at = @At("HEAD"), cancellable = true)
    private void consumeTicks$injected(final CallbackInfoReturnable<Integer> cir) {
        if (CurrentServer.get() != null && EnumToggle.INSTANT_CONSUME.enabled()) {
            cir.setReturnValue(1);
        }
    }
}
