package com.lazyconomy.screen;

import com.lazyconomy.LazyConomy;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;

public class ModScreenHandlers {
    
    public static final ScreenHandlerType<ShopChestScreenHandler> SHOP_CHEST_SCREEN_HANDLER = 
        Registry.register(Registries.SCREEN_HANDLER, LazyConomy.id("shop_chest"),
            new ScreenHandlerType<>((syncId, inventory) -> 
                new ShopChestScreenHandler(syncId, inventory), FeatureFlags.VANILLA_FEATURES));
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Registering LazyConomy screen handlers...");
    }
}
