package io.github.brainage04.brainageserverutils.util;

import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;

/// Implemented by `ServerPlayer` through a mixin.
public interface IShownAbilities {
    ClientboundPlayerAbilitiesPacket brainageserverutils$showAbilities(
            ClientboundPlayerAbilitiesPacket packet);
}
