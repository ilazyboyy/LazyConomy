package com.lazyconomy.client;

import com.lazyconomy.block.ShopChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

public class ShopChestBlockEntityRenderer implements BlockEntityRenderer<ShopChestBlockEntity> {
    
    private final ItemRenderer itemRenderer;
    
    public ShopChestBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }
    
    @Override
    public void render(ShopChestBlockEntity blockEntity, float tickDelta, MatrixStack matrices, 
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        
        if (blockEntity == null) {
            return;
        }
        
        // Get the first non-empty item from the shop (if shop has a price set)
        ItemStack displayItem = ItemStack.EMPTY;
        int shopPrice = blockEntity.getShopPrice();
        
        if (shopPrice > 0) {
            for (int i = 0; i < 18; i++) { // Check first 18 slots for items for sale
                ItemStack shopItem = blockEntity.getShopItem(i);
                if (!shopItem.isEmpty()) {
                    displayItem = shopItem;
                    break;
                }
            }
        }
        
        // Only render if there's an item to display
        if (displayItem.isEmpty()) {
            return;
        }
        
        matrices.push();
        
        // Position above the chest center
        matrices.translate(0.5, 1.3, 0.5);
        
        // Rotate the item slowly for a nice effect
        long time = blockEntity.getWorld() != null ? blockEntity.getWorld().getTime() : 0;
        float rotation = (time + tickDelta) * 2.0f; // 2 degrees per tick
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));
        
        // Scale the item to make it more visible
        matrices.scale(0.8f, 0.8f, 0.8f);
        
        // Render the item
        this.itemRenderer.renderItem(displayItem, ModelTransformationMode.GROUND, 
                                   light, overlay, matrices, vertexConsumers, 
                                   blockEntity.getWorld(), 0);
        
        matrices.pop();
    }
    
    @Override
    public boolean rendersOutsideBoundingBox(ShopChestBlockEntity blockEntity) {
        // Return true since we render above the block bounds
        return true;
    }
}
