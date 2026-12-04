package com.moyan.mekae2infusion.registry;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import com.moyan.mekae2infusion.content.converter.InfusionConverterBlockEntity;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tile.base.TileEntityMekanism;

public final class ModBlockEntityTypes {

    public static final TileEntityTypeDeferredRegister REGISTER = new TileEntityTypeDeferredRegister(MekAe2InfuserBridge.MOD_ID);

    public static final TileEntityTypeRegistryObject<InfusionConverterBlockEntity> INFUSION_CONVERTER =
          // The two-argument register overload is absent in Mekanism 10.4.7.42.
          REGISTER.<InfusionConverterBlockEntity>builder(ModBlocks.INFUSION_CONVERTER, InfusionConverterBlockEntity::new)
                .clientTicker(TileEntityMekanism::tickClient)
                .serverTicker(TileEntityMekanism::tickServer)
                .build();

    private ModBlockEntityTypes() {
    }
}
