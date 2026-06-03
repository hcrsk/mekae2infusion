package com.moyan.mekae2infusion.client;

import com.moyan.mekae2infusion.MekAe2InfuserBridge;
import com.moyan.mekae2infusion.client.screen.InfusionConverterScreen;
import com.moyan.mekae2infusion.registry.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = MekAe2InfuserBridge.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientRegistration {

    private ClientRegistration() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenuTypes.INFUSION_CONVERTER.get(), InfusionConverterScreen::new));
    }
}
