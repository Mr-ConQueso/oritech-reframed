package net.mrconqueso.oritech_reframed;

import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.redstone.RoseQuartzLampBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

// Only load this class when Create is present.
final class CreateCompat {
    private static final ResourceLocation COPYCAT_STEP = ResourceLocation.fromNamespaceAndPath("create", "copycat_step");
    private static final ResourceLocation COPYCAT_BASE = ResourceLocation.fromNamespaceAndPath("create", "copycat_base");

    private CreateCompat() {}

    static boolean isWrench(ItemStack stack) {
        return stack.getItem() instanceof WrenchItem;
    }

    static boolean isCopycat(BlockState material) {
        return material.getBlock() instanceof CopycatBlock
                || BuiltInRegistries.BLOCK.getKey(material.getBlock()).equals(COPYCAT_BASE);
    }

    static @Nullable BlockState acceptedMaterial(Level level, BlockPos pos, ItemStack stack, Direction face) {
        return BuiltInRegistries.BLOCK.get(COPYCAT_STEP) instanceof CopycatBlock copycat
                ? copycat.getAcceptedBlockState(level, pos, stack, face) : null;
    }

    static BlockState cycleLamp(BlockState material) {
        return material.hasProperty(RoseQuartzLampBlock.POWERING) ? material.cycle(RoseQuartzLampBlock.POWERING) : material;
    }
}
