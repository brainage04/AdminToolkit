package io.github.brainage04.brainageserverutils.gamerule;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gamerules.GameRule;

public final class RuleChecks {
    private RuleChecks() {}

    public static boolean isEnabledFor(final Entity entity, final GameRule<Boolean> rule) {
        return entity.level() instanceof ServerLevel level && level.getGameRules().get(rule);
    }
}
