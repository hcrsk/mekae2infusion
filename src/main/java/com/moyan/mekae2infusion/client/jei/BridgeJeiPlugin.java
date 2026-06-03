package com.moyan.mekae2infusion.client.jei;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import com.moyan.mekae2infusion.registry.ModBlocks;
import mekanism.client.jei.MekanismJEI;
import mekanism.client.jei.MekanismJEIRecipeType;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class BridgeJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(MekAe2InfuserBridge.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registry) {
        RecipeType<?> recipeType = MekanismJEI.recipeType(MekanismJEIRecipeType.INFUSION_CONVERSION);
        registry.addRecipeCatalyst(ModBlocks.INFUSION_CONVERTER.asItem().getDefaultInstance(), recipeType);
    }
}
