package com.lazyconomy.mixin;

import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.VillagerProfession;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.villager.CustomBankerTracker;

@Mixin(VillagerEntity.class)
public class TradeOffersMixin implements CustomBankerTracker {
    
    @Unique
    private boolean lazyconomy$isCustomBanker = false;
    
    @Override
    public boolean isCustomBanker() {
        return lazyconomy$isCustomBanker;
    }
    
    @Override
    public void setCustomBanker(boolean isCustomBanker) {
        this.lazyconomy$isCustomBanker = isCustomBanker;
    }
    
    /**
     * Intercept trade generation to prevent overwriting custom banker trades
     */
    @Inject(method = "fillRecipes", at = @At("HEAD"), cancellable = true)
    private void preventTradeGeneration(CallbackInfo ci) {
        if (lazyconomy$isCustomBanker) {
            LazyConomy.LOGGER.info("🛡️ Preventing vanilla trade generation for custom banker villager");
            ci.cancel(); // Prevent vanilla trade generation
        }
    }
    
    /**
     * Also intercept the method that resets trades during profession changes
     */
    @Inject(method = "reinitializeBrain", at = @At("HEAD"))
    private void onBrainReinitialize(net.minecraft.server.world.ServerWorld world, CallbackInfo ci) {
        if (lazyconomy$isCustomBanker) {
            LazyConomy.LOGGER.info("🧠 Brain reinitialize called on custom banker - trades will be preserved");
        }
    }
}
