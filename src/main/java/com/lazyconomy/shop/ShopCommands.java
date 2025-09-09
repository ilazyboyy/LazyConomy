package com.lazyconomy.shop;

import com.lazyconomy.item.ModItems;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.Map;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * Commands for managing player shops
 */
public class ShopCommands {
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(literal("shop")
            .then(literal("create")
                .executes(ShopCommands::createShopInfo))
            .then(literal("list")
                .executes(ShopCommands::listPlayerShops))
            .then(literal("info")
                .then(argument("id", IntegerArgumentType.integer(1))
                    .executes(ShopCommands::showShopInfo)))
            .then(literal("remove")
                .then(argument("id", IntegerArgumentType.integer(1))
                    .executes(ShopCommands::removeShop)))
            .then(literal("collect")
                .then(argument("id", IntegerArgumentType.integer(1))
                    .executes(ShopCommands::collectCoins)))
            .then(literal("admin")
                .requires(source -> source.hasPermissionLevel(2))
                .then(literal("list")
                    .executes(ShopCommands::listAllShops))
                .then(literal("cleanup")
                    .executes(ShopCommands::cleanupShops)))
            .executes(ShopCommands::showHelp));
    }
    
    private static int showHelp(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        
        source.sendFeedback(() -> Text.literal("=== Shop Commands ===").formatted(Formatting.GOLD), false);
        source.sendFeedback(() -> Text.literal("/shop create - How to create a shop").formatted(Formatting.YELLOW), false);
        source.sendFeedback(() -> Text.literal("/shop list - List your shops").formatted(Formatting.YELLOW), false);
        source.sendFeedback(() -> Text.literal("/shop info <id> - Show shop details").formatted(Formatting.YELLOW), false);
        source.sendFeedback(() -> Text.literal("/shop remove <id> - Remove your shop").formatted(Formatting.YELLOW), false);
        source.sendFeedback(() -> Text.literal("/shop collect <id> - Collect coins from shop").formatted(Formatting.YELLOW), false);
        
        if (source.hasPermissionLevel(2)) {
            source.sendFeedback(() -> Text.literal("/shop admin list - List all shops").formatted(Formatting.RED), false);
            source.sendFeedback(() -> Text.literal("/shop admin cleanup - Clean invalid shops").formatted(Formatting.RED), false);
        }
        
        return 1;
    }
    
    private static int createShopInfo(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        
        source.sendFeedback(() -> Text.literal("=== How to Create a Shop ===").formatted(Formatting.GOLD), false);
        source.sendFeedback(() -> Text.literal("1. Place a chest and fill it with items to sell").formatted(Formatting.YELLOW), false);
        source.sendFeedback(() -> Text.literal("2. Hold any wooden sign and sneak + right-click the chest").formatted(Formatting.YELLOW), false);
        source.sendFeedback(() -> Text.literal("3. Your shop will be created with default pricing").formatted(Formatting.YELLOW), false);
        source.sendFeedback(() -> Text.literal("4. Customers can left-click to buy, you can right-click to manage").formatted(Formatting.GRAY), false);
        
        return 1;
    }
    
    private static int listPlayerShops(CommandContext<ServerCommandSource> context) {
        try {
            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
            ShopManager shopManager = ShopManager.getInstance();
        
        Map<BlockPos, Shop> playerShops = shopManager.getPlayerShops(player.getUuid());
        
        if (playerShops.isEmpty()) {
            context.getSource().sendFeedback(() -> Text.literal("You don't own any shops.").formatted(Formatting.YELLOW), false);
            context.getSource().sendFeedback(() -> Text.literal("Use /shop create to learn how to make one!").formatted(Formatting.GRAY), false);
            return 0;
        }
        
        context.getSource().sendFeedback(() -> Text.literal("=== Your Shops ===").formatted(Formatting.GOLD), false);
        
        for (Shop shop : playerShops.values()) {
            BlockPos pos = shop.getLocation();
            Text locationText = Text.literal("(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")")
                .formatted(Formatting.AQUA)
                .styled(style -> style
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tp " + pos.getX() + " " + pos.getY() + " " + pos.getZ()))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Click to teleport"))));
            
            Text shopInfo = Text.literal("Shop #" + shop.getId() + " ")
                .formatted(Formatting.YELLOW)
                .append(locationText);
            
            context.getSource().sendFeedback(() -> shopInfo, false);
            context.getSource().sendFeedback(() -> Text.literal("  Product: " + shop.getProduct().getName().getString() + 
                " | Price: " + shop.getBuyPrice() + " coins | Stock: " + shop.getStock()).formatted(Formatting.WHITE), false);
            
            // Note: Coin balance tracking not yet implemented in Shop class
            // TODO: Add coin balance feature
        }
        
            return playerShops.size();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendError(Text.literal("This command can only be used by players."));
            return 0;
        }
    }
    
    private static int showShopInfo(CommandContext<ServerCommandSource> context) {
        try {
            int shopId = IntegerArgumentType.getInteger(context, "id");
            ShopManager shopManager = ShopManager.getInstance();
            Shop shop = shopManager.getShop(shopId);
            
            if (shop == null) {
                context.getSource().sendError(Text.literal("Shop #" + shopId + " not found."));
                return 0;
            }
            
            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        boolean isOwner = shop.getOwnerId().equals(player.getUuid());
        
        BlockPos pos = shop.getLocation();
        Text locationText = Text.literal("(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")")
            .formatted(Formatting.AQUA)
            .styled(style -> style
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tp " + pos.getX() + " " + pos.getY() + " " + pos.getZ()))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Click to teleport"))));
        
        context.getSource().sendFeedback(() -> Text.literal("=== Shop #" + shop.getId() + " ===").formatted(Formatting.GOLD), false);
        context.getSource().sendFeedback(() -> Text.literal("Owner: " + shop.getOwnerName()).formatted(Formatting.YELLOW), false);
        context.getSource().sendFeedback(() -> Text.literal("Location: ").formatted(Formatting.GRAY).append(locationText), false);
        context.getSource().sendFeedback(() -> Text.literal("Product: " + shop.getProduct().getName().getString()).formatted(Formatting.WHITE), false);
        context.getSource().sendFeedback(() -> Text.literal("Buy Price: " + shop.getBuyPrice() + " Ancient Coins").formatted(Formatting.GREEN), false);
        context.getSource().sendFeedback(() -> Text.literal("Stock: " + shop.getStock() + " items").formatted(Formatting.AQUA), false);
        
        if (isOwner) {
            // Note: Coin balance tracking not yet implemented in Shop class
            // TODO: Add coin balance feature
        }
        
            return 1;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendError(Text.literal("This command can only be used by players."));
            return 0;
        }
    }
    
    private static int removeShop(CommandContext<ServerCommandSource> context) {
        try {
            int shopId = IntegerArgumentType.getInteger(context, "id");
            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ShopManager shopManager = ShopManager.getInstance();
        
        Shop shop = shopManager.getShop(shopId);
        if (shop == null) {
            context.getSource().sendError(Text.literal("Shop #" + shopId + " not found."));
            return 0;
        }
        
        if (!shop.getOwnerId().equals(player.getUuid())) {
            context.getSource().sendError(Text.literal("You don't own shop #" + shopId + "."));
            return 0;
        }
        
        // Note: Coin collection not implemented in current Shop class
        // TODO: Add coin balance tracking
        
        shopManager.removeShop(shop);
        context.getSource().sendFeedback(() -> Text.literal("Shop #" + shopId + " removed successfully.").formatted(Formatting.GREEN), false);
        
            return 1;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendError(Text.literal("This command can only be used by players."));
            return 0;
        }
    }
    
    private static int collectCoins(CommandContext<ServerCommandSource> context) {
        try {
            int shopId = IntegerArgumentType.getInteger(context, "id");
            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ShopManager shopManager = ShopManager.getInstance();
        
        Shop shop = shopManager.getShop(shopId);
        if (shop == null) {
            context.getSource().sendError(Text.literal("Shop #" + shopId + " not found."));
            return 0;
        }
        
        if (!shop.getOwnerId().equals(player.getUuid())) {
            context.getSource().sendError(Text.literal("You don't own shop #" + shopId + "."));
            return 0;
        }
        
        // Note: Coin collection not implemented in current Shop class
        context.getSource().sendFeedback(() -> Text.literal("Coin collection feature not yet implemented.").formatted(Formatting.YELLOW), false);
            return 0;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendError(Text.literal("This command can only be used by players."));
            return 0;
        }
    }
    
    private static int listAllShops(CommandContext<ServerCommandSource> context) {
        ShopManager shopManager = ShopManager.getInstance();
        Map<BlockPos, Shop> allShops = shopManager.getAllShops();
        
        if (allShops.isEmpty()) {
            context.getSource().sendFeedback(() -> Text.literal("No shops exist.").formatted(Formatting.YELLOW), false);
            return 0;
        }
        
        context.getSource().sendFeedback(() -> Text.literal("=== All Shops ===").formatted(Formatting.RED), false);
        
        for (Shop shop : allShops.values()) {
            BlockPos pos = shop.getLocation();
            context.getSource().sendFeedback(() -> Text.literal("Shop #" + shop.getId() + " - " + shop.getOwnerName() + 
                " at (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")").formatted(Formatting.WHITE), false);
        }
        
        return allShops.size();
    }
    
    private static int cleanupShops(CommandContext<ServerCommandSource> context) {
        ShopManager shopManager = ShopManager.getInstance();
        int sizeBefore = shopManager.getAllShops().size();
        
        shopManager.cleanupInvalidShops();
        
        int sizeAfter = shopManager.getAllShops().size();
        int cleaned = sizeBefore - sizeAfter;
        
        context.getSource().sendFeedback(() -> Text.literal("Cleaned up " + cleaned + " invalid shops.").formatted(Formatting.GREEN), false);
        
        return cleaned;
    }
}
