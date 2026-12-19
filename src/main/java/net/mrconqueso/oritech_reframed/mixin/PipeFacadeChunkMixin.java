package net.mrconqueso.oritech_reframed.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.oritech_reframed.PipeFacade;
import net.mrconqueso.oritech_reframed.PipeFacades;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelChunk.class)
abstract class PipeFacadeChunkMixin {
    @Shadow public abstract Level getLevel();
    @Shadow public abstract BlockState getBlockState(BlockPos pos);
    @Shadow public abstract @Nullable BlockEntity getBlockEntity(BlockPos pos);

    @WrapOperation(method = "setBlockState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z", ordinal = 1))
    private boolean oritechReframed$skipReplacedPipeEntity(BlockState state, Operation<Boolean> original,
                                                     @Local(argsOnly = true) BlockPos pos) {
        // When placement next to a machine replaces a transport pipe, the inner placement owns the interface entity.
        return original.call(state)
                && (PipeFacades.framedPipe(state) == null || getBlockState(pos).is(state.getBlock()));
    }

    @WrapMethod(method = "setBlockState")
    private @Nullable BlockState oritechReframed$preserveFacade(BlockPos pos, BlockState state, boolean moving,
                                                         Operation<BlockState> original) {
        Level level = getLevel();
        if (level.isClientSide) {
            return original.call(pos, state, moving);
        }

        BlockState previous = getBlockState(pos);
        var pipe = PipeFacades.framedPipe(previous);
        if (previous.is(state.getBlock()) || pipe == null) {
            return original.call(pos, state, moving);
        }
        PipeFacade facade = PipeFacade.get(getBlockEntity(pos));
        BlockState result = original.call(pos, state, moving);
        if (facade != null) {
            BlockState current = getBlockState(pos);
            // Oritech replaces the block when switching between a transport pipe and a machine connection.
            if (current.is(pipe.getNormalBlock().getBlock()) || current.is(pipe.getConnectionBlock().getBlock())) {
                if (level.getBlockEntity(pos) instanceof PipeFacade.Carrier carrier) {
                    carrier.oritechReframed$setFacade(facade);
                    level.blockEntityChanged(pos);
                }
            } else if (!moving) {
                Block.popResource(level, pos, facade.consumedItem().copy());
            }
        }
        return result;
    }
}
