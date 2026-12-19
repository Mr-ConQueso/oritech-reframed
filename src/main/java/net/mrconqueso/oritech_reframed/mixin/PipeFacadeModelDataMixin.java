package net.mrconqueso.oritech_reframed.mixin;

import com.simibubi.create.content.decoration.copycat.CopycatModel;
import net.mrconqueso.oritech_reframed.PipeFacade;
import net.mrconqueso.oritech_reframed.PipeFacadeBlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import rearth.oritech.block.entity.pipes.GenericPipeInterfaceEntity;

@Mixin(value = {PipeFacadeBlockEntity.class, GenericPipeInterfaceEntity.class}, remap = false)
abstract class PipeFacadeModelDataMixin implements PipeFacade.Carrier {
    public ModelData getModelData() {
        PipeFacade facade = oritechReframed$getFacade();
        return facade == null ? ModelData.EMPTY
                : ModelData.builder().with(CopycatModel.MATERIAL_PROPERTY, facade.material()).build();
    }
}
