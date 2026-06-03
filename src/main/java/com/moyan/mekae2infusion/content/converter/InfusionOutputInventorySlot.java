package com.moyan.mekae2infusion.content.converter;

import java.util.function.Predicate;
import java.util.function.Supplier;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.chemical.infuse.IInfusionHandler;
import mekanism.api.chemical.infuse.IInfusionTank;
import mekanism.api.chemical.infuse.InfuseType;
import mekanism.api.chemical.infuse.InfusionStack;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class InfusionOutputInventorySlot extends ChemicalInventorySlot<InfuseType, InfusionStack> {

    public static InfusionOutputInventorySlot drain(IInfusionTank infusionTank, @Nullable IContentsListener listener, int x, int y) {
        Predicate<ItemStack> insertPredicate = getDrainInsertPredicate(infusionTank, InfusionOutputInventorySlot::getCapability);
        return new InfusionOutputInventorySlot(infusionTank, () -> null, insertPredicate.negate(), insertPredicate,
              stack -> getCapability(stack) != null, listener, x, y);
    }

    private InfusionOutputInventorySlot(IInfusionTank chemicalTank, Supplier<Level> worldSupplier, Predicate<ItemStack> canExtract,
          Predicate<ItemStack> canInsert, Predicate<ItemStack> validator, @Nullable IContentsListener listener, int x, int y) {
        super(chemicalTank, worldSupplier, canExtract, canInsert, validator, listener, x, y);
    }

    public static IInfusionHandler getCapability(ItemStack stack) {
        return ChemicalInventorySlot.getCapability(stack, mekanism.common.capabilities.Capabilities.INFUSION_HANDLER);
    }

    @Override
    protected IChemicalHandler<InfuseType, InfusionStack> getCapability() {
        return getCapability(current);
    }
}
