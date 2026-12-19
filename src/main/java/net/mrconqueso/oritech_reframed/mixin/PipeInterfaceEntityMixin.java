package net.mrconqueso.oritech_reframed.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.oritech_reframed.PipeFacade;
import net.mrconqueso.oritech_reframed.PipeFacades;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import rearth.oritech.block.entity.pipes.GenericPipeInterfaceEntity;

@Mixin(value = GenericPipeInterfaceEntity.class, remap = false)
abstract class PipeInterfaceEntityMixin extends BlockEntity implements PipeFacade.Carrier {
    @Unique
    private @Nullable PipeFacade oritechReframed$facade;

    protected PipeInterfaceEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public @Nullable PipeFacade oritechReframed$getFacade() {
        return oritechReframed$facade;
    }

    @Override
    public void oritechReframed$setFacade(@Nullable PipeFacade facade) {
        oritechReframed$facade = facade;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        PipeFacade.save(this, tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (PipeFacades.framedPipe(getBlockState()) != null) {
            PipeFacade.load(this, tag, registries);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        if (PipeFacades.framedPipe(getBlockState()) == null) {
            return super.getUpdateTag(registries);
        }
        return PipeFacade.syncTag(this, registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return PipeFacades.framedPipe(getBlockState()) == null
                ? super.getUpdatePacket() : ClientboundBlockEntityDataPacket.create(this);
    }
}
