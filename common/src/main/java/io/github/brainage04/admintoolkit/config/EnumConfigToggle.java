package io.github.brainage04.admintoolkit.config;

/// A boolean setting of `admintoolkit.json`, off by default. The key is the JSON field and the
/// command literal.
public enum EnumConfigToggle {
    DISABLE_DURABILITY("disable_durability", "prevents durability damage to item stacks"),
    DISABLE_ITEM_DECREMENT(
            "disable_item_decrement", "prevents ordinary item and ammunition consumption"),
    DISABLE_BUCKET_DECREMENT(
            "disable_bucket_decrement",
            "preserves the source bucket when creating a filled bucket result"),
    INSTANT_CONSUME(
            "instant_consume", "reduces food, drink and other consumable use time to one tick"),
    DISABLE_HUNGER("disable_hunger", "keeps hunger full and stops saturation from draining"),
    FREE_ENCHANTING(
            "free_enchanting",
            "enchanting tables and anvils cost no levels and have no level requirement"),
    DISABLE_TOO_EXPENSIVE(
            "disable_too_expensive",
            "caps anvil costs of 40 levels or more at 39 instead of showing \"Too Expensive!\""),
    DISABLE_ITEM_COOLDOWNS(
            "disable_item_cooldowns",
            "removes item cooldowns, and shields can no longer be disabled by axes");

    private final String key;
    private final String description;

    EnumConfigToggle(final String key, final String description) {
        this.key = key;
        this.description = description;
    }

    public String key() {
        return this.key;
    }

    public String description() {
        return this.description;
    }

    static int allBits() {
        return (1 << values().length) - 1;
    }

    int bit() {
        return 1 << this.ordinal();
    }
}
