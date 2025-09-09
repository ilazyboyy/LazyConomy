package com.lazyconomy.world;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Registry to track which entities are protected Deep Dark Traders
 * This is more reliable than NBT for damage protection
 */
public class ProtectedTraderRegistry {
    private static final Set<UUID> protectedTraders = new HashSet<>();
    
    /**
     * Register an entity as a protected Deep Dark Trader
     */
    public static void registerProtectedTrader(UUID entityUuid) {
        protectedTraders.add(entityUuid);
    }
    
    /**
     * Check if an entity is a protected Deep Dark Trader
     */
    public static boolean isProtectedTrader(UUID entityUuid) {
        return protectedTraders.contains(entityUuid);
    }
    
    /**
     * Remove a trader from protection (if they die, etc.)
     */
    public static void unregisterProtectedTrader(UUID entityUuid) {
        protectedTraders.remove(entityUuid);
    }
    
    /**
     * Get the number of currently protected traders
     */
    public static int getProtectedTraderCount() {
        return protectedTraders.size();
    }
    
    /**
     * Clear all protected traders (for testing)
     */
    public static void clearAll() {
        protectedTraders.clear();
    }
}
