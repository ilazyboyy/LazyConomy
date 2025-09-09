package com.lazyconomy.loot;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.item.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.random.Random;

/**
 * Handles Ancient Coin drops from special mobs (Ender Dragon, Warden)
 */
public class MobLootHandler {
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Initializing mob loot handler for Ancient Coins...");
        
        // Listen for entity deaths
        ServerLivingEntityEvents.AFTER_DEATH.register(MobLootHandler::onEntityDeath);
    }
    
    private static void onEntityDeath(LivingEntity entity, net.minecraft.entity.damage.DamageSource damageSource) {
        // Only process if killed by a player
        if (!(damageSource.getAttacker() instanceof ServerPlayerEntity player)) {
            return;
        }
        
        // Handle Ender Dragon death
        if (entity instanceof EnderDragonEntity) {
            handleEnderDragonDeath(player, entity);
        }
        // Handle Warden death  
        else if (entity instanceof WardenEntity) {
            handleWardenDeath(player, entity);
        }
    }
    
    /**
     * Handle Ender Dragon death - guaranteed Ancient Coin drop
     */
    private static void handleEnderDragonDeath(ServerPlayerEntity player, LivingEntity dragon) {
        Random random = player.getWorld().getRandom();
        
        // Guaranteed 15-25 Ancient Coins for Ender Dragon
        int coinAmount = 15 + random.nextInt(11); // 15-25 coins
        
        ItemStack coinDrop = new ItemStack(ModItems.ANCIENT_COIN, coinAmount);
        
        // Drop at dragon's location
        dragon.dropStack(coinDrop);
        
        // Send message to all players in the End
        player.getServerWorld().getPlayers().forEach(p -> {
            if (p.getWorld().getRegistryKey().equals(player.getWorld().getRegistryKey())) {
                p.sendMessage(Text.literal("The Ender Dragon's defeat has yielded " + coinAmount + " Ancient Coins!")
                    .formatted(Formatting.GOLD, Formatting.BOLD), false);
            }
        });
        
        LazyConomy.LOGGER.info("Ender Dragon killed by {}, dropped {} Ancient Coins", 
            player.getName().getString(), coinAmount);
    }
    
    /**
     * Handle Warden death - low chance Ancient Coin drop (grindable but rare)
     */
    private static void handleWardenDeath(ServerPlayerEntity player, LivingEntity warden) {
        Random random = player.getWorld().getRandom();
        
        // 15% chance to drop Ancient Coins from Warden
        if (random.nextFloat() < 0.15f) {
            // 3-8 Ancient Coins if it drops
            int coinAmount = 3 + random.nextInt(6); // 3-8 coins
            
            ItemStack coinDrop = new ItemStack(ModItems.ANCIENT_COIN, coinAmount);
            
            // Drop at warden's location
            warden.dropStack(coinDrop);
            
            // Send message to player
            player.sendMessage(Text.literal("The Warden's ancient power has materialized into " + coinAmount + " Ancient Coins!")
                .formatted(Formatting.DARK_AQUA, Formatting.BOLD), false);
            
            LazyConomy.LOGGER.info("Warden killed by {}, dropped {} Ancient Coins (15% chance)", 
                player.getName().getString(), coinAmount);
        } else {
            // 85% chance - no coins
            LazyConomy.LOGGER.debug("Warden killed by {}, no Ancient Coins dropped (85% chance)", 
                player.getName().getString());
        }
    }
}
