package com.lazyconomy.screen;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.item.ModItems;
import com.lazyconomy.network.SetPricePacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class ShopChestScreen extends HandledScreen<ShopChestScreenHandler> {
    
    private static final Identifier TEXTURE = Identifier.of("textures/gui/container/generic_54.png");
    private static final int SHOP_SLOTS = 18;
    
    // GUI buttons for shop interaction
    private ButtonWidget[] buyButtons = new ButtonWidget[SHOP_SLOTS];
    private ButtonWidget[] setPriceButtons = new ButtonWidget[SHOP_SLOTS];
    
    public ShopChestScreen(ShopChestScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundHeight = 168; // Just slightly taller than standard chest
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }
    
    @Override
    protected void init() {
        super.init();
        titleX = (backgroundWidth - textRenderer.getWidth(title)) / 2;
        
        // Clear existing buttons
        this.clearChildren();
        
        int startX = (width - backgroundWidth) / 2;
        int startY = (height - backgroundHeight) / 2;
        
        // Add price setting button for owners (center of GUI)
        if (handler.isOwner() && handler.getBlockEntity() != null) {
            int priceButtonX = startX + backgroundWidth/2 - 30;
            int priceButtonY = startY + 72; // Between shop items and player inventory
            
            int currentPrice = handler.getBlockEntity().getShopPrice();
            String priceText = currentPrice == 0 ? "Set Price" : currentPrice + " coins";
            
            ButtonWidget priceButton = ButtonWidget.builder(
                Text.literal(priceText),
                button -> cycleShopPrice()
            )
            .dimensions(priceButtonX, priceButtonY, 60, 20)
            .build();
            
            this.addDrawableChild(priceButton);
        }
        
        // Add buy buttons for customers
        else if (!handler.isOwner()) {
            for (int i = 0; i < SHOP_SLOTS; i++) {
                final int slotIndex = i;
                int buttonX = startX + 8 + ((i % 9) * 18);
                int buttonY = startY + 36 + ((i / 9) * 18); // Two rows of buttons
                
                if (handler.getBlockEntity() != null) {
                    ItemStack shopItem = handler.getBlockEntity().getShopItem(slotIndex);
                    int shopPrice = handler.getBlockEntity().getShopPrice();
                    
                    // Only show buy button if there's an item and shop has a price
                    if (!shopItem.isEmpty() && shopPrice > 0) {
                        buyButtons[i] = ButtonWidget.builder(
                            Text.literal("Buy"), 
                            button -> attemptPurchase(slotIndex)
                        )
                        .dimensions(buttonX - 2, buttonY, 20, 12)
                        .build();
                        
                        // Check if player can afford it
                        int playerCoins = countPlayerCoins();
                        buyButtons[i].active = (playerCoins >= shopPrice);
                        
                        this.addDrawableChild(buyButtons[i]);
                    }
                }
            }
        }
    }
    
    private void cycleShopPrice() {
        if (handler.getBlockEntity() == null) return;
        
        int currentPrice = handler.getBlockEntity().getShopPrice();
        int newPrice;
        
        // Cycle price: 0 → 1 → 5 → 10 → 25 → 50 → 0
        if (currentPrice == 0) newPrice = 1;
        else if (currentPrice == 1) newPrice = 5;
        else if (currentPrice == 5) newPrice = 10;
        else if (currentPrice == 10) newPrice = 25;
        else if (currentPrice == 25) newPrice = 50;
        else newPrice = 0;
        
        // Send price update
        ClientPlayNetworking.send(new SetPricePacket(handler.getBlockEntity().getPos(), 0, newPrice));
        handler.getBlockEntity().setShopPrice(newPrice);
        
        // Send feedback message
        if (newPrice == 0) {
            sendMessage(Text.literal("Shop closed - no price set").formatted(Formatting.YELLOW));
        } else {
            sendMessage(Text.literal("Shop price set to " + newPrice + " coins per item").formatted(Formatting.GREEN));
        }
        
        // Refresh buttons
        this.init();
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        
        // Show helpful tooltips for price button
        if (handler.isOwner() && handler.getBlockEntity() != null) {
            int priceButtonX = (width - backgroundWidth) / 2 + backgroundWidth/2 - 30;
            int priceButtonY = (height - backgroundHeight) / 2 + 72;
            
            if (mouseX >= priceButtonX && mouseX <= priceButtonX + 60 && mouseY >= priceButtonY && mouseY <= priceButtonY + 20) {
                int currentPrice = handler.getBlockEntity().getShopPrice();
                String tooltip = "Click to change price (0→1→5→10→25→50→0)";
                context.drawTooltip(textRenderer, Text.literal(tooltip), mouseX, mouseY);
            }
        }
    }
    
    private void attemptPurchase(int slotIndex) {
        if (handler.getBlockEntity() == null) return;
        
        ItemStack shopItem = handler.getBlockEntity().getShopItem(slotIndex);
        int price = handler.getBlockEntity().getShopPrice();
        int playerCoins = countPlayerCoins();
        
        // Validation checks with user feedback
        if (shopItem.isEmpty()) {
            sendMessage(Text.literal("This slot is empty!").formatted(Formatting.RED));
            return;
        }
        
        if (price <= 0) {
            sendMessage(Text.literal("This item is not for sale!").formatted(Formatting.RED));
            return;
        }
        
        if (playerCoins < price) {
            sendMessage(Text.literal("You need " + price + " coins but only have " + playerCoins + "!").formatted(Formatting.RED));
            return;
        }
        
        // Attempt purchase
        if (handler.purchaseItem(slotIndex)) {
            sendMessage(Text.literal("Purchased " + shopItem.getName().getString() + " for " + price + " coins!").formatted(Formatting.GREEN));
            // Refresh the display
            this.init();
        } else {
            sendMessage(Text.literal("Purchase failed!").formatted(Formatting.RED));
        }
    }
    
    private void sendMessage(Text message) {
        if (client != null && client.player != null) {
            client.player.sendMessage(message, true); // Show in action bar
        }
    }
    
    
    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        
        // Draw standard chest background
        context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight);
        
        // Simple title and info
        if (handler.isOwner()) {
            context.drawText(textRenderer, Text.literal("Your Shop").formatted(Formatting.DARK_GREEN), 
                x + 8, y + 6, 4210752, false);
            context.drawText(textRenderer, Text.literal("Right-click items to set price").formatted(Formatting.GRAY), 
                x + 8, y + 54, 4210752, false);
        } else {
            String shopTitle = "Shop";
            if (handler.getBlockEntity() != null) {
                String ownerName = handler.getBlockEntity().getOwnerName();
                if (!ownerName.isEmpty()) {
                    shopTitle = ownerName + "'s Shop";
                }
            }
            context.drawText(textRenderer, Text.literal(shopTitle).formatted(Formatting.BLUE), 
                x + 8, y + 6, 4210752, false);
            
            // Add coin payment slot label
            context.drawText(textRenderer, Text.literal("Payment").formatted(Formatting.GRAY), 
                x + 146, y + 6, 4210752, false);
        }
        
        // Draw simple price tags
        drawPriceTags(context, x, y);
    }
    
    private void drawPriceTags(DrawContext context, int x, int y) {
        if (handler.getBlockEntity() == null) return;
        
        int shopPrice = handler.getBlockEntity().getShopPrice();
        
        if (shopPrice > 0) {
            // Show single price for all items in the center
            String priceText = "All items: " + shopPrice + " coins";
            int textWidth = textRenderer.getWidth(priceText);
            
            context.drawText(textRenderer, 
                Text.literal(priceText).formatted(Formatting.GOLD), 
                x + (backgroundWidth - textWidth) / 2, y + 72, 4210752, false);
        } else if (handler.isOwner()) {
            // Show "No price set" for owner when price is 0
            String noPrice = "Click button to set price";
            int textWidth = textRenderer.getWidth(noPrice);
            
            context.drawText(textRenderer, 
                Text.literal(noPrice).formatted(Formatting.GRAY), 
                x + (backgroundWidth - textWidth) / 2, y + 72, 4210752, false);
        }
    }
    
    private int countPlayerCoins() {
        if (handler.player == null) return 0;
        
        int coins = 0;
        
        // Count coins in player inventory
        for (int i = 0; i < handler.player.getInventory().size(); i++) {
            ItemStack stack = handler.player.getInventory().getStack(i);
            if (stack.getItem() == ModItems.ANCIENT_COIN) {
                coins += stack.getCount();
            }
        }
        
        // Add coins in payment slot
        if (handler.getBlockEntity() != null) {
            coins += handler.getBlockEntity().getCoinPaymentAmount();
        }
        
        return coins;
    }
    
    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // Just draw the player inventory label - keep it clean
        context.drawText(textRenderer, playerInventoryTitle, 
            playerInventoryTitleX, playerInventoryTitleY, 4210752, false);
            
        // Show coin count for customers
        if (!handler.isOwner()) {
            int coinCount = countPlayerCoins();
            String coinText = coinCount + " coins";
            context.drawText(textRenderer, 
                Text.literal(coinText).formatted(Formatting.GOLD), 
                backgroundWidth - 8 - textRenderer.getWidth(coinText), 6, 4210752, false);
        }
    }
}
