package com.lazyconomy.shop;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/**
 * Handles server lifecycle events for the shop system
 */
public class ShopServerEvents {
    
    public static void register() {
        // Initialize ShopManager when server starts
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            ShopManager.getInstance().initialize(server);
        });
        
        // Save shops and cleanup when server stops
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ShopManager.getInstance().shutdown();
        });
        
        // Save shops periodically when server is starting (world loading)
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            // Shop loading will happen when server is fully started
        });
    }
}
