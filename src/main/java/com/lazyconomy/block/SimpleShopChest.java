package com.lazyconomy.block;

import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.sound.BlockSoundGroup;

public class SimpleShopChest extends ChestBlock {
    
    public SimpleShopChest() {
        super(Settings.create()
            .strength(2.5f)
            .sounds(BlockSoundGroup.WOOD), 
            () -> BlockEntityType.CHEST
        );
    }
}
