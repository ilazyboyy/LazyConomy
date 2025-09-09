package com.lazyconomy.entity;

import com.lazyconomy.LazyConomy;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModEntities {
    
    public static final EntityType<BankerVillagerEntity> BANKER_VILLAGER = Registry.register(
        Registries.ENTITY_TYPE,
        LazyConomy.id("banker_villager"),
        FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, BankerVillagerEntity::new)
            .dimensions(EntityDimensions.fixed(0.6F, 1.95F)) // Same as regular villager
            .build()
    );
    
    public static final EntityType<DeepDarkTraderEntity> DEEP_DARK_TRADER = Registry.register(
        Registries.ENTITY_TYPE,
        LazyConomy.id("deep_dark_trader"),
        FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, DeepDarkTraderEntity::new)
            .dimensions(EntityDimensions.fixed(0.6F, 1.95F)) // Same as regular villager
            .build()
    );
    
    public static void registerModEntities() {
        LazyConomy.LOGGER.info("Registering LazyConomy entities...");
        
        // Register attributes for our custom entities
        FabricDefaultAttributeRegistry.register(BANKER_VILLAGER, VillagerEntity.createVillagerAttributes());
        FabricDefaultAttributeRegistry.register(DEEP_DARK_TRADER, VillagerEntity.createVillagerAttributes());
        
        LazyConomy.LOGGER.info("Banker villager entity registered: {}", BANKER_VILLAGER);
        LazyConomy.LOGGER.info("Deep Dark Trader entity registered: {}", DEEP_DARK_TRADER);
    }
}
