package net.mrconqueso.oritech_reframed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.oritech_reframed.OritechReFramed;
import net.mrconqueso.oritech_reframed.PipeFacades;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.data.ModelProperty;

@EventBusSubscriber(modid = OritechReFramed.MODID, value = Dist.CLIENT)
public final class PipeFacadeModels {
    public static final ModelProperty<BlockState> MATERIAL = new ModelProperty<>();

    private PipeFacadeModels() {}

    @SubscribeEvent
    public static void wrapModels(ModelEvent.ModifyBakingResult event) {
        event.getModels().replaceAll((id, model) -> {
            if (id.id().getNamespace().equals("oritech") && !id.variant().equals("inventory")
                    && PipeFacades.framedPipe(BuiltInRegistries.BLOCK.get(id.id()).defaultBlockState()) != null) {
                return new FramedPipeModel(model);
            }
            return model;
        });
    }

    @SubscribeEvent
    public static void registerColors(RegisterColorHandlersEvent.Block event) {
        Block[] framedPipes = BuiltInRegistries.BLOCK.stream()
                .filter(block -> PipeFacades.framedPipe(block.defaultBlockState()) != null)
                .toArray(Block[]::new);
        event.register((state, world, pos, tint) -> {
            if (world == null || pos == null) {
                return -1;
            }
            var material = world.getModelData(pos).get(MATERIAL);
            return material == null ? -1 : Minecraft.getInstance().getBlockColors().getColor(material, world, pos, tint);
        }, framedPipes);
    }
}
