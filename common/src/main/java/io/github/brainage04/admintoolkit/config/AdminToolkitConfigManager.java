package io.github.brainage04.admintoolkit.config;

import static net.minecraft.commands.Commands.literal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.brainagelib.command.ConfigCommand;
import io.github.brainage04.brainagelib.feedback.AnswerRows;
import io.github.brainage04.brainagelib.storage.ConfigFile;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public final class AdminToolkitConfigManager {
    public static final String FILE_NAME = "admintoolkit.json";
    private static final Gson GSON =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .registerTypeAdapter(
                            AdminToolkitConfig.class,
                            (JsonSerializer<AdminToolkitConfig>)
                                    (config, type, context) -> config.toJson())
                    .registerTypeAdapter(
                            AdminToolkitConfig.class,
                            (JsonDeserializer<AdminToolkitConfig>)
                                    (json, type, context) -> AdminToolkitConfig.fromJson(json))
                    .create();
    private static ConfigFile<AdminToolkitConfig> file;

    private AdminToolkitConfigManager() {}

    public static void initialize(final Path configDirectory) {
        file =
                ConfigFile.builder(
                                configDirectory.resolve(FILE_NAME),
                                GSON,
                                AdminToolkitConfig.class,
                                AdminToolkitConfig.createDefault())
                        .decoder(AdminToolkitConfig::fromJson)
                        .description("AdminToolkit configuration")
                        .logger(AdminToolkit.LOGGER)
                        .build();
        file.loadOrCreate();
    }

    public static AdminToolkitConfig config() {
        return file.value();
    }

    /// Sets every toggle to its vanilla value, or every one to the other, and returns whether that
    /// was saved.
    public static boolean setAllVanilla(final boolean vanilla) {
        for (EnumToggle toggle : EnumToggle.values()) {
            config().set(toggle, toggle.vanilla() == vanilla);
        }
        return file.save();
    }

    /// The library's `config` commands, plus one that shows the rankings.
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        final ConfigCommand command =
                ConfigCommand.create(
                        AdminToolkit.FEEDBACK, AdminToolkit.MOD_ID, AdminToolkit.class, file);
        for (EnumToggle toggle : EnumToggle.values()) {
            command.toggle(toggle.key(), toggle::enabled, enabled -> config().set(toggle, enabled));
        }
        return command.node()
                .then(
                        literal(AdminToolkitConfig.RANKINGS_KEY)
                                .executes(context -> showRankings(context.getSource())));
    }

    private static int showRankings(final CommandSourceStack source) {
        final HolderLookup.RegistryLookup<Enchantment> enchantments =
                source.getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        final AnswerRows rows =
                AnswerRows.create()
                        .heading(
                                Component.empty()
                                        .append(
                                                AdminToolkit.name(
                                                        "config.admintoolkit."
                                                                + AdminToolkitConfig.RANKINGS_KEY))
                                        .append(":"));
        for (List<Identifier> ranking : config().rankings()) {
            rows.entry(
                    ComponentUtils.formatList(
                            ranking,
                            Component.literal(" > "),
                            id -> enchantmentName(enchantments, id)));
        }
        return AdminToolkit.FEEDBACK.rows(source, rows);
    }

    private static Component enchantmentName(
            final HolderLookup.RegistryLookup<Enchantment> enchantments, final Identifier id) {
        return enchantments
                .get(ResourceKey.create(Registries.ENCHANTMENT, id))
                .map(enchantment -> enchantment.value().description())
                // The file may list an enchantment that this server does not have.
                .orElseGet(() -> Component.literal(id.toString()));
    }
}
