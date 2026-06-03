package com.moyan.mekae2infusion.registry;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import com.moyan.mekae2infusion.content.converter.InfusionConverterBlockEntity;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeDeferredRegister;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;

public final class ModMenuTypes {

    public static final ContainerTypeDeferredRegister REGISTER = new ContainerTypeDeferredRegister(MekAe2InfuserBridge.MOD_ID);

    public static final ContainerTypeRegistryObject<MekanismTileContainer<InfusionConverterBlockEntity>> INFUSION_CONVERTER =
          REGISTER.register(ModBlocks.INFUSION_CONVERTER, InfusionConverterBlockEntity.class);

    private ModMenuTypes() {
    }
}
