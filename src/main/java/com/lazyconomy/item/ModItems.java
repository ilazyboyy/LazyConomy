package com.lazyconomy.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.villager.ModVillagers;
import com.lazyconomy.entity.ModEntities;

public class ModItems {
    
    // The main currency item - will be initialized in the initialize() method
    public static Item ANCIENT_COIN;
    
    // Shop license - required to create shops
    public static Item SHOP_LICENSE;
    
    // Spawn eggs
    public static Item BANKER_SPAWN_EGG;
    
    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, LazyConomy.id(name), item);
    }
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Registering LazyConomy items...");
        
        // Register the Ancient Coin with special properties
        ANCIENT_COIN = Registry.register(
            Registries.ITEM, 
            LazyConomy.id("ancient_coin"), 
            new AncientCoin(new Item.Settings().maxCount(64))
        );
        
        // Register Shop License
        SHOP_LICENSE = Registry.register(
            Registries.ITEM,
            LazyConomy.id("shop_license"),
            new ShopLicense(new Item.Settings().maxCount(1))
        );
        
        // Register Banker spawn egg - spawns our custom Banker entity directly!
        BANKER_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            LazyConomy.id("banker_spawn_egg"),
            new SpawnEggItem(ModEntities.BANKER_VILLAGER, 0x8B4513, 0xFFD700, new Item.Settings())
        );
        
        // Creative tab registration is handled in ModCreativeTab.java
    }
}
