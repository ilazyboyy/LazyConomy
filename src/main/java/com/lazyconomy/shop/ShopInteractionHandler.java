package com.lazyconomy.shop;

import com.lazyconomy.item.ModItems;
import com.lazyconomy.item.ShopLicense;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Handles player interactions with chests for shop creation and usage
 */
public class ShopInteractionHandler {
    
    public static void register() {
        UseBlockCallback.EVENT.register(ShopInteractionHandler::onUseBlock);
    }
    
    private static ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        if (world.isClient) return ActionResult.PASS;
        
        BlockPos pos = hitResult.getBlockPos();
        BlockState state = world.getBlockState(pos);
        
        // Only handle chest interactions
        if (!state.isOf(Blocks.CHEST)) {
            return ActionResult.PASS;
        }
        
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        ItemStack heldItem = player.getStackInHand(hand);
        
        ShopManager shopManager = ShopManager.getInstance();
        Shop existingShop = shopManager.getShop(pos);
        
        // If holding a sign and sneaking, try to create a shop
        if (player.isSneaking() && (heldItem.getItem() == net.minecraft.item.Items.OAK_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.BIRCH_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.SPRUCE_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.JUNGLE_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.ACACIA_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.DARK_OAK_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.MANGROVE_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.CHERRY_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.BAMBOO_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.CRIMSON_SIGN ||
                                   heldItem.getItem() == net.minecraft.item.Items.WARPED_SIGN)) {
            
            // Check if player has a shop license in their inventory
            if (!hasValidShopLicense(serverPlayer)) {
                serverPlayer.sendMessage(Text.literal("You need a Shop License to create shops!")
                    .formatted(Formatting.RED), false);
                serverPlayer.sendMessage(Text.literal("Trade with a Librarian to obtain one.")
                    .formatted(Formatting.GRAY), false);
                return ActionResult.FAIL;
            }
            
            return handleShopCreation(serverPlayer, world, pos, heldItem, hitResult);
        }
        
        // If there's an existing shop, handle shop interaction
        if (existingShop != null) {
            // If player is sneaking, allow normal chest access
            if (player.isSneaking()) {
                return ActionResult.PASS; // Let vanilla handle chest opening
            }
            
            return handleShopInteraction(serverPlayer, existingShop);
        }
        
