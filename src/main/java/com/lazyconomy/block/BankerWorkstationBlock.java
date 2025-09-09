package com.lazyconomy.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class BankerWorkstationBlock extends LecternBlock {
    
    public BankerWorkstationBlock() {
        super(Settings.create()
            .mapColor(MapColor.GOLD)
            .strength(2.5f)
            .sounds(BlockSoundGroup.WOOD)
        );
        System.out.println("🏦 DEBUG: BankerWorkstationBlock constructor called");
    }
    
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        // Add deep dark blue particles (soul flame particles work well)
        if (random.nextInt(10) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
            double y = pos.getY() + 0.9; // Above the book
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
            
            // Use soul flame particles for deep blue effect
            world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.02, 0.0);
            
            // Add some enchantment glint particles too
            if (random.nextInt(3) == 0) {
                world.addParticle(ParticleTypes.ENCHANT, x, y, z, 
                    (random.nextDouble() - 0.5) * 0.1, 0.05, (random.nextDouble() - 0.5) * 0.1);
            }
        }
    }
    
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return ModBlocks.BANKER_WORKSTATION_BLOCK_ENTITY.instantiate(pos, state);
    }
    
    // Removed custom use method - let parent LecternBlock handle all interactions
    
    // Test if ANY method can be overridden from LecternBlock
    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        System.out.println("🔍 DEBUG: neighborUpdate called - testing if overrides work");
        super.neighborUpdate(state, world, pos, sourceBlock, sourcePos, notify);
    }
    
    // Let the parent LecternBlock handle all book interactions
    // This will work automatically now that we extend LecternBlockEntity
    
    // Removed custom block state methods - let parent LecternBlock handle everything
}
