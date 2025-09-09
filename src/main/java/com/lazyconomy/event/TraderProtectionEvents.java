package com.lazyconomy.event;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.world.DeepDarkTraderSpawning;
import com.lazyconomy.world.ProtectedTraderRegistry;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.LivingEntity;

/**
 * Handles protection events for Deep Dark Traders
 */
public class TraderProtectionEvents {
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Initializing Trader Protection Events...");
        
        // Register damage event to protect traders from Wardens
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(TraderProtectionEvents::onEntityDamage);
        
        // Register death event to cleanup registry
        ServerLivingEntityEvents.AFTER_DEATH.register(TraderProtectionEvents::onEntityDeath);
    }
    
    /**
     * Called before an entity takes damage - return false to cancel damage
     */
    private static boolean onEntityDamage(LivingEntity entity, DamageSource source, float amount) {
        // Check if this is a Deep Dark Trader being attacked by a Warden
        return !DeepDarkTraderSpawning.isImmuneToWarden(entity, source);
    }
    
    /**
     * Called when an entity dies - cleanup the registry if it was a protected trader
     */
    private static void onEntityDeath(LivingEntity entity, DamageSource source) {
        if (ProtectedTraderRegistry.isProtectedTrader(entity.getUuid())) {
            ProtectedTraderRegistry.unregisterProtectedTrader(entity.getUuid());
        }
    }
}
