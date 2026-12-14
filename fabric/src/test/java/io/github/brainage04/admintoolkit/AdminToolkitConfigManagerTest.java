package io.github.brainage04.admintoolkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.config.EnchantmentRankings;
import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AdminToolkitConfigManagerTest {
    private static final String RANKINGS_SMITE_FIRST =
            "\"enchantment_rankings\":[[\"minecraft:smite\",\"minecraft:sharpness\"]]";
    private static final List<String> INVALID_DOCUMENTS =
            List.of(
                    "{",
                    "null",
                    "{}",
                    "[]",
                    "{\"enchantment_rankings\":[true]}",
                    "{\"enchantment_rankings\":[[false]]}",
                    "{\"enchantment_rankings\":[[\"not an id\"]]}",
                    "{\"enchantment_rankings\":[[\"minecraft:smite\"],[\"minecraft:smite\"]]}",
                    "{\"enchantment_rankings\":[[\"minecraft:smite\",\"minecraft:smite\"]]}",
                    "{" + RANKINGS_SMITE_FIRST + ",\"instant_consume\":\"yes\"}",
                    "{" + RANKINGS_SMITE_FIRST + ",\"free_enchanting\":1}");

    @TempDir Path directory;

    private Path file() {
        return this.directory.resolve(AdminToolkitConfigManager.FILE_NAME);
    }

    @Test
    void missingFileIsCreatedWithEveryKeyAndDefaultsOff() throws IOException {
        assertTrue(AdminToolkitConfigManager.initialize(this.directory));

        final JsonObject document =
                JsonParser.parseString(Files.readString(this.file())).getAsJsonObject();
        final Set<String> expected =
                Arrays.stream(EnumConfigToggle.values())
                        .map(EnumConfigToggle::key)
                        .collect(Collectors.toSet());
        expected.add("enchantment_rankings");
        assertEquals(expected, document.keySet());
        for (EnumConfigToggle toggle : EnumConfigToggle.values()) {
            assertFalse(document.get(toggle.key()).getAsBoolean(), toggle.key());
            assertFalse(AdminToolkitConfigManager.isEnabled(toggle), toggle.key());
        }
        assertEquals(EnchantmentRankings.defaults(), EnchantmentRankings.current());
    }

    @Test
    void savedChangesSurviveARestartWithoutTouchingOtherSettings() {
        AdminToolkitConfigManager.initialize(this.directory);
        assertTrue(AdminToolkitConfigManager.set(EnumConfigToggle.FREE_ENCHANTING, true));
        assertTrue(AdminToolkitConfigManager.set(EnumConfigToggle.DISABLE_HUNGER, true));
        assertTrue(AdminToolkitConfigManager.set(EnumConfigToggle.DISABLE_HUNGER, false));

        AdminToolkitConfigManager.initialize(this.directory);
        for (EnumConfigToggle toggle : EnumConfigToggle.values()) {
            assertEquals(
                    toggle == EnumConfigToggle.FREE_ENCHANTING,
                    AdminToolkitConfigManager.isEnabled(toggle),
                    toggle.key());
        }
        assertEquals(EnchantmentRankings.defaults(), EnchantmentRankings.current());
    }

    @Test
    void setAllTurnsEveryToggleOnAndOffInOneSave() {
        AdminToolkitConfigManager.initialize(this.directory);
        assertTrue(AdminToolkitConfigManager.setAll(true));
        AdminToolkitConfigManager.initialize(this.directory);
        assertTrue(
                Arrays.stream(EnumConfigToggle.values())
                        .allMatch(AdminToolkitConfigManager::isEnabled));
        assertTrue(AdminToolkitConfigManager.setAll(false));
        AdminToolkitConfigManager.initialize(this.directory);
        assertTrue(
                Arrays.stream(EnumConfigToggle.values())
                        .noneMatch(AdminToolkitConfigManager::isEnabled));
    }

    @Test
    void fileWithOnlyRankingsLoadsWithTogglesOff() throws IOException {
        Files.writeString(this.file(), "{" + RANKINGS_SMITE_FIRST + "}");

        assertTrue(AdminToolkitConfigManager.initialize(this.directory));

        assertEquals(
                List.of(List.of("minecraft:smite", "minecraft:sharpness")),
                AdminToolkitConfigManager.config().enchantmentRankings());
        assertFalse(AdminToolkitConfigManager.isEnabled(EnumConfigToggle.DISABLE_DURABILITY));
    }

    @Test
    void invalidDocumentsAreRejectedAtStartAndNeverOverwritten() throws IOException {
        for (String invalid : INVALID_DOCUMENTS) {
            Files.writeString(this.file(), invalid);

            assertFalse(AdminToolkitConfigManager.initialize(this.directory), invalid);

            final String failure = AdminToolkitConfigManager.loadFailure();
            assertTrue(
                    failure != null && failure.startsWith(AdminToolkitConfigManager.FILE_NAME),
                    invalid);

            assertEquals(EnchantmentRankings.defaults(), EnchantmentRankings.current(), invalid);
            assertFalse(
                    AdminToolkitConfigManager.set(EnumConfigToggle.INSTANT_CONSUME, true), invalid);
            assertTrue(
                    AdminToolkitConfigManager.isEnabled(EnumConfigToggle.INSTANT_CONSUME), invalid);
            assertEquals(invalid, Files.readString(this.file()));
        }
    }

    @Test
    void goodReloadClearsTheLoadFailure() throws IOException {
        Files.writeString(this.file(), "{");
        AdminToolkitConfigManager.initialize(this.directory);
        assertTrue(AdminToolkitConfigManager.loadFailure() != null);

        Files.writeString(this.file(), "{" + RANKINGS_SMITE_FIRST + "}");

        assertTrue(AdminToolkitConfigManager.reload());
        assertEquals(null, AdminToolkitConfigManager.loadFailure());
        assertTrue(AdminToolkitConfigManager.set(EnumConfigToggle.INSTANT_CONSUME, true));
    }

    @Test
    void reloadAppliesAnEditedFile() throws IOException {
        AdminToolkitConfigManager.initialize(this.directory);

        Files.writeString(this.file(), "{" + RANKINGS_SMITE_FIRST + ",\"disable_hunger\":true}");

        assertTrue(AdminToolkitConfigManager.reload());
        assertTrue(AdminToolkitConfigManager.isEnabled(EnumConfigToggle.DISABLE_HUNGER));
        assertEquals(
                List.of(List.of("minecraft:smite", "minecraft:sharpness")),
                AdminToolkitConfigManager.config().enchantmentRankings());
    }

    @Test
    void rejectedReloadKeepsEveryValueInEffect() throws IOException {
        AdminToolkitConfigManager.initialize(this.directory);
        Files.writeString(this.file(), "{" + RANKINGS_SMITE_FIRST + ",\"disable_hunger\":true}");
        assertTrue(AdminToolkitConfigManager.reload());

        for (String invalid : INVALID_DOCUMENTS) {
            Files.writeString(this.file(), invalid);

            assertFalse(AdminToolkitConfigManager.reload(), invalid);
            assertTrue(AdminToolkitConfigManager.loadFailure() != null, invalid);

            assertTrue(
                    AdminToolkitConfigManager.isEnabled(EnumConfigToggle.DISABLE_HUNGER), invalid);
            assertEquals(
                    List.of(List.of("minecraft:smite", "minecraft:sharpness")),
                    AdminToolkitConfigManager.config().enchantmentRankings(),
                    invalid);
            assertEquals(invalid, Files.readString(this.file()));
        }
    }

    @Test
    void deletedFileIsRecreatedWithDefaultsOnReload() throws IOException {
        AdminToolkitConfigManager.initialize(this.directory);
        AdminToolkitConfigManager.set(EnumConfigToggle.FREE_ENCHANTING, true);
        Files.delete(this.file());

        assertTrue(AdminToolkitConfigManager.reload());

        assertEquals(null, AdminToolkitConfigManager.loadFailure());
        assertTrue(Files.exists(this.file()));
        assertFalse(AdminToolkitConfigManager.isEnabled(EnumConfigToggle.FREE_ENCHANTING));
        assertEquals(EnchantmentRankings.defaults(), EnchantmentRankings.current());
    }

    @Test
    void failedSaveKeepsTheChangeForTheSession() throws IOException {
        AdminToolkitConfigManager.initialize(this.directory);
        Files.createDirectory(this.directory.resolve(AdminToolkitConfigManager.FILE_NAME + ".tmp"));
        Files.writeString(
                this.directory.resolve(AdminToolkitConfigManager.FILE_NAME + ".tmp/occupied"),
                "block replacement");

        assertFalse(AdminToolkitConfigManager.set(EnumConfigToggle.DISABLE_DURABILITY, true));

        assertTrue(AdminToolkitConfigManager.isEnabled(EnumConfigToggle.DISABLE_DURABILITY));
        assertFalse(
                JsonParser.parseString(Files.readString(this.file()))
                        .getAsJsonObject()
                        .get("disable_durability")
                        .getAsBoolean());
    }
}
