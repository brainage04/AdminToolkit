package io.github.brainage04.brainageserverutils;

import io.github.brainage04.brainageserverutils.gametest.ServerUtilsGameTests;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public final class BrainageServerUtilsGameTest {
    @GameTest
    public void itemAndConsumptionRulesChangeRuntimeBehavior(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::itemAndConsumptionRulesChangeRuntimeBehavior);
    }

    @GameTest
    public void durabilityRulePreventsItemDamage(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::durabilityRulePreventsItemDamage);
    }

    @GameTest
    public void bucketRulePreservesSourceWithoutDuplicatingResults(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::bucketRulePreservesSourceWithoutDuplicatingResults);
    }

    @GameTest
    public void preservedAmmunitionCannotBePickedUp(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::preservedAmmunitionCannotBePickedUp);
    }

    @GameTest
    public void scoreboardTracksHealthDeathsAndPlayerKills(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::scoreboardTracksHealthDeathsAndPlayerKills);
    }

    @GameTest
    public void maxEnchantResolvesConflictsByPreference(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::maxEnchantResolvesConflictsByPreference);
    }

    @GameTest
    public void hungerAndCooldownRulesAffectPlayers(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::hungerAndCooldownRulesAffectPlayers);
    }

    @GameTest
    public void enchantingRulesWaiveLevelCostsAndCap(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::enchantingRulesWaiveLevelCostsAndCap);
    }

    @GameTest
    public void playerCommandsAffectTheirTargets(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::playerCommandsAffectTheirTargets);
    }

    @GameTest
    public void flightAndEnchantingAbilitiesFollowMenuAndGameMode(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::flightAndEnchantingAbilitiesFollowMenuAndGameMode);
    }

    @GameTest
    public void rankingsReloadAndRejectInvalidConfiguration(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::rankingsReloadAndRejectInvalidConfiguration);
    }

    @GameTest
    public void rankingsFromPreviousVersionLoad(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::rankingsFromPreviousVersionLoad);
    }

    @GameTest
    public void defaultRankingsKeepPreviousFormat(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::defaultRankingsKeepPreviousFormat);
    }

    @GameTest
    public void unreadableRankingsAreNotOverwritten(final GameTestHelper helper) {
        ServerUtilsGameTests.runIsolated(
                helper, ServerUtilsGameTests::unreadableRankingsAreNotOverwritten);
    }
}
