package net.mrconqueso.oritech_reframed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import rearth.oritech.init.BlockContent;

@GameTestHolder(OritechReFramed.MODID)
@PrefixGameTestTemplate(false)
public final class PipeFacadeGameTests {
    private PipeFacadeGameTests() {}

    @GameTest(template = "empty_test")
    public static void facadeSurvivesPipeConnectionChanges(GameTestHelper helper) {
        BlockPos pipe = new BlockPos(2, 1, 2);
        BlockPos barrel = pipe.east();
        var level = helper.getLevel();
        BlockPos absolutePipe = helper.absolutePos(pipe);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var logs = new ItemStack(Items.OAK_LOG, 3);

        helper.setBlock(pipe, BlockContent.FRAMED_ITEM_PIPE);
        player.setItemInHand(InteractionHand.MAIN_HAND, logs);
        helper.useBlock(pipe, player);
        helper.assertValueEqual(logs.getCount(), 2, "Applying the facade consumes one block");
        var facade = PipeFacade.get(level.getBlockEntity(absolutePipe));
        helper.assertTrue(facade != null && facade.material().is(Blocks.OAK_LOG), "The framed pipe has an oak facade");
        helper.assertValueEqual(facade.material().getValue(BlockStateProperties.AXIS), Direction.Axis.Z,
                "The facade uses the clicked face to orient the log");

        helper.useBlock(pipe, player);
        helper.assertValueEqual(logs.getCount(), 2, "Cycling the facade preserves the held block");
        var rotated = PipeFacade.get(level.getBlockEntity(absolutePipe));
        helper.assertTrue(rotated != null && rotated.material() != facade.material(), "The facade orientation cycles");

        helper.setBlock(barrel, Blocks.BARREL);
        helper.assertBlockPresent(BlockContent.FRAMED_ITEM_PIPE_CONNECTION, pipe);
        helper.assertTrue(PipeFacades.connected(level.getBlockState(absolutePipe), Direction.EAST),
                "The painted pipe connects to the barrel");
        assertSavedFacade(helper, absolutePipe, rotated);

        helper.setBlock(barrel, Blocks.AIR);
        helper.assertBlockPresent(BlockContent.FRAMED_ITEM_PIPE, pipe);
        assertSavedFacade(helper, absolutePipe, rotated);

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(pipe, player);
        helper.assertTrue(PipeFacade.get(level.getBlockEntity(absolutePipe)) != null, "An empty hand alone leaves the facade in place");

        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        helper.useBlock(pipe, player);
        helper.assertTrue(PipeFacade.get(level.getBlockEntity(absolutePipe)) != null, "Sneaking with a stick leaves the facade in place");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
        boolean create = ModList.get().isLoaded("create");
        if (!create) {
            var hit = new BlockHitResult(Vec3.atCenterOf(absolutePipe), Direction.NORTH, absolutePipe, false);
            var click = CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, absolutePipe, hit);
            helper.assertValueEqual(click.getUseBlock(), TriState.TRUE, "An offhand torch does not block removal");
        }
        helper.useBlock(pipe, player);
        if (create) {
            helper.assertTrue(PipeFacade.get(level.getBlockEntity(absolutePipe)) != null, "Create requires the wrench");
            player.setShiftKeyDown(false);
            var wrench = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "wrench"));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wrench));
            helper.useBlock(pipe, player);
        }
        helper.assertTrue(PipeFacade.get(level.getBlockEntity(absolutePipe)) == null, "The facade is removed");
        helper.assertValueEqual(player.getInventory().countItem(Items.OAK_LOG), 1, "Removal returns the consumed log");

        helper.setBlock(pipe, Blocks.AIR);
        helper.setBlock(barrel, Blocks.BARREL);
        helper.setBlock(pipe, BlockContent.FRAMED_ITEM_PIPE);
        helper.assertBlockPresent(BlockContent.FRAMED_ITEM_PIPE_CONNECTION, pipe);
        helper.assertTrue(level.getChunkAt(absolutePipe).getBlockEntity(absolutePipe) instanceof PipeFacade.Carrier,
                "Placing a pipe against the barrel keeps its interface entity");
        helper.succeed();
    }

    @GameTest(template = "empty_test")
    public static void facadeDropsOnlyForFramedPipes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE, 2));
        helper.setBlock(pos, BlockContent.ITEM_PIPE);
        var level = helper.getLevel();
        BlockPos absolute = helper.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.NORTH, absolute, false);
        var result = level.getBlockState(absolute).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertFalse(result.consumesAction(), "An ordinary pipe leaves block placement to the held item");

        helper.setBlock(pos, BlockContent.FRAMED_ITEM_PIPE);
        helper.assertTrue(PistonBaseBlock.isPushable(level.getBlockState(absolute), level, absolute,
                Direction.EAST, false, Direction.EAST), "A bare framed pipe remains pushable");
        helper.useBlock(pos, player);
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "The framed variant takes one block");
        helper.assertFalse(PistonBaseBlock.isPushable(level.getBlockState(absolute), level, absolute,
                Direction.EAST, false, Direction.EAST), "A facade stays with its pipe when a piston tries to push it");
        level.destroyBlock(absolute, true);
        helper.succeedWhen(() -> helper.assertItemEntityCountIs(Items.STONE, pos, 1.5, 1));
    }

    @GameTest(template = "empty_test")
    public static void facadesLoadFromEotfSpaceSaves(GameTestHelper helper) {
        BlockPos pipe = new BlockPos(2, 1, 2);
        BlockPos absolute = helper.absolutePos(pipe);
        var level = helper.getLevel();
        var registries = level.registryAccess();
        String oldKey = "eotf_space:pipe_facade";
        String newKey = "oritech_reframed:pipe_facade";
        var material = Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        var item = new ItemStack(Items.OAK_LOG);
        var legacyData = new CompoundTag();
        legacyData.put("Material", NbtUtils.writeBlockState(material));
        legacyData.put("Item", item.save(registries));

        helper.setBlock(pipe, BlockContent.FRAMED_ITEM_PIPE);
        for (boolean connected : new boolean[]{false, true}) {
            if (connected) {
                helper.setBlock(pipe.east(), Blocks.BARREL);
                helper.assertBlockPresent(BlockContent.FRAMED_ITEM_PIPE_CONNECTION, pipe);
            }
            var oldTag = level.getBlockEntity(absolute).saveWithFullMetadata(registries);
            if (!connected) {
                oldTag.putString("id", oldKey);
            }
            oldTag.put(oldKey, legacyData.copy());
            var loaded = BlockEntity.loadStatic(absolute, level.getBlockState(absolute), oldTag, registries);
            var facade = PipeFacade.get(loaded);
            helper.assertTrue(facade != null && facade.material() == material
                    && ItemStack.matches(facade.consumedItem(), item), "The old save retains its material and consumed item");
            var saved = loaded.saveWithFullMetadata(registries);
            helper.assertTrue(saved.contains(newKey) && !saved.contains(oldKey), "Saving writes the new facade key");
            if (!connected) {
                helper.assertValueEqual(saved.getString("id"), newKey, "Saving writes the new block entity ID");
            }
        }
        helper.succeed();
    }

    private static void assertSavedFacade(GameTestHelper helper, BlockPos pos, PipeFacade expected) {
        var level = helper.getLevel();
        var entity = level.getBlockEntity(pos);
        var facade = PipeFacade.get(entity);
        helper.assertTrue(facade != null && facade.material() == expected.material(), "The pipe swap preserves its facade");
        var registries = level.registryAccess();
        var loaded = BlockEntity.loadStatic(pos, level.getBlockState(pos), entity.saveWithFullMetadata(registries), registries);
        var savedFacade = PipeFacade.get(loaded);
        helper.assertTrue(savedFacade != null && savedFacade.material() == expected.material()
                && ItemStack.matches(savedFacade.consumedItem(), expected.consumedItem()), "The facade survives saving and loading");
    }
}
