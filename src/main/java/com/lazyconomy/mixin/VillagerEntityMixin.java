package com.lazyconomy.mixin;

import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.village.VillagerData;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.lazyconomy.LazyConomy;

// Disabled - causing performance issues and we have BankerVillagerEntity working
// @Mixin(VillagerEntity.class)
public class VillagerEntityMixin {

    // @Inject(method = "setVillagerData", at = @At("TAIL"))
    private void onSetVillagerData(VillagerData villagerData, CallbackInfo ci) {
        // Disabled to prevent log spam
        /*
        VillagerEntity villager = (VillagerEntity) (Object) this;
        
        // Just log the profession change without interfering
        if (villager.getWorld() instanceof ServerWorld serverWorld) {
            LazyConomy.LOGGER.info("🔍 Mixin: Profession changed to: {} (had {} trades before)", 
                villagerData.getProfession().toString(), villager.getOffers().size());
                
            // Check trades after a short delay to see what happens
            serverWorld.getServer().execute(() -> {
                try {
                    Thread.sleep(100);
                    LazyConomy.LOGGER.info("🔍 Mixin: After delay - profession: {} with {} trades", 
                        villager.getVillagerData().getProfession(), villager.getOffers().size());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        */
    }
}
