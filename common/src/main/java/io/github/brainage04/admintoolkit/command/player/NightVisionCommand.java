package io.github.brainage04.admintoolkit.command.player;

import com.mojang.brigadier.CommandDispatcher;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.config.EnumToggle;
import io.github.brainage04.brainagelib.feedback.AnswerRows;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public enum NightVisionCommand {
    ;

    private static final String TAG = AdminToolkit.MOD_ID + ":night_vision";
    private static final Component NAME = MobEffects.NIGHT_VISION.value().getDisplayName();

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("nightvision")
                        .executes(
                                context -> {
                                    final CommandSourceStack source = context.getSource();
                                    final ServerPlayer player = source.getPlayerOrException();
                                    if (!EnumToggle.ALLOW_NIGHT_VISION.enabled()) {
                                        return AdminToolkit.FEEDBACK.failure(
                                                source,
                                                "Night Vision is turned off on this server.");
                                    }
                                    if (player.removeTag(TAG)) {
                                        player.removeEffect(MobEffects.NIGHT_VISION);
                                        AdminToolkit.FEEDBACK.success(
                                                source, AnswerRows.nowOnOff(NAME, false), false);
                                    } else {
                                        if (!player.addTag(TAG)) {
                                            return AdminToolkit.FEEDBACK.failure(
                                                    source,
                                                    "Cannot enable Night Vision: player tag limit reached.");
                                        }
                                        enable(player);
                                        AdminToolkit.FEEDBACK.success(
                                                source, AnswerRows.nowOnOff(NAME, true), false);
                                    }
                                    return 1;
                                }));
    }

    public static void maintain(final ServerPlayer player) {
        if (!player.entityTags().contains(TAG)) {
            return;
        }
        if (!EnumToggle.ALLOW_NIGHT_VISION.enabled()) {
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
