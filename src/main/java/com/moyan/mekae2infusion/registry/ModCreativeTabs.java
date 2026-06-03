package com.moyan.mekae2infusion.registry;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MekAe2InfuserBridge.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = REGISTER.register("main", () -> CreativeModeTab.builder()
          .title(Component.translatable("itemGroup." + MekAe2InfuserBridge.MOD_ID + ".main"))
          .icon(() -> new ItemStack(ModBlocks.INFUSION_CONVERTER.asItem()))
          .displayItems((parameters, output) -> output.accept(ModBlocks.INFUSION_CONVERTER.asItem()))
          .build());

    private ModCreativeTabs() {
    }
}
