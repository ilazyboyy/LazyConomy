package com.lazyconomy.loot;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.item.ModItems;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.util.Identifier;

public class CoinLootModifier {
    
    // Structure loot table IDs - these are the chests where coins can spawn
    private static final Identifier[] STRUCTURE_CHESTS = {
        // High-tier structures (slightly better chances)
        Identifier.of("minecraft", "chests/ancient_city"),
        Identifier.of("minecraft", "chests/ancient_city_ice_box"),
        Identifier.of("minecraft", "chests/bastion_treasure"),
        Identifier.of("minecraft", "chests/end_city_treasure"),
        
        // Mid-tier structures
        Identifier.of("minecraft", "chests/stronghold_library"),
        Identifier.of("minecraft", "chests/stronghold_corridor"),
        Identifier.of("minecraft", "chests/desert_pyramid"),
        Identifier.of("minecraft", "chests/jungle_temple"),
        Identifier.of("minecraft", "chests/woodland_mansion"),
        
        // Lower-tier but common structures (very rare chance)
        Identifier.of("minecraft", "chests/simple_dungeon"),
        Identifier.of("minecraft", "chests/abandoned_mineshaft"),
        Identifier.of("minecraft", "chests/buried_treasure"),
        
        // Ocean structures
        Identifier.of("minecraft", "chests/shipwreck_treasure"),
        Identifier.of("minecraft", "chests/underwater_ruin_big"),
        
        // Trial chambers (1.21)
        Identifier.of("minecraft", "chests/trial_chambers/reward"),
        Identifier.of("minecraft", "chests/trial_chambers/reward_rare"),
        Identifier.of("minecraft", "chests/trial_chambers/reward_unique")
    };
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Registering Ancient Coin loot table modifications...");
        
        LootTableEvents.MODIFY.register((key, tableBuilder, source) -> {
            Identifier lootTableId = key.getValue();
            
            // Check if this loot table is one of our target structure chests
            for (Identifier targetId : STRUCTURE_CHESTS) {
                if (lootTableId.equals(targetId)) {
                    addCoinLoot(tableBuilder, lootTableId);
                    break;
                }
            }
        });
    }
    
    private static void addCoinLoot(net.minecraft.loot.LootTable.Builder tableBuilder, Identifier lootTableId) {
        // Different rarity tiers for different structure types
        int weight = getCoinWeight(lootTableId);
        int minCoins = getCoinMinAmount(lootTableId);
        int maxCoins = getCoinMaxAmount(lootTableId);
        
        LazyConomy.LOGGER.debug("Adding coins to {} with weight={}, amount={}-{}", 
            lootTableId, weight, minCoins, maxCoins);
        
        // Create a loot pool for Ancient Coins
        LootPool coinPool = LootPool.builder()
            .with(ItemEntry.builder(ModItems.ANCIENT_COIN)
                .weight(weight)
                .apply(SetCountLootFunction.builder(
                    UniformLootNumberProvider.create(minCoins, maxCoins))))
            .rolls(UniformLootNumberProvider.create(1.0f, 1.0f)) // Always try once per chest
            .build();
        
        tableBuilder.pool(coinPool);
    }
    
    private static int getCoinWeight(Identifier lootTableId) {
        String path = lootTableId.getPath();
        
        // High-tier structures: 15% chance
        if (path.contains("ancient_city") || path.contains("bastion_treasure") || path.contains("end_city")) {
            return 15;
        }
        // Mid-tier structures: 8% chance  
        else if (path.contains("stronghold") || path.contains("desert_pyramid") || 
                 path.contains("jungle_temple") || path.contains("woodland_mansion")) {
            return 8;
        }
        // Trial chambers: 12% chance
        else if (path.contains("trial_chambers")) {
            return 12;
        }
        // Low-tier but common: 3% chance
        else {
            return 3;
        }
    }
    
    private static int getCoinMinAmount(Identifier lootTableId) {
        String path = lootTableId.getPath();
        
        // High-tier: 2-4 coins
        if (path.contains("ancient_city") || path.contains("bastion_treasure") || path.contains("end_city")) {
            return 2;
        }
        // Everything else: 1-2 coins
        else {
            return 1;
        }
    }
    
    private static int getCoinMaxAmount(Identifier lootTableId) {
        String path = lootTableId.getPath();
        
        // High-tier: 2-4 coins
        if (path.contains("ancient_city") || path.contains("bastion_treasure") || path.contains("end_city")) {
            return 4;
        }
        // Mid-tier: 1-3 coins
        else if (path.contains("stronghold") || path.contains("desert_pyramid") || 
                 path.contains("jungle_temple") || path.contains("trial_chambers")) {
            return 3;
        }
        // Low-tier: 1-2 coins
        else {
            return 2;
        }
    }
}
