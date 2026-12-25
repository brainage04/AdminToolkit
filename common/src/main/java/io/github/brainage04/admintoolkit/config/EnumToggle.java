package io.github.brainage04.admintoolkit.config;

import java.util.Locale;
import net.minecraft.world.entity.Entity;

/// The on/off settings of `admintoolkit.json`. Each defaults to how the game behaves without the
/// mod.
public enum EnumToggle {
    DURABILITY(true),
    USE_UP_ITEMS(true),
    USE_UP_BUCKETS(true),
    INSTANT_CONSUME(false),
    HUNGER(true),
    FREE_ENCHANTING(false),
    FREE_ANVILS(false),
    TOO_EXPENSIVE_LIMIT(true),
    ITEM_COOLDOWNS(true),
    ALLOW_NIGHT_VISION(false);

    /// Vanilla shows "Too Expensive!" and refuses the anvil result at this cost.
    public static final int TOO_EXPENSIVE_ANVIL_COST = 40;

    private final String key = this.name().toLowerCase(Locale.ROOT);
    private final boolean vanilla;

    EnumToggle(final boolean vanilla) {
        this.vanilla = vanilla;
    }

    /// The value that leaves the game as it is.
    public boolean vanilla() {
        return this.vanilla;
    }

    /// The JSON key and the command literal.
    public String key() {
        return this.key;
    }

    public boolean enabled() {
        return AdminToolkitConfigManager.config().enabled(this);
    }

    /// Whether the setting is on and the entity is on the server side.
    public boolean enabledFor(final Entity entity) {
        return !entity.level().isClientSide() && this.enabled();
    }

    /// Whether the setting is off and the entity is on the server side.
    public boolean disabledFor(final Entity entity) {
        return !entity.level().isClientSide() && !this.enabled();
    }

    int bit() {
        return 1 << this.ordinal();
    }
}
