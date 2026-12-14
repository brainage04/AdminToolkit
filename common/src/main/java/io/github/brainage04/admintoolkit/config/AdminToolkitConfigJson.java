package io.github.brainage04.admintoolkit.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.Identifier;

/// Reads and writes `admintoolkit.json`. A document is rejected unless it is an object with an
/// `enchantment_rankings` array of unique, valid enchantment IDs and every toggle present is a
/// boolean. Toggles that are absent stay off.
final class AdminToolkitConfigJson
        implements JsonSerializer<AdminToolkitConfig>, JsonDeserializer<AdminToolkitConfig> {
    static final String RANKINGS_KEY = "enchantment_rankings";
    static final Gson GSON =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .disableHtmlEscaping()
                    .registerTypeAdapter(AdminToolkitConfig.class, new AdminToolkitConfigJson())
                    .create();

    private AdminToolkitConfigJson() {}

    static AdminToolkitConfig decode(final JsonElement document) {
        if (!(document instanceof JsonObject object)
                || !(object.get(RANKINGS_KEY) instanceof JsonArray rankingsJson)) {
            throw new JsonParseException(
                    "must be an object with an \"" + RANKINGS_KEY + "\" array");
        }

        final List<List<String>> rankings = new ArrayList<>();
        final Set<Identifier> seen = new HashSet<>();
        for (JsonElement rankingJson : rankingsJson) {
            if (!(rankingJson instanceof JsonArray entries)) {
                throw new JsonParseException("each ranking must be an array of enchantment IDs");
            }
            final List<String> ranking = new ArrayList<>();
            for (JsonElement entry : entries) {
                final String value =
                        entry.isJsonPrimitive() && entry.getAsJsonPrimitive().isString()
                                ? entry.getAsString()
                                : null;
                final Identifier id = value == null ? null : Identifier.tryParse(value);
                if (id == null) {
                    throw new JsonParseException("contains an invalid enchantment ID: " + entry);
                }
                if (!seen.add(id)) {
                    throw new JsonParseException("lists " + id + " in more than one place");
                }
                ranking.add(value);
            }
            rankings.add(List.copyOf(ranking));
        }

        int enabledToggles = 0;
        for (EnumConfigToggle toggle : EnumConfigToggle.values()) {
            final JsonElement value = object.get(toggle.key());
            if (value == null) {
                continue;
            }
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
                throw new JsonParseException("\"" + toggle.key() + "\" must be true or false");
            }
            if (value.getAsBoolean()) {
                enabledToggles |= toggle.bit();
            }
        }
        return new AdminToolkitConfig(enabledToggles, List.copyOf(rankings));
    }

    @Override
    public JsonElement serialize(
            final AdminToolkitConfig config,
            final Type type,
            final JsonSerializationContext context) {
        final JsonObject object = new JsonObject();
        final JsonArray rankings = new JsonArray();
        for (List<String> ranking : config.enchantmentRankings()) {
            final JsonArray entries = new JsonArray();
            ranking.forEach(entries::add);
            rankings.add(entries);
        }
        object.add(RANKINGS_KEY, rankings);
        for (EnumConfigToggle toggle : EnumConfigToggle.values()) {
            object.addProperty(toggle.key(), config.isEnabled(toggle));
        }
        return object;
    }

    @Override
    public AdminToolkitConfig deserialize(
            final JsonElement json, final Type type, final JsonDeserializationContext context) {
        return decode(json);
    }
}
