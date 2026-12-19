package net.mrconqueso.oritech_reframed.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.oritech_reframed.PipeFacades;
import net.mrconqueso.oritech_reframed.client.PipeFacadeModels;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import rearth.oritech.block.blocks.pipes.GenericPipeBlock;

@Mixin(value = GenericPipeBlock.class, remap = false)
abstract class PipeFacadeAppearanceMixin {
    public BlockState getAppearance(BlockState state, BlockAndTintGetter world, BlockPos pos, Direction side,
                                    @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
        if (PipeFacades.framedPipe(state) != null && !PipeFacades.connected(state, side)) {
            BlockState material = world.getModelData(pos).get(PipeFacadeModels.MATERIAL);
            if (material != null) {
                return material;
            }
        }
        return state;
    }
}
