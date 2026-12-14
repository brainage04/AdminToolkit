package io.github.brainage04.admintoolkit.config;

import java.util.List;

/// The document in `admintoolkit.json`. Toggles are one bit each in a volatile mask, so reading one
/// on any thread allocates nothing and sees the latest command or reload.
public final class AdminToolkitConfig {
    private volatile int enabledToggles;
    private final List<List<String>> enchantmentRankings;

    AdminToolkitConfig(final int enabledToggles, final List<List<String>> enchantmentRankings) {
        this.enabledToggles = enabledToggles;
        this.enchantmentRankings = enchantmentRankings;
    }

    public boolean isEnabled(final EnumConfigToggle toggle) {
        return (this.enabledToggles & toggle.bit()) != 0;
    }

    synchronized void set(final EnumConfigToggle toggle, final boolean enabled) {
        this.enabledToggles =
                enabled ? this.enabledToggles | toggle.bit() : this.enabledToggles & ~toggle.bit();
    }

    synchronized void setAll(final boolean enabled) {
        this.enabledToggles = enabled ? EnumConfigToggle.allBits() : 0;
    }

    /// Each ranking lists enchantment IDs from most to least preferred.
    public List<List<String>> enchantmentRankings() {
        return this.enchantmentRankings;
    }
}
