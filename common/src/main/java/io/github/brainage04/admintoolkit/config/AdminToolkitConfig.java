package io.github.brainage04.admintoolkit.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.github.brainage04.brainagelib.storage.ConfigFile;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;

/// The document in `admintoolkit.json`. A setting the file leaves out has its default.
public final class AdminToolkitConfig {
    public static final String RANKINGS_KEY = "enchantment_rankings";
    public static final List<List<Identifier>> DEFAULT_RANKINGS =
            List.of(
                    ranking(
                            "sharpness",
                            "density",
                            "breach",
                            "smite",
                            "bane_of_arthropods",
                            "impaling"),
                    ranking(
                            "protection",
                            "blast_protection",
                            "fire_protection",
                            "projectile_protection"),
                    ranking("infinity", "mending"),
                    ranking("fortune", "silk_touch"),
                    ranking("multishot", "piercing"),
                    ranking("depth_strider", "frost_walker"),
                    ranking("loyalty", "channeling", "riptide"));

    // One bit per toggle: the mixins read it every tick.
    private volatile int toggles;
    private final List<List<Identifier>> rankings;

    private AdminToolkitConfig(final int toggles, final List<List<Identifier>> rankings) {
        this.toggles = toggles;
        this.rankings = rankings;
    }

    static AdminToolkitConfig createDefault() {
        int toggles = 0;
        for (EnumToggle toggle : EnumToggle.values()) {
            if (toggle.vanilla()) {
                toggles |= toggle.bit();
            }
        }
        return new AdminToolkitConfig(toggles, DEFAULT_RANKINGS);
    }

    public boolean enabled(final EnumToggle toggle) {
        return (this.toggles & toggle.bit()) != 0;
    }

    /// Each ranking lists enchantment IDs from most to least preferred.
    public List<List<Identifier>> rankings() {
        return this.rankings;
    }

    public synchronized void set(final EnumToggle toggle, final boolean enabled) {
        this.toggles = enabled ? this.toggles | toggle.bit() : this.toggles & ~toggle.bit();
    }

    static AdminToolkitConfig fromJson(final JsonElement document) {
        int toggles = 0;
        for (EnumToggle toggle : EnumToggle.values()) {
            if (ConfigFile.readBoolean(document, toggle.key(), toggle.vanilla())) {
                toggles |= toggle.bit();
            }
        }
        final JsonElement rankings = document.getAsJsonObject().get(RANKINGS_KEY);
        return new AdminToolkitConfig(
                toggles, rankings == null ? DEFAULT_RANKINGS : readRankings(rankings));
    }

    JsonObject toJson() {
        final JsonObject object = new JsonObject();
        for (EnumToggle toggle : EnumToggle.values()) {
            object.addProperty(toggle.key(), this.enabled(toggle));
        }
        final JsonArray rankingsJson = new JsonArray();
        for (List<Identifier> ranking : this.rankings) {
            final JsonArray entries = new JsonArray();
            ranking.forEach(id -> entries.add(id.toString()));
            rankingsJson.add(entries);
        }
        object.add(RANKINGS_KEY, rankingsJson);
        return object;
    }

    private static List<List<Identifier>> readRankings(final JsonElement json) {
        if (!(json instanceof JsonArray rankingsJson)) {
            throw new JsonParseException(RANKINGS_KEY + " must be an array");
        }
        final List<List<Identifier>> rankings = new ArrayList<>();
        final Set<Identifier> seen = new HashSet<>();
        for (JsonElement rankingJson : rankingsJson) {
            if (!(rankingJson instanceof JsonArray entries)) {
                throw new JsonParseException("each ranking must be an array of enchantment IDs");
            }
            final List<Identifier> ranking = new ArrayList<>();
            for (JsonElement entry : entries) {
                final Identifier id =
                        entry.isJsonPrimitive() && entry.getAsJsonPrimitive().isString()
                                ? Identifier.tryParse(entry.getAsString())
                                : null;
                if (id == null) {
                    throw new JsonParseException("contains an invalid enchantment ID: " + entry);
                }
                if (!seen.add(id)) {
                    throw new JsonParseException("lists " + id + " in more than one place");
                }
                ranking.add(id);
            }
            rankings.add(List.copyOf(ranking));
        }
        return List.copyOf(rankings);
    }

    private static List<Identifier> ranking(final String... enchantments) {
        return Stream.of(enchantments).map(Identifier::withDefaultNamespace).toList();
    }
}
