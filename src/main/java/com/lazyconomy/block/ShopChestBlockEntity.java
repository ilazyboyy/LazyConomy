package com.lazyconomy.block;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.item.ModItems;
import com.lazyconomy.screen.ShopChestScreenHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ShopChestBlockEntity extends ChestBlockEntity implements NamedScreenHandlerFactory {
    
    // Shop data (using chest's existing inventory for items)
    private UUID ownerUuid = null;
    private String ownerName = "";
    private boolean isOpen = true;
    private int collectedCoins = 0; // Coins collected from sales
    
    // Single price for ALL items in the shop
    private int shopPrice = 0;
    
    // Shop uses first 18 slots (2 rows) for items
    public static final int SHOP_SLOTS = 18;
    public static final int COIN_PAYMENT_SLOT = 26; // Last slot for coin payment
    
    public ShopChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.SHOP_CHEST_BLOCK_ENTITY, pos, state);
    }
    
    // Shop management methods
    public void setOwner(UUID uuid, String name) {
        this.ownerUuid = uuid;
        this.ownerName = name;
        markDirty();
    }
    
    public UUID getOwnerUuid() {
        return ownerUuid;
    }
    
    public String getOwnerName() {
        return ownerName;
    }
    
    public boolean isOwner(UUID uuid) {
        return ownerUuid != null && ownerUuid.equals(uuid);
    }
    
    public int getCollectedCoins() {
        return collectedCoins;
    }
    
    public void addCollectedCoins(int amount) {
        this.collectedCoins += amount;
        markDirty();
    }
    
    // Coin payment slot methods
    public ItemStack getCoinPayment() {
        return this.getStack(COIN_PAYMENT_SLOT);
    }
    
    public void setCoinPayment(ItemStack stack) {
        this.setStack(COIN_PAYMENT_SLOT, stack);
    }
    
    public int getCoinPaymentAmount() {
        ItemStack coinStack = getCoinPayment();
        if (coinStack.getItem() == ModItems.ANCIENT_COIN) {
            return coinStack.getCount();
        }
        return 0;
    }
    
    public void setOpen(boolean open) {
        this.isOpen = open;
        markDirty();
    }
    
    public boolean isShopOpen() {
        return isOpen;
    }
    
    // Get item being sold in slot (first 18 slots only)
    public ItemStack getShopItem(int slot) {
        if (slot >= 0 && slot < SHOP_SLOTS) {
            return this.getStack(slot);
        }
        return ItemStack.EMPTY;
    }
    
    // Get the shop price (applies to ALL items)
    public int getShopPrice() {
        return shopPrice;
    }
    
    // Set the shop price (applies to ALL items)
    public void setShopPrice(int price) {
        this.shopPrice = Math.max(0, Math.min(999, price));
        markDirty();
    }
    
    // Attempt to purchase an item
    public boolean purchaseItem(int slot, PlayerEntity buyer) {
        if (slot < 0 || slot >= SHOP_SLOTS || !isShopOpen()) {
            return false;
        }
        
        ItemStack shopItem = getShopItem(slot);
        int price = getShopPrice();
        
        if (shopItem.isEmpty() || price <= 0) {
            return false;
        }
        
        // Check coin payment slot first
        int coinPayment = getCoinPaymentAmount();
        if (coinPayment >= price) {
            // Use coins from payment slot
            ItemStack coinStack = getCoinPayment();
            coinStack.decrement(price);
            
            // Give item to buyer
            ItemStack itemToGive = shopItem.copy();
            if (!buyer.getInventory().insertStack(itemToGive)) {
                buyer.dropItem(itemToGive, false);
            }
            
            // Clear the shop slot since item was sold
            this.setStack(slot, ItemStack.EMPTY);
            
            // Add coins to shop owner's collection
            this.addCollectedCoins(price);
            
            markDirty();
            LazyConomy.LOGGER.info("Shop transaction: {} bought {} for {} coins from {}", 
                buyer.getName().getString(), itemToGive, price, ownerName);
            
            return true;
        }
        
        // Fallback: Check buyer's inventory for coins
        PlayerInventory buyerInventory = buyer.getInventory();
        int coinCount = 0;
        for (int i = 0; i < buyerInventory.size(); i++) {
            ItemStack stack = buyerInventory.getStack(i);
            if (stack.getItem() == ModItems.ANCIENT_COIN) {
                coinCount += stack.getCount();
            }
        }
        
        if (coinCount < price) {
            return false;
        }
        
        // Remove coins from buyer
        int coinsToRemove = price;
        for (int i = 0; i < buyerInventory.size() && coinsToRemove > 0; i++) {
            ItemStack stack = buyerInventory.getStack(i);
            if (stack.getItem() == ModItems.ANCIENT_COIN) {
                int removeFromStack = Math.min(coinsToRemove, stack.getCount());
                stack.decrement(removeFromStack);
                coinsToRemove -= removeFromStack;
            }
        }
        
        // Give item to buyer
        ItemStack itemToGive = shopItem.copy();
        if (!buyer.getInventory().insertStack(itemToGive)) {
            buyer.dropItem(itemToGive, false);
        }
        
        // Clear the shop slot since item was sold
        this.setStack(slot, ItemStack.EMPTY);
        
        // Add coins to shop owner's collection
        this.addCollectedCoins(price);
        
        markDirty();
        LazyConomy.LOGGER.info("Shop transaction: {} bought {} for {} coins from {}", 
            buyer.getName().getString(), itemToGive, price, ownerName);
        
        return true;
    }
    
    // NBT serialization
    @Override
    public void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        
        if (nbt.containsUuid("OwnerUuid")) {
            this.ownerUuid = nbt.getUuid("OwnerUuid");
        }
        
        if (nbt.contains("OwnerName")) {
            this.ownerName = nbt.getString("OwnerName");
        }
        
        this.isOpen = nbt.getBoolean("IsOpen");
        this.collectedCoins = nbt.getInt("CollectedCoins");
        this.shopPrice = nbt.getInt("ShopPrice");
    }
    
    @Override
    protected void writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        
        if (ownerUuid != null) {
            nbt.putUuid("OwnerUuid", ownerUuid);
        }
        
        nbt.putString("OwnerName", ownerName);
        nbt.putBoolean("IsOpen", isOpen);
        nbt.putInt("CollectedCoins", collectedCoins);
        nbt.putInt("ShopPrice", shopPrice);
    }
    
    // Client synchronization
    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
    
    @Override
    public NbtCompound toInitialChunkDataNbt(net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }
    
    // Screen factory implementation
    @Override
    public Text getDisplayName() {
        if (ownerName.isEmpty()) {
            return Text.translatable("container.lazyconomy.shop_chest");
        }
        return Text.translatable("container.lazyconomy.shop_chest.owned", ownerName);
    }
    
    @Nullable
    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory inventory, PlayerEntity player) {
        return new ShopChestScreenHandler(syncId, inventory, this);
    }
    
    // Block entity ticking (if needed for future features)
    public static void tick(World world, BlockPos pos, BlockState state, ShopChestBlockEntity blockEntity) {
        // Currently no ticking needed, but method is here for future use
    }
}
