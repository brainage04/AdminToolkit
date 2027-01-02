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
                            "preserved_loyalty_trident_is_not_duplicated",
                            AdminToolkitGameTests::preservedLoyaltyTridentIsNotDuplicated),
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
                            "setup_scoreboard_rejects_conflicting_objective",
                            AdminToolkitGameTests::setupScoreboardRejectsConflictingObjective),
                    Map.entry(
                            "max_enchant_resolves_conflicts_by_preference",
                            AdminToolkitGameTests::maxEnchantResolvesConflictsByPreference),
                    Map.entry(
                            "hunger_and_cooldown_rules_affect_players",
                            AdminToolkitGameTests::hungerAndCooldownRulesAffectPlayers),
                    Map.entry(
                            "messages_show_proper_names",
                            AdminToolkitGameTests::messagesShowProperNames),
                    Map.entry(
                            "enchanting_rules_waive_level_costs_and_cap",
                            AdminToolkitGameTests::enchantingRulesWaiveLevelCostsAndCap),
                    Map.entry(
                            "free_anvils_need_no_levels_and_keep_repair_material",
                            AdminToolkitGameTests::freeAnvilsNeedNoLevelsAndKeepRepairMaterial),
                    Map.entry(
                            "every_kit_is_worn_and_in_order",
                            AdminToolkitGameTests::everyKitIsWornAndInOrder),
                    Map.entry(
                            "a_kit_moves_what_was_there_to_the_end",
                            AdminToolkitGameTests::aKitMovesWhatWasThereToTheEnd),
                    Map.entry(
                            "player_commands_affect_their_targets",
                            AdminToolkitGameTests::playerCommandsAffectTheirTargets),
                    Map.entry(
                            "heal_leaves_dead_players_dead",
                            AdminToolkitGameTests::healLeavesDeadPlayersDead),
                    Map.entry(
                            "flight_and_enchanting_abilities_follow_menu_and_game_mode",
                            AdminToolkitGameTests
                                    ::flightAndEnchantingAbilitiesFollowMenuAndGameMode),
                    Map.entry(
                            "every_command_answers_in_the_shared_style",
                            AdminToolkitGameTests::everyCommandAnswersInTheSharedStyle),
                    Map.entry(
                            "the_config_command_changes_toggles_and_rankings",
                            AdminToolkitGameTests::theConfigCommandChangesTogglesAndRankings));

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
