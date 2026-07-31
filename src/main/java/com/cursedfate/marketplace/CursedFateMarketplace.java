package com.cursedfate.marketplace;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.cursedfate.marketplace.gui.MarketplaceScreen;

@Mod("cursedfate_marketplace")
public class CursedFateMarketplace {
    
    public static final String MOD_ID = "cursedfate_marketplace";
    
    public CursedFateMarketplace() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onClientSetup);
    }
    
    private void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Open marketplace screen on client setup
            MarketplaceScreen.openMarketplace();
        });
    }
}
