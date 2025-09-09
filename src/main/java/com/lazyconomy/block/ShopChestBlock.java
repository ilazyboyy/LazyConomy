package com.lazyconomy.block;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class ShopChestBlock extends ChestBlock {
    
    public ShopChestBlock(Settings settings) {
        super(settings, () -> ModBlocks.SHOP_CHEST_BLOCK_ENTITY);
    }

    @Override
    public MapCodec<? extends ChestBlock> getCodec() {
        return createCodec(ShopChestBlock::new);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof ShopChestBlockEntity shopChest) {
            // If no owner is set, claim ownership
            if (shopChest.getOwnerUuid() == null) {
                shopChest.setOwner(player.getUuid(), player.getName().getString());
                player.sendMessage(Text.literal("§6You now own this shop chest!"), false);
                shopChest.markDirty();
                LazyConomy.LOGGER.info("Player {} claimed shop chest at {}", 
                    player.getName().getString(), pos);
            }
            
            // Open appropriate GUI based on ownership
            if (shopChest.isOwner(player.getUuid())) {
                player.sendMessage(Text.literal("§aOpening shop management interface..."), false);
            } else {
                player.sendMessage(Text.literal("§bOpening shop for browsing..."), false);
            }
            
            player.openHandledScreen(shopChest);
            return ActionResult.CONSUME;
        }
        
        return ActionResult.PASS;
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ShopChestBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(type, ModBlocks.SHOP_CHEST_BLOCK_ENTITY, ShopChestBlockEntity::tick);
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof ShopChestBlockEntity shopChest) {
                // Drop all items when broken
                Inventory inventory = shopChest;
                for (int i = 0; i < inventory.size(); i++) {
                    ItemStack stack = inventory.getStack(i);
                    if (!stack.isEmpty()) {
                        Block.dropStack(world, pos, stack);
                    }
                }
                
                // Drop collected coins
                ItemStack coins = new ItemStack(ModItems.ANCIENT_COIN, shopChest.getCollectedCoins());
                if (!coins.isEmpty()) {
                    Block.dropStack(world, pos, coins);
                }
                
                shopChest.clear();
            }
        }
        
        super.onStateReplaced(state, world, pos, newState, moved);
    }
}
