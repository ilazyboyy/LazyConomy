package com.lazyconomy.shop;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles floating item displays above shop chests
 */
public class ShopDisplayHandler {
    private static final Map<BlockPos, UUID> DISPLAY_ENTITIES = new HashMap<>();
    
    /**
     * Create or update floating display for a shop
     */
    public static void createDisplay(Shop shop) {
        if (!(shop.getWorld() instanceof ServerWorld serverWorld)) return;
        
        BlockPos pos = shop.getLocation();
        Vec3d itemPos = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5); // Right on top of chest
        
        // Remove existing display if any
        removeDisplay(shop);
        
        // Create floating item entity (no text display needed since sign has info)
        ItemEntity itemEntity = new ItemEntity(EntityType.ITEM, serverWorld);
        ItemStack displayStack = shop.getProduct().copy();
        displayStack.setCount(1);
        itemEntity.setStack(displayStack);
        itemEntity.setPos(itemPos.x, itemPos.y, itemPos.z);
        itemEntity.setNoGravity(true);
        itemEntity.setInvulnerable(true);
        itemEntity.age = -32768; // Prevent despawn
        itemEntity.setVelocity(0, 0, 0);
        itemEntity.setCustomNameVisible(false); // Hide any potential name display
        
        serverWorld.spawnEntity(itemEntity);
        
        // Store reference to the item entity instead
        DISPLAY_ENTITIES.put(pos, itemEntity.getUuid());
    }
    
    /**
     * Remove floating display for a shop
     */
    public static void removeDisplay(Shop shop) {
        if (!(shop.getWorld() instanceof ServerWorld serverWorld)) return;
        
        BlockPos pos = shop.getLocation();
        UUID entityId = DISPLAY_ENTITIES.get(pos);
        
        if (entityId != null) {
            Entity entity = serverWorld.getEntity(entityId);
            if (entity != null) {
                entity.discard();
            }
            DISPLAY_ENTITIES.remove(pos);
        }
        
        // Also remove any item entities in the area
        Vec3d centerPos = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5);
        List<Entity> nearbyEntities = serverWorld.getOtherEntities(null, 
            net.minecraft.util.math.Box.of(centerPos, 2.0, 2.0, 2.0));
        
        for (Entity entity : nearbyEntities) {
            if (entity instanceof ItemEntity item && item.getStack().isOf(shop.getProduct().getItem())) {
                item.discard();
            }
        }
    }
    
    /**
     * Update display when shop changes
     */
    public static void updateDisplay(Shop shop) {
        removeDisplay(shop);
        createDisplay(shop);
    }
    
    /**
     * Remove all displays (called on server shutdown)
     */
    public static void removeAllDisplays(World world) {
        if (!(world instanceof ServerWorld serverWorld)) return;
        
        for (UUID entityId : DISPLAY_ENTITIES.values()) {
            Entity entity = serverWorld.getEntity(entityId);
            if (entity != null) {
                entity.discard();
            }
        }
        DISPLAY_ENTITIES.clear();
    }
}