        return ActionResult.PASS;
    }
    
    private static ActionResult handleShopCreation(ServerPlayerEntity player, World world, BlockPos pos, ItemStack signStack, BlockHitResult hitResult) {
        ShopManager shopManager = ShopManager.getInstance();
        
        // Check if shop already exists
        if (shopManager.isShop(pos)) {
            player.sendMessage(Text.literal("This chest is already a shop!").formatted(Formatting.RED), false);
            return ActionResult.FAIL;
        }
        
        // Get the chest inventory
        ChestBlockEntity chestEntity = (ChestBlockEntity) world.getBlockEntity(pos);
        if (chestEntity == null) {
            player.sendMessage(Text.literal("Unable to access chest inventory!").formatted(Formatting.RED), false);
            return ActionResult.FAIL;
        }
        
        // Check if chest has items to sell
        ItemStack productStack = null;
        for (int i = 0; i < chestEntity.size(); i++) {
            ItemStack stack = chestEntity.getStack(i);
            if (!stack.isEmpty()) {
                productStack = stack.copy();
                break;
            }
        }
        
        if (productStack == null) {
            player.sendMessage(Text.literal("Put items in the chest first to create a shop!").formatted(Formatting.YELLOW), false);
            return ActionResult.FAIL;
        }
        
        // For now, create a simple buy-only shop with default pricing
        // TODO: Add sign-based configuration or GUI-based setup
        int defaultBuyPrice = getDefaultBuyPrice(productStack);
        
        Shop shop = new Shop(
            player.getUuid(),
            player.getName().getString(),
            pos,
            world,
            productStack,
            defaultBuyPrice,
            -1, // No sell price for now
            Shop.ShopType.NORMAL
        );
        
        shopManager.addShop(shop);
        
        // Place wall sign adjacent to the chest, attached to the clicked face
        // This creates the appearance of being "on" the chest without destroying it
        net.minecraft.util.math.Direction clickedSide = hitResult.getSide();
        
        // Default to front face for bottom/top clicks since we can't attach signs there properly
        if (clickedSide == net.minecraft.util.math.Direction.DOWN || clickedSide == net.minecraft.util.math.Direction.UP) {
            clickedSide = net.minecraft.util.math.Direction.NORTH; // Front face
        }
        
        // Place wall sign adjacent to the clicked face, facing outward from the chest
        BlockPos signPos = pos.offset(clickedSide);
        
        if (world.getBlockState(signPos).isAir()) {
            net.minecraft.block.Block signBlock = getWallSignForWoodType(signStack.getItem());
            net.minecraft.block.BlockState signState = signBlock.getDefaultState()
                .with(net.minecraft.block.WallSignBlock.FACING, clickedSide);
            
            world.setBlockState(signPos, signState);
            
            // Set sign text
            if (world.getBlockEntity(signPos) instanceof net.minecraft.block.entity.SignBlockEntity signEntity) {
                // Create the sign text messages array
                Text[] messages = new Text[]{
                    Text.literal("[SHOP]").formatted(Formatting.DARK_BLUE),
                    Text.literal(shop.getOwnerName()).formatted(Formatting.BLACK),
                    Text.literal(productStack.getName().getString()).formatted(Formatting.DARK_GREEN),
                    Text.literal(defaultBuyPrice + " coins").formatted(Formatting.GOLD)
                };
                
                // Create SignText with the messages
                net.minecraft.block.entity.SignText frontText = new net.minecraft.block.entity.SignText(messages, messages, net.minecraft.util.DyeColor.BLACK, false);
                signEntity.setText(frontText, true);
                signEntity.markDirty();
            }
        }
        
        // Consume the sign
        if (!player.getAbilities().creativeMode) {
            signStack.decrement(1);
        }
        
        player.sendMessage(Text.literal("Shop created successfully!").formatted(Formatting.GREEN), false);
        player.sendMessage(Text.literal("Selling: " + productStack.getName().getString() + " for " + defaultBuyPrice + " coins each")
            .formatted(Formatting.YELLOW), false);
        player.sendMessage(Text.literal("Right-click to manage your shop, or have others left-click to buy!")
            .formatted(Formatting.GRAY), false);
        
        return ActionResult.SUCCESS;
    }
    
    private static ActionResult handleShopInteraction(ServerPlayerEntity player, Shop shop) {
        // If player is the owner, show shop management info
        if (shop.getOwnerId().equals(player.getUuid())) {
            return handleOwnerInteraction(player, shop);
        } else {
            return handleCustomerInteraction(player, shop);
        }
    }
    
    private static ActionResult handleOwnerInteraction(ServerPlayerEntity player, Shop shop) {
        // Show shop status to owner
        player.sendMessage(Text.literal("=== Your Shop #" + shop.getId() + " ===").formatted(Formatting.GOLD), false);
        player.sendMessage(Text.literal("Product: " + shop.getProduct().getName().getString()).formatted(Formatting.YELLOW), false);
        player.sendMessage(Text.literal("Buy Price: " + (shop.getBuyPrice() > 0 ? shop.getBuyPrice() + " coins" : "Not for sale"))
            .formatted(Formatting.GREEN), false);
        
        int stock = shop.getStock();
        player.sendMessage(Text.literal("Stock: " + stock + " items").formatted(Formatting.AQUA), false);
        
        player.sendMessage(Text.literal(""), false);
        player.sendMessage(Text.literal("💡 Management Tips:").formatted(Formatting.YELLOW, Formatting.BOLD), false);
        player.sendMessage(Text.literal("• Sneak + right-click to access chest inventory").formatted(Formatting.GRAY), false);
        player.sendMessage(Text.literal("• Use /shop list to see all your shops").formatted(Formatting.GRAY), false);
        player.sendMessage(Text.literal("• Use /shop remove " + shop.getId() + " to delete this shop").formatted(Formatting.GRAY), false);
        
        return ActionResult.SUCCESS;
    }
    
    private static ActionResult handleCustomerInteraction(ServerPlayerEntity player, Shop shop) {
        if (shop.getBuyPrice() <= 0) {
            player.sendMessage(Text.literal("This shop is not selling items.").formatted(Formatting.RED), false);
            return ActionResult.FAIL;
        }
        
        // Show shop info first
        player.sendMessage(Text.literal("=== Shop #" + shop.getId() + " ===").formatted(Formatting.GOLD), false);
        player.sendMessage(Text.literal("Owner: " + shop.getOwnerName()).formatted(Formatting.YELLOW), false);
        player.sendMessage(Text.literal("Selling: " + shop.getProduct().getName().getString()).formatted(Formatting.AQUA), false);
        player.sendMessage(Text.literal("Price: " + shop.getBuyPrice() + " Ancient Coins each").formatted(Formatting.GREEN), false);
        player.sendMessage(Text.literal("Stock: " + shop.getStock() + " available").formatted(Formatting.WHITE), false);
        player.sendMessage(Text.literal(""), false);
        
        // Try to buy one item
        boolean success = shop.buy(player, 1);
        
        // Purchase completed (success/failure messages handled by shop.buy method)
        
        return success ? ActionResult.SUCCESS : ActionResult.FAIL;
    }
    
    /**
     * Get a reasonable default buy price for an item
     */
    private static int getDefaultBuyPrice(ItemStack stack) {
        // Default pricing logic - can be made more sophisticated
        if (stack.getItem() == net.minecraft.item.Items.DIAMOND) {
            return 10;
        } else if (stack.getItem() == net.minecraft.item.Items.NETHERITE_INGOT) {
            return 25;
        } else if (stack.getItem() == net.minecraft.item.Items.EMERALD) {
            return 5;
        } else if (stack.getItem() == net.minecraft.item.Items.GOLD_INGOT) {
            return 3;
        } else if (stack.getItem() == net.minecraft.item.Items.IRON_INGOT) {
            return 2;
        } else if (stack.getItem().toString().contains("enchanted") || stack.hasEnchantments()) {
            return 15; // Higher price for enchanted items
        } else {
            return 1; // Default 1 coin for most items
        }
    }
    
    /**
     * Get the appropriate wall sign block for a given sign item
     */
    private static net.minecraft.block.Block getWallSignForWoodType(net.minecraft.item.Item signItem) {
        if (signItem == net.minecraft.item.Items.OAK_SIGN) {
            return net.minecraft.block.Blocks.OAK_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.BIRCH_SIGN) {
            return net.minecraft.block.Blocks.BIRCH_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.SPRUCE_SIGN) {
            return net.minecraft.block.Blocks.SPRUCE_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.JUNGLE_SIGN) {
            return net.minecraft.block.Blocks.JUNGLE_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.ACACIA_SIGN) {
            return net.minecraft.block.Blocks.ACACIA_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.DARK_OAK_SIGN) {
            return net.minecraft.block.Blocks.DARK_OAK_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.MANGROVE_SIGN) {
            return net.minecraft.block.Blocks.MANGROVE_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.CHERRY_SIGN) {
            return net.minecraft.block.Blocks.CHERRY_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.BAMBOO_SIGN) {
            return net.minecraft.block.Blocks.BAMBOO_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.CRIMSON_SIGN) {
            return net.minecraft.block.Blocks.CRIMSON_WALL_SIGN;
        } else if (signItem == net.minecraft.item.Items.WARPED_SIGN) {
            return net.minecraft.block.Blocks.WARPED_WALL_SIGN;
        } else {
            return net.minecraft.block.Blocks.OAK_WALL_SIGN; // Default fallback
        }
    }
    
    /**
     * Get the appropriate standing sign block for a given sign item
     */
    private static net.minecraft.block.Block getStandingSignForWoodType(net.minecraft.item.Item signItem) {
        if (signItem == net.minecraft.item.Items.OAK_SIGN) {
            return net.minecraft.block.Blocks.OAK_SIGN;
        } else if (signItem == net.minecraft.item.Items.BIRCH_SIGN) {
            return net.minecraft.block.Blocks.BIRCH_SIGN;
        } else if (signItem == net.minecraft.item.Items.SPRUCE_SIGN) {
            return net.minecraft.block.Blocks.SPRUCE_SIGN;
        } else if (signItem == net.minecraft.item.Items.JUNGLE_SIGN) {
            return net.minecraft.block.Blocks.JUNGLE_SIGN;
        } else if (signItem == net.minecraft.item.Items.ACACIA_SIGN) {
            return net.minecraft.block.Blocks.ACACIA_SIGN;
        } else if (signItem == net.minecraft.item.Items.DARK_OAK_SIGN) {
            return net.minecraft.block.Blocks.DARK_OAK_SIGN;
        } else if (signItem == net.minecraft.item.Items.MANGROVE_SIGN) {
            return net.minecraft.block.Blocks.MANGROVE_SIGN;
        } else if (signItem == net.minecraft.item.Items.CHERRY_SIGN) {
            return net.minecraft.block.Blocks.CHERRY_SIGN;
        } else if (signItem == net.minecraft.item.Items.BAMBOO_SIGN) {
            return net.minecraft.block.Blocks.BAMBOO_SIGN;
        } else if (signItem == net.minecraft.item.Items.CRIMSON_SIGN) {
            return net.minecraft.block.Blocks.CRIMSON_SIGN;
        } else if (signItem == net.minecraft.item.Items.WARPED_SIGN) {
            return net.minecraft.block.Blocks.WARPED_SIGN;
        } else {
            return net.minecraft.block.Blocks.OAK_SIGN; // Default fallback
        }
    }
    
    /**
     * Check if player has a valid shop license and hasn't exceeded their shop limit
     */
    private static boolean hasValidShopLicense(ServerPlayerEntity player) {
        // Find the highest tier license in player's inventory
        int highestTier = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.getItem() instanceof ShopLicense) {
                int tier = ShopLicense.getTier(stack);
                if (tier > highestTier) {
                    highestTier = tier;
                }
            }
        }
        
        // No license found
        if (highestTier == 0) {
            return false;
        }
        
        // Check if player has exceeded their shop limit
        ShopManager shopManager = ShopManager.getInstance();
        int currentShops = shopManager.getPlayerShopCount(player.getUuid());
        int maxShops = ShopLicense.getShopLimit(highestTier);
        
        if (currentShops >= maxShops) {
            player.sendMessage(Text.literal("Shop limit reached! You have " + currentShops + "/" + maxShops + " shops.")
                .formatted(Formatting.RED), false);
            player.sendMessage(Text.literal("Upgrade your Shop License from a Librarian to create more shops.")
                .formatted(Formatting.GRAY), false);
            return false;
        }
        
        return true;
    }
}
