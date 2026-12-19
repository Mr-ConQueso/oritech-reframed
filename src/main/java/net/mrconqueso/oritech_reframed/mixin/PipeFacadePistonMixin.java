package net.mrconqueso.oritech_reframed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.oritech_reframed.PipeFacade;
import net.mrconqueso.oritech_reframed.PipeFacadeBlockEntity;
import net.mrconqueso.oritech_reframed.PipeFacades;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import rearth.oritech.block.blocks.pipes.GenericPipeConnectionBlock;

@Mixin(PistonBaseBlock.class)
abstract class PipeFacadePistonMixin {
    @WrapOperation(method = "isPushable", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z"))
    private static boolean oritechReframed$keepBarePipesMovable(BlockState state, Operation<Boolean> original,
                                                         @Local(argsOnly = true) Level level,
                                                         @Local(argsOnly = true) BlockPos pos) {
        var pipe = PipeFacades.framedPipe(state);
        if (pipe != null && !(pipe instanceof GenericPipeConnectionBlock)
                && level.getBlockEntity(pos) instanceof PipeFacadeBlockEntity entity) {
            return PipeFacade.get(entity) != null;
        }
        return original.call(state);
    }
}
