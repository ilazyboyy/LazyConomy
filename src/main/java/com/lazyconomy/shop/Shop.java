package com.lazyconomy.shop;

import com.lazyconomy.item.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Represents a player shop at a specific chest location
 * Adapted from ShopChest plugin for Fabric
 */
public class Shop {
    
    public enum ShopType {
        NORMAL,  // Player shop
        ADMIN    // Admin shop (infinite stock)
    }
    
    private UUID ownerId;
    private String ownerName;
    private BlockPos location;
    private World world;
    private ItemStack product;      // What item is being sold
    private int buyPrice;          // Price to buy FROM the shop (in Ancient Coins)
    private int sellPrice;         // Price to sell TO the shop (in Ancient Coins)  
    private ShopType shopType;
    private int id;                // Unique shop ID
    
    public Shop(UUID ownerId, String ownerName, BlockPos location, World world, 
                ItemStack product, int buyPrice, int sellPrice, ShopType shopType) {
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.location = location;
        this.world = world;
        this.product = product;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.shopType = shopType;
        this.id = -1; // Will be set when saved
    }
    
    // Getters
    public UUID getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }
    public BlockPos getLocation() { return location; }
    public World getWorld() { return world; }
    public ItemStack getProduct() { return product; }
    public int getBuyPrice() { return buyPrice; }
    public int getSellPrice() { return sellPrice; }
    public ShopType getShopType() { return shopType; }
    public int getId() { return id; }
    
    public void setId(int id) { this.id = id; }
    
    public boolean isOwner(PlayerEntity player) {
        return ownerId.equals(player.getUuid());
    }
    
    public boolean isAdminShop() {
        return shopType == ShopType.ADMIN;
    }
    
    /**
     * Get the chest inventory for this shop
     */
    public Inventory getInventory() {
        if (world.getBlockEntity(location) instanceof ChestBlockEntity chest) {
            return chest;
        }
        return null;
    }
    
    /**
     * Check if the chest has enough stock of the product
     */
    public int getStock() {
        if (isAdminShop()) {
            return Integer.MAX_VALUE; // Admin shops have infinite stock
        }
        
        Inventory inventory = getInventory();
        if (inventory == null) return 0;
        
        int stock = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (ItemStack.areItemsEqual(stack, product)) {
                stock += stack.getCount();
            }
        }
        return stock;
    }
    
    /**
     * Check if there's space in the chest for more items
     */
    public int getSpace() {
        if (isAdminShop()) {
            return Integer.MAX_VALUE; // Admin shops have infinite space
        }
        
        Inventory inventory = getInventory();
        if (inventory == null) return 0;
        
        int space = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                space += product.getMaxCount();
            } else if (ItemStack.areItemsEqual(stack, product)) {
                space += product.getMaxCount() - stack.getCount();
            }
        }
        return space;
    }
    
    /**
     * Try to buy items from this shop
     */
    public boolean buy(ServerPlayerEntity buyer, int amount) {
        if (amount <= 0) return false;
        
        // Check stock
        int stock = getStock();
        if (stock < amount) {
            buyer.sendMessage(Text.literal("Shop only has " + stock + " in stock!")
                .formatted(Formatting.RED), false);
            return false;
        }
        
        // Check if player has enough coins
        int totalPrice = buyPrice * amount;
        int playerCoins = countPlayerCoins(buyer);
        if (playerCoins < totalPrice) {
            buyer.sendMessage(Text.literal("You need " + totalPrice + " coins but only have " + playerCoins + "!")
                .formatted(Formatting.RED), false);
            return false;
        }
        
        // Remove coins from player
        if (!removeCoinsFromPlayer(buyer, totalPrice)) {
            return false;
        }
        
        // Remove items from shop chest (unless admin shop)
        if (!isAdminShop()) {
            if (!removeItemsFromChest(amount)) {
                // Refund coins if we can't get items
                giveCoinsToPlayer(buyer, totalPrice);
                buyer.sendMessage(Text.literal("Failed to get items from shop chest!")
                    .formatted(Formatting.RED), false);
                return false;
            }
        }
        
        // Give items to player
        ItemStack itemsToGive = product.copy();
        itemsToGive.setCount(amount);
        giveItemsToPlayer(buyer, itemsToGive);
        
        // Give coins to shop owner by adding them to the chest (unless admin shop)
        if (!isAdminShop()) {
            addCoinsToChest(totalPrice);
        }
        
        buyer.sendMessage(Text.literal("Bought " + amount + " " + product.getName().getString() + 
            " for " + totalPrice + " coins!").formatted(Formatting.GREEN), false);
        
        return true;
    }
    
    /**
     * Try to sell items to this shop
     */
    public boolean sell(ServerPlayerEntity seller, int amount) {
        if (amount <= 0 || sellPrice <= 0) return false;
        
        // Check if player has the items
        int playerItems = countPlayerItems(seller, product);
        if (playerItems < amount) {
            seller.sendMessage(Text.literal("You only have " + playerItems + " of that item!")
                .formatted(Formatting.RED), false);
            return false;
        }
        
        // Check space in shop chest (unless admin shop)
        if (!isAdminShop()) {
            int space = getSpace();
            if (space < amount) {
                seller.sendMessage(Text.literal("Shop only has space for " + space + " more items!")
                    .formatted(Formatting.RED), false);
                return false;
            }
        }
        
        // Remove items from player
        if (!removeItemsFromPlayer(seller, product, amount)) {
            return false;
        }
        
        // Add items to shop chest (unless admin shop)
        if (!isAdminShop()) {
            addItemsToChest(product, amount);
        }
        
        // Give coins to player
        int totalPrice = sellPrice * amount;
        giveCoinsToPlayer(seller, totalPrice);
        
        seller.sendMessage(Text.literal("Sold " + amount + " " + product.getName().getString() + 
            " for " + totalPrice + " coins!").formatted(Formatting.GREEN), false);
        
        return true;
    }
    
    // Helper methods for item/coin management
    private int countPlayerCoins(PlayerEntity player) {
        int coins = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.getItem() == ModItems.ANCIENT_COIN) {
                coins += stack.getCount();
            }
        }
        return coins;
    }
    
    private int countPlayerItems(PlayerEntity player, ItemStack item) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (ItemStack.areItemsEqual(stack, item)) {
                count += stack.getCount();
            }
        }
        return count;
    }
    
    private boolean removeCoinsFromPlayer(PlayerEntity player, int amount) {
        int toRemove = amount;
        for (int i = 0; i < player.getInventory().size() && toRemove > 0; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.getItem() == ModItems.ANCIENT_COIN) {
                int removeFromStack = Math.min(toRemove, stack.getCount());
                stack.decrement(removeFromStack);
                toRemove -= removeFromStack;
            }
        }
        return toRemove == 0;
    }
    
    private boolean removeItemsFromPlayer(PlayerEntity player, ItemStack item, int amount) {
        int toRemove = amount;
        for (int i = 0; i < player.getInventory().size() && toRemove > 0; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (ItemStack.areItemsEqual(stack, item)) {
                int removeFromStack = Math.min(toRemove, stack.getCount());
                stack.decrement(removeFromStack);
                toRemove -= removeFromStack;
            }
        }
        return toRemove == 0;
    }
    
    private void giveCoinsToPlayer(PlayerEntity player, int amount) {
        ItemStack coins = new ItemStack(ModItems.ANCIENT_COIN, amount);
        if (!player.getInventory().insertStack(coins)) {
            player.dropItem(coins, false);
        }
    }
    
    private void giveItemsToPlayer(PlayerEntity player, ItemStack items) {
        if (!player.getInventory().insertStack(items)) {
            player.dropItem(items, false);
        }
    }
    
    private boolean removeItemsFromChest(int amount) {
        Inventory inventory = getInventory();
        if (inventory == null) return false;
        
        int toRemove = amount;
        for (int i = 0; i < inventory.size() && toRemove > 0; i++) {
            ItemStack stack = inventory.getStack(i);
            if (ItemStack.areItemsEqual(stack, product)) {
                int removeFromStack = Math.min(toRemove, stack.getCount());
                stack.decrement(removeFromStack);
                toRemove -= removeFromStack;
            }
        }
        return toRemove == 0;
    }
    
    private void addItemsToChest(ItemStack item, int amount) {
        Inventory inventory = getInventory();
        if (inventory == null) return;
        
        ItemStack toAdd = item.copy();
        toAdd.setCount(amount);
        
        // Try to add to existing stacks first
        for (int i = 0; i < inventory.size() && toAdd.getCount() > 0; i++) {
            ItemStack stack = inventory.getStack(i);
            if (ItemStack.areItemsEqual(stack, item)) {
                int canAdd = Math.min(toAdd.getCount(), item.getMaxCount() - stack.getCount());
                if (canAdd > 0) {
                    stack.increment(canAdd);
                    toAdd.decrement(canAdd);
                }
            }
        }
        
        // Add to empty slots
        for (int i = 0; i < inventory.size() && toAdd.getCount() > 0; i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                int canAdd = Math.min(toAdd.getCount(), item.getMaxCount());
                ItemStack newStack = item.copy();
                newStack.setCount(canAdd);
                inventory.setStack(i, newStack);
                toAdd.decrement(canAdd);
            }
        }
    }
    
    /**
     * Add coins to the shop chest
     */
    private void addCoinsToChest(int coinAmount) {
        Inventory inventory = getInventory();
        if (inventory == null) return;
        
        ItemStack coinsToAdd = new ItemStack(ModItems.ANCIENT_COIN, coinAmount);
        
        // Try to add to existing coin stacks first
        for (int i = 0; i < inventory.size() && coinsToAdd.getCount() > 0; i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.getItem() == ModItems.ANCIENT_COIN) {
                int canAdd = Math.min(coinsToAdd.getCount(), ModItems.ANCIENT_COIN.getMaxCount() - stack.getCount());
                if (canAdd > 0) {
                    stack.increment(canAdd);
                    coinsToAdd.decrement(canAdd);
                }
            }
        }
        
        // Add to empty slots
        for (int i = 0; i < inventory.size() && coinsToAdd.getCount() > 0; i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                int canAdd = Math.min(coinsToAdd.getCount(), ModItems.ANCIENT_COIN.getMaxCount());
                ItemStack newStack = new ItemStack(ModItems.ANCIENT_COIN, canAdd);
                inventory.setStack(i, newStack);
                coinsToAdd.decrement(canAdd);
            }
        }
        
        // If there are still coins left and no space, they are lost (chest is full)
        // In a more sophisticated system, you might drop them or notify the owner
    }
    
    // NBT serialization for persistence
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putUuid("owner", ownerId);
        nbt.putString("ownerName", ownerName);
        nbt.putInt("x", location.getX());
        nbt.putInt("y", location.getY());
        nbt.putInt("z", location.getZ());
        nbt.put("product", product.encode(world.getRegistryManager()));
        nbt.putInt("buyPrice", buyPrice);
        nbt.putInt("sellPrice", sellPrice);
        nbt.putString("shopType", shopType.name());
        nbt.putInt("id", id);
        return nbt;
    }
    
    public static Shop fromNbt(NbtCompound nbt, World world) {
        UUID ownerId = nbt.getUuid("owner");
        String ownerName = nbt.getString("ownerName");
        BlockPos location = new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"));
        ItemStack product = ItemStack.fromNbt(world.getRegistryManager(), nbt.getCompound("product")).orElse(ItemStack.EMPTY);
        int buyPrice = nbt.getInt("buyPrice");
        int sellPrice = nbt.getInt("sellPrice");
        ShopType shopType = ShopType.valueOf(nbt.getString("shopType"));
        
        Shop shop = new Shop(ownerId, ownerName, location, world, product, buyPrice, sellPrice, shopType);
        shop.setId(nbt.getInt("id"));
        return shop;
    }
    
    @Override
    public String toString() {
        return "Shop{" +
                "owner=" + ownerName +
                ", location=" + location +
                ", product=" + product +
                ", buyPrice=" + buyPrice +
                ", sellPrice=" + sellPrice +
                ", shopType=" + shopType +
                '}';
    }
}
