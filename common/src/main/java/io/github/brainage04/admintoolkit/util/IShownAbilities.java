package io.github.brainage04.admintoolkit.util;

import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;

/// Implemented by `ServerPlayer` through a mixin.
public interface IShownAbilities {
    ClientboundPlayerAbilitiesPacket admintoolkit$showAbilities(
            ClientboundPlayerAbilitiesPacket packet);
}
