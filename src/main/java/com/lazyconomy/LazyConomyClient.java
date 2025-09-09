package com.lazyconomy;

import com.lazyconomy.block.ModBlocks;
import com.lazyconomy.client.ShopChestBlockEntityRenderer;
import com.lazyconomy.entity.ModEntities;
import com.lazyconomy.screen.ModScreenHandlers;
import com.lazyconomy.screen.ShopChestScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.entity.VillagerEntityRenderer;

public class LazyConomyClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Register our custom Banker entity to use the same renderer as regular villagers
		EntityRendererRegistry.register(ModEntities.BANKER_VILLAGER, VillagerEntityRenderer::new);
		
		// Register the shop chest screen
		HandledScreens.register(ModScreenHandlers.SHOP_CHEST_SCREEN_HANDLER, ShopChestScreen::new);
		
		// Register the shop chest block entity renderer
		BlockEntityRendererRegistry.register(ModBlocks.SHOP_CHEST_BLOCK_ENTITY, ShopChestBlockEntityRenderer::new);
		
		LazyConomy.LOGGER.info("LazyConomy client initialized!");
		LazyConomy.LOGGER.info("Registered Banker villager renderer");
		LazyConomy.LOGGER.info("Registered Shop Chest screen handler");
		LazyConomy.LOGGER.info("Registered Shop Chest block entity renderer");
	}
}
