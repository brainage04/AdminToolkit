package io.github.brainage04.admintoolkit.config;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public final class ToggleChecks {
    /// Vanilla shows "Too Expensive!" and refuses the anvil result at this cost.
    public static final int TOO_EXPENSIVE_ANVIL_COST = 40;

    private ToggleChecks() {}

    public static boolean isEnabledFor(final Entity entity, final EnumConfigToggle toggle) {
        return entity.level() instanceof ServerLevel && AdminToolkitConfigManager.isEnabled(toggle);
    }
}
