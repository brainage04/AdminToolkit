package io.github.brainage04.admintoolkit;

import io.github.brainage04.admintoolkit.gametest.AdminToolkitGameTests;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public final class AdminToolkitGameTest {
    @GameTest
    public void itemAndConsumptionRulesChangeRuntimeBehavior(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::itemAndConsumptionRulesChangeRuntimeBehavior);
    }

    @GameTest
    public void durabilityRulePreventsItemDamage(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::durabilityRulePreventsItemDamage);
    }

    @GameTest
    public void bucketRulePreservesSourceWithoutDuplicatingResults(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::bucketRulePreservesSourceWithoutDuplicatingResults);
    }

    @GameTest
    public void preservedAmmunitionCannotBePickedUp(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::preservedAmmunitionCannotBePickedUp);
    }

    @GameTest
    public void preservedLoyaltyTridentIsNotDuplicated(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::preservedLoyaltyTridentIsNotDuplicated);
    }

    @GameTest
    public void lootKitsGivePackContents(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(helper, AdminToolkitGameTests::lootKitsGivePackContents);
    }

    @GameTest
    public void messagesShowProperNames(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(helper, AdminToolkitGameTests::messagesShowProperNames);
    }

    @GameTest
    public void nightVisionFollowsPlayerToggle(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::nightVisionFollowsPlayerToggle);
    }

    @GameTest
    public void brainagePresetTracksDiamondOre(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::brainagePresetTracksDiamondOre);
    }

    @GameTest
    public void scoreboardTracksHealthDeathsAndPlayerKills(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::scoreboardTracksHealthDeathsAndPlayerKills);
    }

    @GameTest
    public void setupScoreboardRejectsConflictingObjective(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::setupScoreboardRejectsConflictingObjective);
    }

    @GameTest
    public void maxEnchantResolvesConflictsByPreference(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::maxEnchantResolvesConflictsByPreference);
    }

    @GameTest
    public void hungerAndCooldownRulesAffectPlayers(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::hungerAndCooldownRulesAffectPlayers);
    }

    @GameTest
    public void enchantingRulesWaiveLevelCostsAndCap(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::enchantingRulesWaiveLevelCostsAndCap);
    }

    @GameTest
    public void freeAnvilsNeedNoLevelsAndKeepRepairMaterial(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::freeAnvilsNeedNoLevelsAndKeepRepairMaterial);
    }

    @GameTest
    public void everyKitIsWornAndInOrder(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(helper, AdminToolkitGameTests::everyKitIsWornAndInOrder);
    }

    @GameTest
    public void aKitMovesWhatWasThereToTheEnd(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::aKitMovesWhatWasThereToTheEnd);
    }

    @GameTest
    public void playerCommandsAffectTheirTargets(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::playerCommandsAffectTheirTargets);
    }

    @GameTest
    public void healLeavesDeadPlayersDead(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(helper, AdminToolkitGameTests::healLeavesDeadPlayersDead);
    }

    @GameTest
    public void flightAndEnchantingAbilitiesFollowMenuAndGameMode(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::flightAndEnchantingAbilitiesFollowMenuAndGameMode);
    }

    @GameTest
    public void everyCommandAnswersInTheSharedStyle(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::everyCommandAnswersInTheSharedStyle);
    }

    @GameTest
    public void theConfigCommandChangesTogglesAndRankings(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::theConfigCommandChangesTogglesAndRankings);
    }
}
