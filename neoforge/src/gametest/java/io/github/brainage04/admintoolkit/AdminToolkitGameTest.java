package io.github.brainage04.admintoolkit;

import io.github.brainage04.admintoolkit.gametest.AdminToolkitGameTests;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = AdminToolkit.MOD_ID)
public final class AdminToolkitGameTest {
    private static final Map<String, Consumer<GameTestHelper>> TESTS =
            Map.ofEntries(
                    Map.entry(
                            "item_and_consumption_rules_change_runtime_behavior",
                            AdminToolkitGameTests::itemAndConsumptionRulesChangeRuntimeBehavior),
                    Map.entry(
                            "durability_rule_prevents_item_damage",
                            AdminToolkitGameTests::durabilityRulePreventsItemDamage),
                    Map.entry(
                            "bucket_rule_preserves_source_without_duplicating_results",
                            AdminToolkitGameTests
                                    ::bucketRulePreservesSourceWithoutDuplicatingResults),
                    Map.entry(
                            "preserved_ammunition_cannot_be_picked_up",
                            AdminToolkitGameTests::preservedAmmunitionCannotBePickedUp),
                    Map.entry(
                            "loot_kits_give_pack_contents",
                            AdminToolkitGameTests::lootKitsGivePackContents),
                    Map.entry(
                            "night_vision_follows_player_toggle",
                            AdminToolkitGameTests::nightVisionFollowsPlayerToggle),
                    Map.entry(
                            "brainage_preset_tracks_diamond_ore",
                            AdminToolkitGameTests::brainagePresetTracksDiamondOre),
                    Map.entry(
                            "scoreboard_tracks_health_deaths_and_player_kills",
                            AdminToolkitGameTests::scoreboardTracksHealthDeathsAndPlayerKills),
                    Map.entry(
                            "max_enchant_resolves_conflicts_by_preference",
                            AdminToolkitGameTests::maxEnchantResolvesConflictsByPreference),
                    Map.entry(
                            "hunger_and_cooldown_rules_affect_players",
                            AdminToolkitGameTests::hungerAndCooldownRulesAffectPlayers),
                    Map.entry(
                            "enchanting_rules_waive_level_costs_and_cap",
                            AdminToolkitGameTests::enchantingRulesWaiveLevelCostsAndCap),
                    Map.entry(
                            "player_commands_affect_their_targets",
                            AdminToolkitGameTests::playerCommandsAffectTheirTargets),
                    Map.entry(
                            "flight_and_enchanting_abilities_follow_menu_and_game_mode",
                            AdminToolkitGameTests
                                    ::flightAndEnchantingAbilitiesFollowMenuAndGameMode),
                    Map.entry(
                            "rankings_reload_and_reject_invalid_configuration",
                            AdminToolkitGameTests::rankingsReloadAndRejectInvalidConfiguration),
                    Map.entry(
                            "rankings_from_previous_version_load",
                            AdminToolkitGameTests::rankingsFromPreviousVersionLoad),
                    Map.entry(
                            "default_rankings_keep_previous_format",
                            AdminToolkitGameTests::defaultRankingsKeepPreviousFormat),
                    Map.entry(
                            "unreadable_rankings_are_not_overwritten",
                            AdminToolkitGameTests::unreadableRankingsAreNotOverwritten));

    private AdminToolkitGameTest() {}

    @SubscribeEvent
    public static void registerTestFunctions(final RegisterEvent event) {
        TESTS.forEach(
                (name, test) ->
                        event.register(
                                BuiltInRegistries.TEST_FUNCTION.key(),
                                Identifier.fromNamespaceAndPath(AdminToolkit.MOD_ID, name),
                                () -> helper -> AdminToolkitGameTests.runIsolated(helper, test)));
    }
}
