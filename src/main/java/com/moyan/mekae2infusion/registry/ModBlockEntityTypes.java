package com.moyan.mekae2infusion.registry;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import com.moyan.mekae2infusion.content.converter.InfusionConverterBlockEntity;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;

public final class ModBlockEntityTypes {

    public static final TileEntityTypeDeferredRegister REGISTER = new TileEntityTypeDeferredRegister(MekAe2InfuserBridge.MOD_ID);

    public static final TileEntityTypeRegistryObject<InfusionConverterBlockEntity> INFUSION_CONVERTER =
          REGISTER.register(ModBlocks.INFUSION_CONVERTER, InfusionConverterBlockEntity::new);

    private ModBlockEntityTypes() {
    }
}
