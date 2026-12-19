package net.mrconqueso.oritech_reframed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PipeFacadeBlockEntity extends BlockEntity implements PipeFacade.Carrier {
    private @Nullable PipeFacade facade;

    public PipeFacadeBlockEntity(BlockPos pos, BlockState state) {
        super(PipeFacades.BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public @Nullable PipeFacade oritechReframed$getFacade() {
        return facade;
    }

    @Override
    public void oritechReframed$setFacade(@Nullable PipeFacade facade) {
        this.facade = facade;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        PipeFacade.save(this, tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        PipeFacade.load(this, tag, registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return PipeFacade.syncTag(this, registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
