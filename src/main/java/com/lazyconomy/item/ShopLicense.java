package com.lazyconomy.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;

import java.util.List;

/**
 * Shop License - Required to create player shops
 * Different tiers allow different numbers of shops
 */
public class ShopLicense extends Item {
    
    public ShopLicense(Settings settings) {
        super(settings);
    }
    
    /**
     * Get the shop limit for a given license tier
     */
    public static int getShopLimit(int tier) {
        return switch (tier) {
            case 1 -> 3;   // Basic License: 3 shops
            case 2 -> 5;   // Advanced License: 5 shops
            case 3 -> 10;  // Professional License: 10 shops
            case 4 -> 15;  // Master License: 15 shops
            default -> 0;  // No license or invalid tier
        };
    }
    
    /**
     * Get the tier name for display
     */
    public static String getTierName(int tier) {
        return switch (tier) {
            case 1 -> "Basic";
            case 2 -> "Advanced";
            case 3 -> "Professional";
            case 4 -> "Master";
            default -> "Invalid";
        };
    }
    
    /**
     * Get the tier from an ItemStack
     */
    public static int getTier(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ShopLicense)) {
            return 0;
        }
        
        NbtCompound nbt = stack.getOrDefault(net.minecraft.component.DataComponentTypes.CUSTOM_DATA, net.minecraft.component.type.NbtComponent.DEFAULT).copyNbt();
        return nbt.getInt("ShopLicenseTier");
    }
    
    /**
     * Create a shop license of a specific tier
     */
    public static ItemStack createLicense(int tier) {
        ItemStack license = new ItemStack(ModItems.SHOP_LICENSE);
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("ShopLicenseTier", tier);
        license.set(net.minecraft.component.DataComponentTypes.CUSTOM_DATA, net.minecraft.component.type.NbtComponent.of(nbt));
        
        // Set custom name based on tier
        license.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, 
            Text.literal(getTierName(tier) + " Shop License").formatted(getTierFormatting(tier)));
        
        return license;
    }
    
    /**
     * Get formatting color for tier
     */
    private static Formatting getTierFormatting(int tier) {
        return switch (tier) {
            case 1 -> Formatting.GREEN;
            case 2 -> Formatting.BLUE;
            case 3 -> Formatting.LIGHT_PURPLE;
            case 4 -> Formatting.GOLD;
            default -> Formatting.GRAY;
        };
    }
    
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        
        int tier = getTier(stack);
        if (tier > 0) {
            int limit = getShopLimit(tier);
            tooltip.add(Text.literal("Allows creation of up to " + limit + " shops")
                .formatted(Formatting.GOLD));
            tooltip.add(Text.literal("Tier: " + getTierName(tier))
                .formatted(getTierFormatting(tier)));
        }
        
        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Hold with a sign and sneak + right-click chest").formatted(Formatting.GRAY));
        tooltip.add(Text.literal("Obtained from Librarian trades").formatted(Formatting.BLUE));
    }
    
    @Override
    public boolean hasGlint(ItemStack stack) {
        return true; // Give it an enchanted appearance
    }
    
    // Remove override since the method signature changed in newer versions
    public Rarity getRarity(ItemStack stack) {
        int tier = getTier(stack);
        return switch (tier) {
            case 1 -> Rarity.UNCOMMON;  // Yellow name
            case 2 -> Rarity.RARE;      // Aqua name
            case 3, 4 -> Rarity.EPIC;   // Light purple name
            default -> Rarity.COMMON;
        };
    }
}
