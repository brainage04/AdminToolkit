package io.github.brainage04.admintoolkit.gamerule;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.gamerules.GameRule;

public final class ModGameRules {
    /// Vanilla shows "Too Expensive!" and refuses the anvil result at this cost.
    public static final int TOO_EXPENSIVE_ANVIL_COST = 40;

    public static GameRule<Boolean> disableDurability;
    public static GameRule<Boolean> disableItemDecrement;
    public static GameRule<Boolean> disableBucketDecrement;
    public static GameRule<Boolean> instantConsume;
    public static GameRule<Boolean> disableHunger;
    public static GameRule<Boolean> freeEnchanting;
    public static GameRule<Boolean> disableTooExpensive;
    public static GameRule<Boolean> disableItemCooldowns;
    public static GameRule<Boolean> allowNightVision;

    public static List<GameRule<Boolean>> registered = List.of();

    private ModGameRules() {}

    public static void initialize(final Function<String, GameRule<Boolean>> registrar) {
        disableDurability = registrar.apply("disable_durability");
        disableItemDecrement = registrar.apply("disable_item_decrement");
        disableBucketDecrement = registrar.apply("disable_bucket_decrement");
        instantConsume = registrar.apply("instant_consume");
        disableHunger = registrar.apply("disable_hunger");
        freeEnchanting = registrar.apply("free_enchanting");
        disableTooExpensive = registrar.apply("disable_too_expensive");
        disableItemCooldowns = registrar.apply("disable_item_cooldowns");
        allowNightVision = registrar.apply("allow_night_vision");
        registered =
                List.of(
                        disableDurability,
                        disableItemDecrement,
                        disableBucketDecrement,
                        instantConsume,
                        disableHunger,
                        freeEnchanting,
                        disableTooExpensive,
                        disableItemCooldowns,
                        allowNightVision);
    }
}
