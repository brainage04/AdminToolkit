package io.github.brainage04.admintoolkit.command.player;

import com.mojang.brigadier.CommandDispatcher;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.gamerule.ModGameRules;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public enum NightVisionCommand {
    ;

    private static final String TAG = AdminToolkit.MOD_ID + ":night_vision";

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("nightvision")
                        .executes(
                                context -> {
                                    final CommandSourceStack source = context.getSource();
                                    final ServerPlayer player = source.getPlayerOrException();
                                    if (!player.level()
                                            .getGameRules()
                                            .get(ModGameRules.allowNightVision)) {
                                        source.sendFailure(
                                                Component.literal(
                                                        "Night Vision is disabled on this server."));
                                        return 0;
                                    }
                                    if (player.removeTag(TAG)) {
                                        player.removeEffect(MobEffects.NIGHT_VISION);
                                        source.sendSuccess(
                                                () ->
                                                        Component.literal("Night vision disabled.")
                                                                .withStyle(ChatFormatting.RED),
                                                false);
                                    } else {
                                        if (!player.addTag(TAG)) {
                                            source.sendFailure(
                                                    Component.literal(
                                                            "Cannot enable Night Vision: player tag limit reached."));
                                            return 0;
                                        }
                                        enable(player);
                                        source.sendSuccess(
                                                () ->
                                                        Component.literal("Night vision enabled.")
                                                                .withStyle(ChatFormatting.GREEN),
                                                false);
                                    }
                                    return 1;
                                }));
    }

    public static void maintain(final ServerPlayer player) {
        if (!player.entityTags().contains(TAG)) {
            return;
        }
        if (!player.level().getGameRules().get(ModGameRules.allowNightVision)) {
            player.removeTag(TAG);
            player.removeEffect(MobEffects.NIGHT_VISION);
        } else if (!player.hasEffect(MobEffects.NIGHT_VISION)) {
            enable(player);
        }
    }

    private static void enable(final ServerPlayer player) {
        player.addEffect(
                new MobEffectInstance(
                        MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION));
    }
}
