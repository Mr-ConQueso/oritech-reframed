package net.mrconqueso.oritech_reframed;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(OritechReFramed.MODID)
public class OritechReFramed {
    public static final String MODID = "oritech_reframed";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OritechReFramed(IEventBus modEventBus) {
        PipeFacades.register(modEventBus);
    }
}
