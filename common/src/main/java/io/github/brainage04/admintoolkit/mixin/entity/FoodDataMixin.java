package io.github.brainage04.admintoolkit.mixin.entity;

import io.github.brainage04.admintoolkit.config.EnumToggle;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataMixin {
    @Shadow private int foodLevel;

    @Shadow private float exhaustionLevel;

    @Inject(method = "tick(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"))
    private void tick$injected(final ServerPlayer player, final CallbackInfo ci) {
        if (EnumToggle.HUNGER.disabledFor(player)) {
            this.foodLevel = FoodConstants.MAX_FOOD;
            this.exhaustionLevel = 0.0F;
        }
    }
}
