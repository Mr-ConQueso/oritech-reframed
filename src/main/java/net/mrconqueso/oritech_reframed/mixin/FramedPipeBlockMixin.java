package net.mrconqueso.oritech_reframed.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.oritech_reframed.PipeFacadeBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import rearth.oritech.block.blocks.pipes.energy.EnergyPipeBlock;
import rearth.oritech.block.blocks.pipes.energy.SuperConductorBlock;
import rearth.oritech.block.blocks.pipes.fluid.FluidPipeBlock;
import rearth.oritech.block.blocks.pipes.item.ItemPipeBlock;

@Mixin(value = {
        ItemPipeBlock.FramedItemPipeBlock.class, FluidPipeBlock.FramedFluidPipeBlock.class,
        EnergyPipeBlock.FramedEnergyPipeBlock.class, SuperConductorBlock.FramedSuperConductorBlock.class
}, remap = false)
abstract class FramedPipeBlockMixin implements EntityBlock {
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PipeFacadeBlockEntity(pos, state);
    }
}
