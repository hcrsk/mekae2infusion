package com.moyan.mekae2infusion;

import com.moyan.mekae2infusion.registry.ModBlockEntityTypes;
import com.moyan.mekae2infusion.registry.ModBlocks;
import com.moyan.mekae2infusion.registry.ModCreativeTabs;
import com.moyan.mekae2infusion.registry.ModMenuTypes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MekAe2InfuserBridge.MOD_ID)
public class MekAe2InfuserBridge {

    public static final String MOD_ID = "mekae2infusion";

    public MekAe2InfuserBridge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.REGISTER.register(modBus);
        ModCreativeTabs.REGISTER.register(modBus);
        ModBlockEntityTypes.REGISTER.register(modBus);
        ModMenuTypes.REGISTER.register(modBus);
    }
}
