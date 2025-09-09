package com.lazyconomy.event;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.villager.ModVillagers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

public class VillagerTradeEvents {
    
    public static void initialize() {
        // Hook into player interaction with entities to catch villager trades
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (entity instanceof VillagerEntity villager && hand == Hand.MAIN_HAND) {
                // Log all villager interactions
                if (world instanceof ServerWorld serverWorld) {
                    LazyConomy.LOGGER.info("Player {} interacting with villager - Profession: {}", 
                        player.getName().getString(), villager.getVillagerData().getProfession());
                    LazyConomy.LOGGER.info("Villager Level: {}, Experience: {}", 
                        villager.getVillagerData().getLevel(), villager.getExperience());
                    LazyConomy.LOGGER.info("Villager has {} trades available", villager.getOffers().size());
                    
                    // Check if this is our Banker villager
                    if (villager.getVillagerData().getProfession() == ModVillagers.BANKER) {
                        LazyConomy.LOGGER.info("✅ Banker villager confirmed!");
                        
                        // If no trades, force refresh them
                        if (villager.getOffers().isEmpty()) {
                            LazyConomy.LOGGER.info("🔧 No trades found, forcing refresh...");
                            villager.reinitializeBrain(serverWorld);
                            LazyConomy.LOGGER.info("🔧 After refresh: {} trades", villager.getOffers().size());
                            
                            // Force a manual trade assignment if still empty
                            if (villager.getOffers().isEmpty()) {
                                LazyConomy.LOGGER.info("🔧 Still no trades after refresh - this indicates a deeper issue");
                            }
                        } else {
                            LazyConomy.LOGGER.info("✅ Banker has {} working trades!", villager.getOffers().size());
                        }
                    } else {
                        LazyConomy.LOGGER.info("❌ This is not a Banker villager");
                    }
                }
            }
            return ActionResult.PASS;
        });
    }
}
