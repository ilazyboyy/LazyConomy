package com.lazyconomy.block;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.item.ModItems;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public class ModBlocks {
    
    // Banker Workstation Block
    public static final Block BANKER_WORKSTATION = registerBlock("banker_workstation",
        new BankerWorkstationBlock());
    
    // Shop Chest Block - proper implementation with block entity
    public static final Block SHOP_CHEST_BLOCK = registerBlock("shop_chest", 
        new ShopChestBlock(Block.Settings.create()
            .strength(2.5f)
            .sounds(BlockSoundGroup.WOOD)
            .requiresTool()));
    
    // Block Entity Types
    public static final BlockEntityType<BankerWorkstationBlockEntity> BANKER_WORKSTATION_BLOCK_ENTITY = 
        Registry.register(Registries.BLOCK_ENTITY_TYPE, LazyConomy.id("banker_workstation_block_entity"),
            FabricBlockEntityTypeBuilder.create(BankerWorkstationBlockEntity::new, BANKER_WORKSTATION).build());
    
    // Shop Chest Block Entity
    public static final BlockEntityType<ShopChestBlockEntity> SHOP_CHEST_BLOCK_ENTITY = 
        Registry.register(Registries.BLOCK_ENTITY_TYPE, LazyConomy.id("shop_chest_block_entity"),
            FabricBlockEntityTypeBuilder.create(ShopChestBlockEntity::new, SHOP_CHEST_BLOCK).build());
    
    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, LazyConomy.id(name), block);
    }
    
    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(Registries.ITEM, LazyConomy.id(name),
            new BlockItem(block, new Item.Settings()));
    }
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Registering LazyConomy blocks...");
        
        // Creative tab registration is handled in ModCreativeTab.java
    }
}
