package net.mrconqueso.oritech_reframed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.block.blocks.pipes.GenericPipeBlock;
import rearth.oritech.init.BlockContent;

import java.util.List;

public final class PipeFacades {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, OritechReFramed.MODID);
    static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeFacadeBlockEntity>> BLOCK_ENTITY =
            BLOCK_ENTITIES.register("pipe_facade", () -> BlockEntityType.Builder.of(PipeFacadeBlockEntity::new,
                    BlockContent.FRAMED_ITEM_PIPE, BlockContent.FRAMED_FLUID_PIPE,
                    BlockContent.FRAMED_ENERGY_PIPE, BlockContent.FRAMED_SUPERCONDUCTOR).build(null));

    private static final boolean CREATE_LOADED = ModList.get().isLoaded("create");
    private static final List<Property<?>> CYCLE_PROPERTIES = List.of(
            BlockStateProperties.FACING, BlockStateProperties.AXIS, BlockStateProperties.HORIZONTAL_AXIS,
            BlockStateProperties.LIT);

    private PipeFacades() {}

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.addAlias(ResourceLocation.fromNamespaceAndPath("eotf_space", "pipe_facade"), BLOCK_ENTITY.getId());
        BLOCK_ENTITIES.register(bus);
        if (!CREATE_LOADED) {
            NeoForge.EVENT_BUS.addListener(PipeFacades::allowEmptyHandRemoval);
        }
    }

    // Sneaking normally bypasses block use even if only the offhand holds an item.
    private static void allowEmptyHandRemoval(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getUseBlock() == TriState.DEFAULT && event.getHand() == InteractionHand.MAIN_HAND
                && player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && !player.getOffhandItem().isEmpty()
                && player.mayBuild() && framedPipe(event.getLevel().getBlockState(event.getPos())) != null
                && PipeFacade.get(event.getLevel().getBlockEntity(event.getPos())) != null) {
            event.setUseBlock(TriState.TRUE);
        }
    }

    public static @Nullable GenericPipeBlock framedPipe(BlockState state) {
        if (state.getBlock() instanceof GenericPipeBlock pipe
                && (pipe == BlockContent.FRAMED_ITEM_PIPE || pipe == BlockContent.FRAMED_ITEM_PIPE_CONNECTION
                || pipe == BlockContent.FRAMED_FLUID_PIPE || pipe == BlockContent.FRAMED_FLUID_PIPE_CONNECTION
                || pipe == BlockContent.FRAMED_ENERGY_PIPE || pipe == BlockContent.FRAMED_ENERGY_PIPE_CONNECTION
                || pipe == BlockContent.FRAMED_SUPERCONDUCTOR || pipe == BlockContent.FRAMED_SUPERCONDUCTOR_CONNECTION)) {
            return pipe;
        }
        return null;
    }

    public static boolean connected(BlockState state, Direction side) {
        return state.getBlock() instanceof GenericPipeBlock pipe
                && pipe.directionToPropertyValue(state, side) >= GenericPipeBlock.CONNECTION;
    }

    public static boolean canRender(BlockState material) {
        return material.getRenderShape() == RenderShape.MODEL && framedPipe(material) == null
                && (!CREATE_LOADED || !CreateCompat.isCopycat(material));
    }

    public static ItemInteractionResult use(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                             Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.mayBuild() || framedPipe(state) == null || level.getBlockState(pos) != state) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean remove = CREATE_LOADED ? CreateCompat.isWrench(stack)
                : hand == InteractionHand.MAIN_HAND && stack.isEmpty() && player.isShiftKeyDown();
        if (!remove && !(stack.getItem() instanceof BlockItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        BlockEntity entity = level.getBlockEntity(pos);
        if (!(entity instanceof PipeFacade.Carrier)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        PipeFacade facade = PipeFacade.get(entity);
        if (remove) {
            if (facade == null) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                update(entity, null, level);
                if (!player.isCreative()) {
                    player.getInventory().placeItemBackInInventory(facade.consumedItem().copy());
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1, 1);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockState material = CREATE_LOADED
                ? CreateCompat.acceptedMaterial(level, pos, stack, hit.getDirection())
                : standaloneMaterial((BlockItem) stack.getItem(), level, pos, hit.getDirection());
        if (material == null || !canRender(material)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (facade != null) {
            if (!facade.material().is(material.getBlock())) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            BlockState rotated = cycle(facade.material());
            if (rotated == facade.material()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                update(entity, new PipeFacade(rotated, facade.consumedItem()), level);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, .75f, .95f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            ItemStack consumed = player.isCreative() ? ItemStack.EMPTY : stack.copyWithCount(1);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            update(entity, new PipeFacade(material, consumed), level);
            level.playSound(null, pos, material.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1, .75f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static @Nullable BlockState standaloneMaterial(BlockItem item, Level level, BlockPos pos, Direction face) {
        BlockState material = item.getBlock().defaultBlockState();
        if (material.hasBlockEntity() || !Block.isShapeFullBlock(material.getShape(level, pos))
                || material.getCollisionShape(level, pos).isEmpty()) {
            return null;
        }
        Direction.Axis axis = face.getAxis();
        material = material.trySetValue(BlockStateProperties.FACING, face).trySetValue(BlockStateProperties.AXIS, axis);
        if (axis.isHorizontal()) {
            material = material.trySetValue(BlockStateProperties.HORIZONTAL_FACING, face)
                    .trySetValue(BlockStateProperties.HORIZONTAL_AXIS, axis);
        }
        return material;
    }

    private static BlockState cycle(BlockState material) {
        if (material.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Direction facing = material.getValue(BlockStateProperties.HORIZONTAL_FACING);
            return material.setValue(BlockStateProperties.HORIZONTAL_FACING, facing.getClockWise());
        }
        for (Property<?> property : CYCLE_PROPERTIES) {
            if (material.hasProperty(property)) {
                return material.cycle(property);
            }
        }
        return CREATE_LOADED ? CreateCompat.cycleLamp(material) : material;
    }

    private static void update(BlockEntity entity, @Nullable PipeFacade facade, Level level) {
        PipeFacade.set(entity, facade);
        BlockPos pos = entity.getBlockPos();
        BlockState state = level.getBlockState(pos);
        level.blockEntityChanged(pos);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }
}
