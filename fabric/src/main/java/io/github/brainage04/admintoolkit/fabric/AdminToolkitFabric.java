package io.github.brainage04.admintoolkit.fabric;

import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.ModCommands;
import io.github.brainage04.admintoolkit.command.setup.SetupScoreboardCommand;
import io.github.brainage04.admintoolkit.gamerule.ModGameRules;
import io.github.brainage04.admintoolkit.platform.ILoaderPlatform;
import io.github.brainage04.admintoolkit.util.CurrentServer;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gamerules.GameRuleCategory;

public final class AdminToolkitFabric implements ModInitializer, ILoaderPlatform {
    @Override
    public void onInitialize() {
        AdminToolkit.initialize(this);
    }

    @Override
    public Path configDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void registerGameRules() {
        ModGameRules.initialize(
                name ->
                        GameRuleBuilder.forBoolean(false)
                                .category(GameRuleCategory.PLAYER)
                                .buildAndRegister(
                                        Identifier.fromNamespaceAndPath(
                                                AdminToolkit.MOD_ID, name)));
    }

    @Override
    public void registerCommands() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, buildContext, environment) ->
                        ModCommands.initialize(dispatcher, buildContext));
    }

    @Override
    public void registerServerLifecycle() {
        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) ->
                        SetupScoreboardCommand.initializeScores(handler.player));
        ServerLifecycleEvents.SERVER_STARTING.register(CurrentServer::onServerStarting);
        ServerLifecycleEvents.SERVER_STOPPED.register(CurrentServer::onServerStopped);
    }
}
