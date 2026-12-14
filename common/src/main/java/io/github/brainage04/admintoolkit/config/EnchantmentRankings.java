package io.github.brainage04.admintoolkit.config;

import java.util.List;
import net.minecraft.resources.Identifier;

public final class EnchantmentRankings {
    static final List<List<String>> DEFAULTS =
            List.of(
                    List.of(
                            "minecraft:sharpness",
                            "minecraft:density",
                            "minecraft:breach",
                            "minecraft:smite",
                            "minecraft:bane_of_arthropods",
                            "minecraft:impaling"),
                    List.of(
                            "minecraft:protection",
                            "minecraft:blast_protection",
                            "minecraft:fire_protection",
                            "minecraft:projectile_protection"),
                    List.of("minecraft:infinity", "minecraft:mending"),
                    List.of("minecraft:fortune", "minecraft:silk_touch"),
                    List.of("minecraft:multishot", "minecraft:piercing"),
                    List.of("minecraft:depth_strider", "minecraft:frost_walker"),
                    List.of("minecraft:loyalty", "minecraft:channeling", "minecraft:riptide"));

    private EnchantmentRankings() {}

    public static List<List<Identifier>> defaults() {
        return identifiers(DEFAULTS);
    }

    /// The rankings in effect, each ranking from most to least preferred.
    public static List<List<Identifier>> current() {
        return identifiers(AdminToolkitConfigManager.config().enchantmentRankings());
    }

    private static List<List<Identifier>> identifiers(final List<List<String>> rankings) {
        return rankings.stream()
                .map(ranking -> ranking.stream().map(Identifier::parse).toList())
                .toList();
    }
}
