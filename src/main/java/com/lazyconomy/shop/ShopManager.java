package com.lazyconomy.shop;

import com.lazyconomy.LazyConomy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages all player shops in the world
 * Handles shop persistence and lookup
 */
public class ShopManager {
    private static ShopManager instance;
    private final Map<BlockPos, Shop> shopsByLocation = new HashMap<>();
    private final Map<Integer, Shop> shopsById = new HashMap<>();
    private final AtomicInteger nextShopId = new AtomicInteger(1);
    private MinecraftServer server;
    
    private ShopManager() {}
    
    public static ShopManager getInstance() {
        if (instance == null) {
            instance = new ShopManager();
        }
        return instance;
    }
    
    public void initialize(MinecraftServer server) {
        this.server = server;
        loadShops();
    }
    
    public void shutdown() {
        saveShops();
    }
    
    /**
     * Add a new shop to the manager
     */
    public void addShop(Shop shop) {
        if (shop.getId() == -1) {
            shop.setId(nextShopId.getAndIncrement());
        }
        
        shopsByLocation.put(shop.getLocation(), shop);
        shopsById.put(shop.getId(), shop);
        
        LazyConomy.LOGGER.info("Added shop #{} at {} owned by {}", 
            shop.getId(), shop.getLocation(), shop.getOwnerName());
        
        saveShops(); // Auto-save when shop is added
    }
    
    /**
     * Remove a shop from the manager
     */
    public void removeShop(Shop shop) {
        // Remove any attached signs
        removeShopSigns(shop);
        
        shopsByLocation.remove(shop.getLocation());
        shopsById.remove(shop.getId());
        
        LazyConomy.LOGGER.info("Removed shop #{} at {} owned by {}", 
            shop.getId(), shop.getLocation(), shop.getOwnerName());
        
        saveShops(); // Auto-save when shop is removed
    }
    
    /**
     * Get shop at a specific location
     */
    public Shop getShop(BlockPos location) {
        return shopsByLocation.get(location);
    }
    
    /**
     * Get shop by ID
     */
    public Shop getShop(int id) {
        return shopsById.get(id);
    }
    
    /**
     * Check if there's a shop at a location
     */
    public boolean isShop(BlockPos location) {
        return shopsByLocation.containsKey(location);
    }
    
    /**
     * Get all shops
     */
    public Map<BlockPos, Shop> getAllShops() {
        return new HashMap<>(shopsByLocation);
    }
    
    /**
     * Get all shops owned by a specific player
     */
    public Map<BlockPos, Shop> getPlayerShops(java.util.UUID playerId) {
        Map<BlockPos, Shop> playerShops = new HashMap<>();
        for (Shop shop : shopsByLocation.values()) {
            if (shop.getOwnerId().equals(playerId)) {
                playerShops.put(shop.getLocation(), shop);
            }
        }
        return playerShops;
    }
    
    /**
     * Save all shops to file
     */
    public void saveShops() {
        if (server == null) return;
        
        try {
            File worldDir = server.getSavePath(net.minecraft.util.WorldSavePath.ROOT).toFile();
            File shopFile = new File(worldDir, "lazyconomy_shops.dat");
            
            NbtCompound rootNbt = new NbtCompound();
            rootNbt.putInt("nextShopId", nextShopId.get());
            
            NbtList shopList = new NbtList();
            for (Shop shop : shopsByLocation.values()) {
                NbtCompound shopNbt = shop.toNbt();
                shopList.add(shopNbt);
            }
            rootNbt.put("shops", shopList);
            
            try (FileOutputStream fos = new FileOutputStream(shopFile)) {
                NbtIo.writeCompressed(rootNbt, fos);
            }
            
            LazyConomy.LOGGER.info("Saved {} shops to file", shopsByLocation.size());
            
        } catch (Exception e) {
            LazyConomy.LOGGER.error("Failed to save shops", e);
        }
    }
    
    /**
     * Load all shops from file
     */
    public void loadShops() {
        if (server == null) return;
        
        try {
            File worldDir = server.getSavePath(net.minecraft.util.WorldSavePath.ROOT).toFile();
            File shopFile = new File(worldDir, "lazyconomy_shops.dat");
            
            if (!shopFile.exists()) {
                LazyConomy.LOGGER.info("No shop file found, starting with empty shop list");
                return;
            }
            
            NbtCompound rootNbt;
            try (FileInputStream fis = new FileInputStream(shopFile)) {
                rootNbt = NbtIo.readCompressed(fis, net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
            }
            
            nextShopId.set(rootNbt.getInt("nextShopId"));
            
            NbtList shopList = rootNbt.getList("shops", NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < shopList.size(); i++) {
                NbtCompound shopNbt = shopList.getCompound(i);
                
                // Try to determine world - for now assume overworld
                World world = server.getOverworld();
                Shop shop = Shop.fromNbt(shopNbt, world);
                
                shopsByLocation.put(shop.getLocation(), shop);
                shopsById.put(shop.getId(), shop);
            }
            
            LazyConomy.LOGGER.info("Loaded {} shops from file", shopsByLocation.size());
            
        } catch (Exception e) {
            LazyConomy.LOGGER.error("Failed to load shops", e);
        }
    }
    
    /**
     * Get the number of shops owned by a player
     */
    public int getPlayerShopCount(java.util.UUID playerId) {
        int count = 0;
        for (Shop shop : shopsByLocation.values()) {
            if (shop.getOwnerId().equals(playerId)) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Clean up shops where the chest no longer exists
     */
    public void cleanupInvalidShops() {
        java.util.List<Shop> toRemove = new java.util.ArrayList<>();
        
        for (Shop shop : shopsByLocation.values()) {
            if (shop.getInventory() == null) {
                LazyConomy.LOGGER.warn("Shop #{} at {} has no chest, removing", 
                    shop.getId(), shop.getLocation());
                toRemove.add(shop);
            }
        }
        
        for (Shop shop : toRemove) {
            removeShop(shop);
        }
        
        if (!toRemove.isEmpty()) {
            LazyConomy.LOGGER.info("Cleaned up {} invalid shops", toRemove.size());
        }
    }
    
    /**
     * Remove any signs attached to a shop chest
     */
    private void removeShopSigns(Shop shop) {
        if (!(shop.getWorld() instanceof net.minecraft.server.world.ServerWorld serverWorld)) {
            return;
        }
        
        BlockPos chestPos = shop.getLocation();
        
        // Check all directions for attached wall signs
        for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.values()) {
            BlockPos signPos = chestPos.offset(direction);
            net.minecraft.block.BlockState signState = serverWorld.getBlockState(signPos);
            
            // Check if it's a wall sign
            if (signState.getBlock() instanceof net.minecraft.block.WallSignBlock) {
                // Check if the sign is facing away from the chest (our new system)
                net.minecraft.util.math.Direction signFacing = signState.get(net.minecraft.block.WallSignBlock.FACING);
                if (signFacing == direction) {
                    // This sign is attached to the chest and facing outward, check if it's a shop sign
                    if (serverWorld.getBlockEntity(signPos) instanceof net.minecraft.block.entity.SignBlockEntity signEntity) {
                        // Check if first line is "[SHOP]" to confirm it's our sign
                        String firstLine = signEntity.getText(true).getMessage(0, false).getString();
                        if ("[SHOP]".equals(firstLine)) {
                            // Remove the sign
                            serverWorld.setBlockState(signPos, net.minecraft.block.Blocks.AIR.getDefaultState());
                        }
                    }
                }
            }
        }
    }
}
