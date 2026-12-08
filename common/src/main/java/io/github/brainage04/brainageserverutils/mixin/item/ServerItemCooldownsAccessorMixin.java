package io.github.brainage04.brainageserverutils.mixin.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ServerItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerItemCooldowns.class)
public interface ServerItemCooldownsAccessorMixin {
    @Accessor("player")
    ServerPlayer getPlayer();
}
