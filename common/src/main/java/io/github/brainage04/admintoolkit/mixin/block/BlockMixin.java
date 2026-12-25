package io.github.brainage04.admintoolkit.mixin.block;

import io.github.brainage04.admintoolkit.command.setup.SetupScoreboardCommand;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "playerDestroy", at = @At("HEAD"))
    private void playerDestroy$countDiamondOre(
            final ServerLevel level,
            final ServerPlayer player,
            final BlockPos pos,
            final BlockState state,
            final @Nullable BlockEntity blockEntity,
            final ItemStack destroyedWith,
            final CallbackInfo ci) {
        if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
            SetupScoreboardCommand.countDiamondOre(player, destroyedWith);
        }
    }
}
