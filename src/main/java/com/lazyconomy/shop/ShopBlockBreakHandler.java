package com.lazyconomy.shop;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallSignBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Handles block breaking events to remove shops when signs or chests are broken while sneaking
 */
public class ShopBlockBreakHandler {
    
    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register(ShopBlockBreakHandler::onBlockBreak);
    }
    
    private static boolean onBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state, net.minecraft.block.entity.BlockEntity blockEntity) {
        if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) {
            return true; // Allow break on client side and for non-server players
        }
        
        // Only handle if player is sneaking (shift-breaking)
        if (!player.isSneaking()) {
            return true; // Allow normal breaking
        }
        
        ShopManager shopManager = ShopManager.getInstance();
        Block block = state.getBlock();
        
        // Check if breaking a chest that has a shop
        if (block == Blocks.CHEST) {
            Shop shop = shopManager.getShop(pos);
            if (shop != null) {
                // Check if player owns the shop or is admin
                if (shop.getOwnerId().equals(player.getUuid()) || serverPlayer.hasPermissionLevel(2)) {
                    // Remove the shop
                    shopManager.removeShop(shop);
                    serverPlayer.sendMessage(Text.literal("Shop #" + shop.getId() + " removed!")
                        .formatted(Formatting.GREEN), false);
                    return true; // Allow chest to be broken
                } else {
                    // Not the owner, deny breaking
                    serverPlayer.sendMessage(Text.literal("You don't own this shop!")
                        .formatted(Formatting.RED), false);
                    return false; // Prevent breaking
                }
            }
        }
        
        // Check if breaking a wall sign that belongs to a shop
        if (block instanceof WallSignBlock) {
            // Check all adjacent positions for shop chests
            for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.values()) {
                if (direction == net.minecraft.util.math.Direction.UP || direction == net.minecraft.util.math.Direction.DOWN) {
                    continue; // Skip up/down as wall signs don't attach there
                }
                
                BlockPos chestPos = pos.offset(direction);
                Shop shop = shopManager.getShop(chestPos);
                
                if (shop != null) {
                    // Check if player owns the shop or is admin
                    if (shop.getOwnerId().equals(player.getUuid()) || serverPlayer.hasPermissionLevel(2)) {
                        // Remove the shop
                        shopManager.removeShop(shop);
                        serverPlayer.sendMessage(Text.literal("Shop #" + shop.getId() + " removed!")
                            .formatted(Formatting.GREEN), false);
                        return true; // Allow sign to be broken
                    } else {
                        // Not the owner, deny breaking
                        serverPlayer.sendMessage(Text.literal("You don't own this shop!")
                            .formatted(Formatting.RED), false);
                        return false; // Prevent breaking
                    }
                }
            }
        }
        
        return true; // Allow breaking for non-shop blocks
    }
}
