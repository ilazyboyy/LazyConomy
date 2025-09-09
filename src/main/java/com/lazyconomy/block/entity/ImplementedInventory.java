package com.lazyconomy.block.entity;

import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;

/**
 * Simple interface that provides default implementations for inventory methods
 */
public interface ImplementedInventory extends Inventory {
    
    DefaultedList<ItemStack> getItems();
    
    @Override
    default int size() {
        return getItems().size();
    }
    
    @Override
    default boolean isEmpty() {
        for (int i = 0; i < size(); i++) {
            ItemStack stack = getStack(i);
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    default ItemStack getStack(int slot) {
        return getItems().get(slot);
    }
    
    @Override
    default ItemStack removeStack(int slot, int count) {
        ItemStack result = Inventories.splitStack(getItems(), slot, count);
        if (!result.isEmpty()) {
            markDirty();
        }
        return result;
    }
    
    @Override
    default ItemStack removeStack(int slot) {
        return Inventories.removeStack(getItems(), slot);
    }
    
    @Override
    default void setStack(int slot, ItemStack stack) {
        getItems().set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) {
            stack.setCount(getMaxCountPerStack());
        }
        markDirty();
    }
    
    @Override
    default void clear() {
        getItems().clear();
    }
    
    @Override
    default void markDirty() {
        // Override in implementation
    }
    
    @Override
    default boolean canPlayerUse(net.minecraft.entity.player.PlayerEntity player) {
        return true;
    }
}
