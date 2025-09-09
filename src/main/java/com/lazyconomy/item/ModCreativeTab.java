package com.lazyconomy.item;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public class ModCreativeTab {
    
    public static final ItemGroup LAZYCONOMY_GROUP = Registry.register(
        Registries.ITEM_GROUP,
        LazyConomy.id("lazyconomy"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.ANCIENT_COIN))
            .displayName(Text.translatable("itemgroup.lazyconomy"))
            .entries((displayContext, entries) -> {
                // Currency Items
                entries.add(ModItems.ANCIENT_COIN);
                
                // Shop Licenses (for testing - normally from trades)
                entries.add(ShopLicense.createLicense(1));
                entries.add(ShopLicense.createLicense(2));
                entries.add(ShopLicense.createLicense(3));
                entries.add(ShopLicense.createLicense(4));
                
                // Functional Blocks
                entries.add(ModBlocks.BANKER_WORKSTATION);
                entries.add(ModBlocks.SHOP_CHEST_BLOCK);
                
                // Spawn Eggs
                entries.add(ModItems.BANKER_SPAWN_EGG);
            })
            .build()
    );
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Registering LazyConomy creative tab...");
    }
}
