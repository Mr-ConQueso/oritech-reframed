package net.mrconqueso.oritech_reframed;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record PipeFacade(BlockState material, ItemStack consumedItem) {
    private static final String KEY = OritechReFramed.MODID + ":pipe_facade";
    private static final String LEGACY_KEY = "eotf_space:pipe_facade";

    public interface Carrier {
        @Nullable PipeFacade oritechReframed$getFacade();
        void oritechReframed$setFacade(@Nullable PipeFacade facade);
    }

    public static @Nullable PipeFacade get(@Nullable BlockEntity entity) {
        return entity instanceof Carrier carrier ? carrier.oritechReframed$getFacade() : null;
    }

    public static void set(BlockEntity entity, @Nullable PipeFacade facade) {
        ((Carrier) entity).oritechReframed$setFacade(facade);
    }

    public static void load(BlockEntity entity, CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag data = tag.getCompound(tag.contains(KEY, Tag.TAG_COMPOUND) ? KEY : LEGACY_KEY);
        PipeFacade previous = get(entity);
        PipeFacade facade = null;
        if (data.contains("Material", Tag.TAG_COMPOUND)) {
            BlockState material = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), data.getCompound("Material"));
            if (PipeFacades.canRender(material)) {
                facade = new PipeFacade(material, ItemStack.parseOptional(registries, data.getCompound("Item")));
            }
        }
        set(entity, facade);
        if (entity.getLevel() != null && entity.getLevel().isClientSide
                && (previous == null ? facade != null : facade == null || previous.material() != facade.material())) {
            entity.requestModelDataUpdate();
            BlockState state = entity.getBlockState();
            entity.getLevel().sendBlockUpdated(entity.getBlockPos(), state, state, Block.UPDATE_KNOWN_SHAPE);
        }
    }

    public static void save(BlockEntity entity, CompoundTag tag, HolderLookup.Provider registries) {
        PipeFacade facade = get(entity);
        if (facade == null) {
            return;
        }
        CompoundTag data = new CompoundTag();
        data.put("Material", NbtUtils.writeBlockState(facade.material()));
        data.put("Item", facade.consumedItem().saveOptional(registries));
        tag.put(KEY, data);
    }

    public static CompoundTag syncTag(BlockEntity entity, HolderLookup.Provider registries) {
        CompoundTag tag = entity.saveCustomOnly(registries);
        // An empty facade compound tells the client to clear the material.
        if (!tag.contains(KEY)) {
            tag.put(KEY, new CompoundTag());
        }
        return tag;
    }
}
