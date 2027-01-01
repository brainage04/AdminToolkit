package io.github.brainage04.admintoolkit.mixin.inventory;

import io.github.brainage04.admintoolkit.config.EnumToggle;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Shadow @Final private DataSlot cost;
    @Shadow private int repairItemCountCost;
    @Shadow private boolean onlyRenaming;

    private AnvilMenuMixin(
            final MenuType<?> menuType,
            final int containerId,
            final Inventory inventory,
            final ContainerLevelAccess access,
            final ItemCombinerMenuSlotDefinition itemInputSlots) {
        super(menuType, containerId, inventory, access, itemInputSlots);
    }

    @Inject(
            method = "mayPickup(Lnet/minecraft/world/entity/player/Player;Z)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void mayPickup$waiveLevelRequirement(
            final Player player, final boolean hasItem, final CallbackInfoReturnable<Boolean> cir) {
        if (EnumToggle.FREE_ANVILS.enabledFor(player)) {
            cir.setReturnValue(this.cost.get() > 0);
        }
    }

    @Redirect(
            method =
                    "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/player/Player;giveExperienceLevels(I)V"))
    private void onTake$waiveCost(final Player player, final int levels) {
        if (!EnumToggle.FREE_ANVILS.enabledFor(player)) {
            player.giveExperienceLevels(levels);
        }
    }

    /// Renaming is the one job for which `onTake` leaves the second slot alone. A book or a second
    /// tool is still used up, because the result holds what it gave.
    @Inject(
            method =
                    "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"))
    private void onTake$keepRepairMaterial(
            final Player player, final ItemStack carried, final CallbackInfo ci) {
        if (this.repairItemCountCost > 0 && EnumToggle.FREE_ANVILS.enabledFor(player)) {
            this.repairItemCountCost = 0;
            this.onlyRenaming = true;
        }
    }

    /// The result is computed in `createResult` on Fabric and in `createResultInternal` on
    /// NeoForge. Only the "Too Expensive" check runs with a cost of 40 or more; the earlier
    /// creative-mode compatibility check (vanilla only) runs while the cost is still 1. Capping the
    /// cost at 39 keeps unmodified clients' display consistent. Stacked inputs are left alone:
    /// vanilla prices those at 40 purely to forbid them.
    @Redirect(
            method = {"createResult()V", "createResultInternal()V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z"),
            require = 1)
    private boolean createResult$capCost(final Player player) {
        if (this.cost.get() >= EnumToggle.TOO_EXPENSIVE_ANVIL_COST
                && this.inputSlots.getItem(0).getCount() == 1
                && EnumToggle.TOO_EXPENSIVE_LIMIT.disabledFor(player)) {
            this.cost.set(EnumToggle.TOO_EXPENSIVE_ANVIL_COST - 1);
            return true;
        }
        return player.hasInfiniteMaterials();
    }
}
