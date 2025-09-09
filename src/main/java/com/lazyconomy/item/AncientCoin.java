package com.lazyconomy.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class AncientCoin extends Item {
    
    public AncientCoin(Settings settings) {
        super(settings);
    }
    
    @Override
    public boolean hasGlint(ItemStack stack) {
        // Makes the coin sparkle like an enchanted item
        return true;
    }
}
