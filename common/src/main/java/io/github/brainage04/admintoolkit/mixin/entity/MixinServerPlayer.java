package io.github.brainage04.admintoolkit.mixin.entity;

import io.github.brainage04.admintoolkit.command.player.NightVisionCommand;
import io.github.brainage04.admintoolkit.gamerule.ModGameRules;
import io.github.brainage04.admintoolkit.gamerule.RuleChecks;
import io.github.brainage04.admintoolkit.util.IShownAbilities;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/// Unmodified clients refuse to click an enchanting-table option, and render anvil costs as
/// unaffordable, unless the player has enough levels or creative-style infinite materials. While
/// `free_enchanting` is on, the client is told the player has infinite materials for as long as an
/// enchanting table, or an anvil whose result is obtainable, is open. The server's own abilities
/// never change.
///
/// An anvil costing 40 or more is not obtainable (unless `disable_too_expensive` caps it), and the
/// client only shows "Too Expensive!" to players without infinite materials, so the override is
/// dropped while the cost is that high. Outgoing abilities packets are rewritten in
/// `MixinServerCommonPacketListenerImpl`; this class tracks what the client was last told and
/// resends when the wanted state changes (menu opened or closed, cost or rule changed).
@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer implements IShownAbilities {
    @Unique private boolean admintoolkit$clientInstabuild;

    @Inject(
            method = "initMenu(Lnet/minecraft/world/inventory/AbstractContainerMenu;)V",
            at = @At("TAIL"))
    private void initMenu$syncShownAbilities(
            final AbstractContainerMenu menu, final CallbackInfo ci) {
        this.admintoolkit$syncShownAbilities();
    }

    @Inject(method = "doCloseContainer()V", at = @At("TAIL"))
    private void doCloseContainer$syncShownAbilities(final CallbackInfo ci) {
        this.admintoolkit$syncShownAbilities();
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void tick$syncShownAbilities(final CallbackInfo ci) {
        NightVisionCommand.maintain((ServerPlayer) (Object) this);
        this.admintoolkit$syncShownAbilities();
    }

    @Override
    public ClientboundPlayerAbilitiesPacket admintoolkit$showAbilities(
            final ClientboundPlayerAbilitiesPacket packet) {
        final boolean instabuild = this.admintoolkit$shownInstabuild();
        this.admintoolkit$clientInstabuild = instabuild;
        if (packet.canInstabuild() == instabuild) {
            return packet;
        }
        final Abilities shown = new Abilities();
        shown.invulnerable = packet.isInvulnerable();
        shown.flying = packet.isFlying();
        shown.mayfly = packet.canFly();
        shown.instabuild = instabuild;
        shown.setFlyingSpeed(packet.getFlyingSpeed());
        shown.setWalkingSpeed(packet.getWalkingSpeed());
        return new ClientboundPlayerAbilitiesPacket(shown);
    }

    @Unique
    private void admintoolkit$syncShownAbilities() {
        final ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.connection != null
                && this.admintoolkit$clientInstabuild != this.admintoolkit$shownInstabuild()) {
            player.connection.send(new ClientboundPlayerAbilitiesPacket(player.getAbilities()));
        }
    }

    @Unique
    private boolean admintoolkit$shownInstabuild() {
        final ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.getAbilities().instabuild) {
            return true;
        }
        if (!RuleChecks.isEnabledFor(player, ModGameRules.freeEnchanting)) {
            return false;
        }
        final AbstractContainerMenu menu = player.containerMenu;
        return menu instanceof EnchantmentMenu
                || menu instanceof AnvilMenu anvil
                        && anvil.getCost() < ModGameRules.TOO_EXPENSIVE_ANVIL_COST;
    }
}
