package com.lazyconomy;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lazyconomy.item.ModItems;
import com.lazyconomy.item.ModCreativeTab;
import com.lazyconomy.block.ModBlocks;
import com.lazyconomy.command.LazyConomyCommand;
import com.lazyconomy.entity.ModEntities;
import com.lazyconomy.loot.CoinLootModifier;
import com.lazyconomy.network.ModNetworking;
import com.lazyconomy.screen.ModScreenHandlers;
import com.lazyconomy.loot.MobLootHandler;
import com.lazyconomy.shop.ShopBlockBreakHandler;
import com.lazyconomy.shop.ShopCommands;
import com.lazyconomy.shop.ShopInteractionHandler;
import com.lazyconomy.shop.ShopManager;
import com.lazyconomy.shop.ShopServerEvents;
import com.lazyconomy.world.DeepDarkTraderSpawning;
import com.lazyconomy.event.TraderProtectionEvents;
import com.lazyconomy.villager.ModVillagers;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.util.Identifier;

public class LazyConomy implements ModInitializer {
	public static final String MOD_ID = "lazyconomy";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("LazyConomy is initializing - Time to build an economy!");
		
		// Initialize mod items
		ModItems.initialize();
		
		// Initialize mod blocks
		ModBlocks.initialize();
		
		// Initialize mod entities
		ModEntities.registerModEntities();
		
		// Initialize creative tab
		ModCreativeTab.initialize();
		
		// Initialize screen handlers
		ModScreenHandlers.initialize();
		
		// Initialize loot table modifications
		CoinLootModifier.initialize();
		
		// Initialize villager professions
		ModVillagers.initialize();
		
		// Initialize networking
		ModNetworking.initialize();
		
	// Register commands
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LazyConomyCommand.register(dispatcher);
			ShopCommands.register(dispatcher, registryAccess, environment);
		});
		
		// Register shop system
		ShopInteractionHandler.register();
		ShopServerEvents.register();
		ShopBlockBreakHandler.register();
		
		// Register world generation and mob loot
		DeepDarkTraderSpawning.initialize();
		TraderProtectionEvents.initialize();
		MobLootHandler.initialize();
		
		// Get the ShopManager instance ready
		LOGGER.info("Shop System Initialized");
		LOGGER.info("World Generation and Mob Loot Initialized");
	}
	
	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
