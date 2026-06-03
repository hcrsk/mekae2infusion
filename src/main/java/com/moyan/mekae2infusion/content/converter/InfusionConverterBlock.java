package com.moyan.mekae2infusion.content.converter;

import mekanism.common.block.prefab.BlockTile.BlockTileModel;
import mekanism.common.content.blocktype.BlockTypeTile;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class InfusionConverterBlock extends BlockTileModel<InfusionConverterBlockEntity, BlockTypeTile<InfusionConverterBlockEntity>> {

    public InfusionConverterBlock(BlockTypeTile<InfusionConverterBlockEntity> type, BlockBehaviour.Properties properties) {
        super(type, properties);
    }
}
