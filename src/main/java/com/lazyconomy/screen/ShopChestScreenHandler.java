package com.lazyconomy.screen;

import com.lazyconomy.block.ShopChestBlockEntity;
import com.lazyconomy.item.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ShopChestScreenHandler extends ScreenHandler {
    
    private final ShopChestBlockEntity blockEntity;
    public final PlayerEntity player; // Make public for GUI access
    
    // Server-side constructor
    public ShopChestScreenHandler(int syncId, PlayerInventory playerInventory, ShopChestBlockEntity blockEntity) {
        super(ModScreenHandlers.SHOP_CHEST_SCREEN_HANDLER, syncId);
        
        this.blockEntity = blockEntity;
        this.player = playerInventory.player;
        
        // Check if player can use this inventory (skip on client if blockEntity is null)
        if (blockEntity != null) {
            checkSize(blockEntity, 27); // Standard chest size
        }
        
        // Add shop inventory slots (use first 18 slots - two rows)
        // Items for sale (top two rows) - using slots 0-17
        if (blockEntity != null) {
            for (int i = 0; i < 18; i++) {
                int x = 8 + (i % 9) * 18;
                int y = 18 + (i / 9) * 18;
                this.addSlot(new ShopItemSlot(blockEntity, i, x, y));
            }
            // Add coin payment slot (slot 26 - bottom right)
            this.addSlot(new CoinPaymentSlot(blockEntity, ShopChestBlockEntity.COIN_PAYMENT_SLOT, 152, 18));
        } else {
            // Client-side: create dummy slots that will be synced later
            for (int i = 0; i < 18; i++) {
                int x = 8 + (i % 9) * 18;
                int y = 18 + (i / 9) * 18;
                this.addSlot(new Slot(new SimpleInventory(27), i, x, y));
            }
            this.addSlot(new Slot(new SimpleInventory(27), 26, 152, 18)); // Dummy coin slot
        }
        
        // Note: Prices are stored separately in the block entity, not as inventory slots
        
        // Add player inventory
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        
        // Add player hotbar
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
    
    // Client-side constructor (block entity will be null initially)
    public ShopChestScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, null);
    }
    
    @Override
    public ItemStack quickMove(PlayerEntity player, int invSlot) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);
        
        if (slot.hasStack()) {
            ItemStack originalStack = slot.getStack();
            newStack = originalStack.copy();
            
            if (invSlot < 19) { // First 18 slots + coin slot
                // Moving from shop chest to player inventory
                if (!this.insertItem(originalStack, 19, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Moving from player inventory to shop chest
                // Only allow if player is the owner
                if (blockEntity != null && blockEntity.isOwner(player.getUuid())) {
                    if (!this.insertItem(originalStack, 0, 18, false)) {
                        if (invSlot < 46) {
                            if (!this.insertItem(originalStack, 46, 55, false)) {
                                return ItemStack.EMPTY;
                            }
                        } else if (!this.insertItem(originalStack, 19, 46, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            }
            
            if (originalStack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        
        return newStack;
    }
    
    @Override
    public boolean canUse(PlayerEntity player) {
        return this.blockEntity != null ? this.blockEntity.canPlayerUse(player) : true;
    }
    
    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
    }
    
    // Get shop chest block entity
    public ShopChestBlockEntity getBlockEntity() {
        return blockEntity;
    }
    
    // Check if player is the owner
    public boolean isOwner() {
        return blockEntity != null && blockEntity.isOwner(player.getUuid());
    }
    
    // Purchase an item (called from client)
    public boolean purchaseItem(int slot) {
        if (blockEntity == null) {
            return false;
        }
        
        if (blockEntity.isOwner(player.getUuid())) {
            player.sendMessage(Text.translatable("message.lazyconomy.shop_chest.cannot_buy_own")
                .formatted(Formatting.RED), false);
            return false;
        }
        
        return blockEntity.purchaseItem(slot, player);
    }
    
    // Custom slot for shop items
    private static class ShopItemSlot extends Slot {
        private final ShopChestBlockEntity shopChest;
        
        public ShopItemSlot(ShopChestBlockEntity inventory, int index, int x, int y) {
            super(inventory, index, x, y);
            this.shopChest = inventory;
        }
        
        @Override
        public boolean canInsert(ItemStack stack) {
            // Ownership is checked in the screen handler logic
            return true;
        }
        
        @Override
        public boolean canTakeItems(PlayerEntity playerEntity) {
            // Only owner can remove items directly
            return shopChest.isOwner(playerEntity.getUuid());
        }
    }
    
    // Custom slot for coin payments
    private static class CoinPaymentSlot extends Slot {
        private final ShopChestBlockEntity shopChest;
        
        public CoinPaymentSlot(ShopChestBlockEntity inventory, int index, int x, int y) {
            super(inventory, index, x, y);
            this.shopChest = inventory;
        }
        
        @Override
        public boolean canInsert(ItemStack stack) {
            // Only Ancient Coins can be inserted
            return stack.getItem() == ModItems.ANCIENT_COIN;
        }
        
        @Override
        public boolean canTakeItems(PlayerEntity playerEntity) {
            // Anyone can take coins from payment slot
            return true;
        }
        
        @Override
        public int getMaxItemCount() {
            return 64; // Max stack size
        }
    }
    
}
