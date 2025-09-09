package com.lazyconomy.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SingleStackInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class BankerWorkstationBlockEntity extends BlockEntity implements SingleStackInventory {
    
    private ItemStack book = ItemStack.EMPTY;
    private int page;
    
    public BankerWorkstationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.BANKER_WORKSTATION_BLOCK_ENTITY, pos, state);
    }
    
    // SingleStackInventory implementation
    @Override
    public ItemStack getStack() {
        return this.book;
    }
    
    @Override
    public ItemStack decreaseStack(int count) {
        ItemStack itemStack = this.book;
        this.book = ItemStack.EMPTY;
        this.page = 0;
        this.markDirty();
        return itemStack;
    }
    
    @Override
    public void setStack(ItemStack stack) {
        this.book = stack;
        this.page = 0;
        this.markDirty();
    }
    
    @Override
    public boolean canPlayerUse(net.minecraft.entity.player.PlayerEntity player) {
        return Inventory.canPlayerUse(this, player);
    }
    
    // Legacy methods for compatibility
    public ItemStack getBook() {
        return this.book;
    }
    
    public boolean hasBook() {
        return !this.book.isEmpty();
    }
    
    public void setBook(ItemStack book) {
        this.book = book;
        this.page = 0;
        markDirty();
        sync();
    }
    
    public int getPage() {
        return this.page;
    }
    
    public void setPage(int page) {
        this.page = page;
        markDirty();
    }
    
    public ItemStack removeBook() {
        ItemStack itemStack = this.book;
        this.book = ItemStack.EMPTY;
        this.page = 0;
        markDirty();
        sync();
        return itemStack;
    }
    
    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        if (!this.book.isEmpty()) {
            nbt.put("Book", this.book.encode(registryLookup));
            nbt.putInt("Page", this.page);
        }
    }
    
    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        if (nbt.contains("Book", 10)) {
            this.book = ItemStack.fromNbt(registryLookup, nbt.getCompound("Book")).orElse(ItemStack.EMPTY);
        } else {
            this.book = ItemStack.EMPTY;
        }
        this.page = nbt.getInt("Page");
    }
    
    private void sync() {
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
        }
    }
    
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
    
    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }
}
