package net.mrconqueso.oritech_reframed.mixin;

import com.simibubi.create.content.decoration.copycat.CopycatModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.oritech_reframed.PipeFacades;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import rearth.oritech.block.blocks.pipes.GenericPipeBlock;

@Mixin(value = GenericPipeBlock.class, remap = false)
abstract class PipeFacadeAppearanceMixin {
    public BlockState getAppearance(BlockState state, BlockAndTintGetter world, BlockPos pos, Direction side,
                                    @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
        if (PipeFacades.framedPipe(state) != null && !PipeFacades.connected(state, side)) {
            BlockState material = world.getModelData(pos).get(CopycatModel.MATERIAL_PROPERTY);
            if (material != null) {
                return material;
            }
        }
        return state;
    }
}
