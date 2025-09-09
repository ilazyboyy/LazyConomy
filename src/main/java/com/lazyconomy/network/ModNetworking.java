package com.lazyconomy.network;

import com.lazyconomy.LazyConomy;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ModNetworking {
    
    public static void initialize() {
        // Register packet types
        PayloadTypeRegistry.playC2S().register(SetPricePacket.ID, SetPricePacket.CODEC);
        
        // Register packet handlers
        ServerPlayNetworking.registerGlobalReceiver(SetPricePacket.ID, (packet, context) -> {
            context.player().getServer().execute(() -> {
                packet.handle(context.player());
            });
        });
        
        LazyConomy.LOGGER.info("Registered LazyConomy network packets");
    }
}
