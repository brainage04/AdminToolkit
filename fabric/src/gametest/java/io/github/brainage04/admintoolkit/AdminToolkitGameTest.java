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
    public void lootKitsGivePackContents(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(helper, AdminToolkitGameTests::lootKitsGivePackContents);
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
    public void playerCommandsAffectTheirTargets(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::playerCommandsAffectTheirTargets);
    }

    @GameTest
    public void flightAndEnchantingAbilitiesFollowMenuAndGameMode(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::flightAndEnchantingAbilitiesFollowMenuAndGameMode);
    }

    @GameTest
    public void rankingsReloadAndRejectInvalidConfiguration(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::rankingsReloadAndRejectInvalidConfiguration);
    }

    @GameTest
    public void rankingsFromPreviousVersionLoad(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::rankingsFromPreviousVersionLoad);
    }

    @GameTest
    public void defaultRankingsKeepPreviousFormat(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::defaultRankingsKeepPreviousFormat);
    }

    @GameTest
    public void unreadableRankingsAreNotOverwritten(final GameTestHelper helper) {
        AdminToolkitGameTests.runIsolated(
                helper, AdminToolkitGameTests::unreadableRankingsAreNotOverwritten);
    }
}
