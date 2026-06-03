package com.moyan.mekae2infusion.common;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import com.moyan.mekae2infusion.registry.ModBlocks;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MekAe2InfuserBridge.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CommonRegistration {

    private CommonRegistration() {
    }

    @SubscribeEvent
    public static void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CreativeModeTabs.SEARCH) {
            event.accept(ModBlocks.INFUSION_CONVERTER.asItem());
        }
    }
}
