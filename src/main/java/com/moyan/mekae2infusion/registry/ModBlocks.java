package com.moyan.mekae2infusion.registry;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import com.moyan.mekae2infusion.content.converter.InfusionConverterBlock;
import com.moyan.mekae2infusion.content.converter.InfusionConverterBlockEntity;
import mekanism.api.Upgrade;
import mekanism.common.block.attribute.AttributeStateFacing;
import mekanism.common.block.attribute.Attributes;
import mekanism.api.math.FloatingLong;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import java.util.Set;
import mekanism.common.item.block.machine.ItemBlockMachine;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {

    public static final BlockDeferredRegister REGISTER = new BlockDeferredRegister(MekAe2InfuserBridge.MOD_ID);

    public static final BlockTypeTile<InfusionConverterBlockEntity> INFUSION_CONVERTER_MACHINE = BlockTypeTile.BlockTileBuilder
          .createBlock(() -> ModBlockEntityTypes.INFUSION_CONVERTER, ModLang.DESCRIPTION_INFUSION_CONVERTER)
          .withGui(() -> ModMenuTypes.INFUSION_CONVERTER)
          .withEnergyConfig(() -> FloatingLong.createConst(40), () -> FloatingLong.createConst(20_000))
          .withSupportedUpgrades(Set.of(Upgrade.SPEED, Upgrade.ENERGY))
          .with(new AttributeStateFacing(), Attributes.ACTIVE_LIGHT, Attributes.INVENTORY, Attributes.SECURITY, Attributes.REDSTONE, Attributes.COMPARATOR)
          .build();

    public static final BlockRegistryObject<InfusionConverterBlock, ItemBlockMachine> INFUSION_CONVERTER = REGISTER.register("infusion_converter",
          () -> new InfusionConverterBlock(INFUSION_CONVERTER_MACHINE,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion().strength(4.0F, 6.0F)), ItemBlockMachine::new);

    private ModBlocks() {
    }
}
