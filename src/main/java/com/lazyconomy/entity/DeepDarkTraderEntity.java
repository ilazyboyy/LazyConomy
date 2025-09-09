package com.lazyconomy.entity;

import com.lazyconomy.item.ModItems;
import com.lazyconomy.villager.ModVillagers;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerData;
import net.minecraft.world.World;

/**
 * Deep Dark Trader - A special villager that spawns in Deep Dark biomes
 * Trades Ancient Coins for exclusive high-value items
 */
public class DeepDarkTraderEntity extends VillagerEntity {
    
    public DeepDarkTraderEntity(EntityType<? extends VillagerEntity> entityType, World world) {
        super(entityType, world);
        // Set as Banker profession (reusing existing profession for trades)
        this.setVillagerData(this.getVillagerData().withProfession(ModVillagers.BANKER));
    }
    
    @Override
    public void reinitializeBrain(net.minecraft.server.world.ServerWorld world) {
        // Call super FIRST to initialize proper villager AI/brain
        super.reinitializeBrain(world);
        
        // THEN ensure our custom trades are maintained
        if (this.getOffers().isEmpty()) {
            this.fillRecipes();
        }
    }
    
    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient) {
            // Server side - ensure trades are populated
            if (this.getOffers().isEmpty()) {
                this.fillRecipes();
            }
        }
        
        // Call parent interaction (opens trading GUI)
        return super.interactMob(player, hand);
    }
    
    @Override
    protected void fillRecipes() {
        // Clear any existing trades
        this.getOffers().clear();
        
        // Deep Dark Traders offer high-level trades immediately
        addDeepDarkTrades();
    }
    
    private void addDeepDarkTrades() {
        // High-value trades for the dangerous Deep Dark biome
        
        // Rare survival items
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 12),
            new ItemStack(Items.TOTEM_OF_UNDYING),
            3, 20, 0.05f
        ));
        
        // Elytra for exploration
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 25),
            new ItemStack(Items.ELYTRA),
            2, 30, 0.05f
        ));
        
        // Netherite gear
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 35),
            new ItemStack(Items.NETHERITE_CHESTPLATE),
            2, 40, 0.05f
        ));
        
        // Ultimate treasure
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 60),
            new ItemStack(Items.NETHER_STAR),
            1, 100, 0.05f
        ));
        
        // Bulk food for deep exploration
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 8),
            new ItemStack(Items.GOLDEN_APPLE, 16),
            8, 10, 0.05f
        ));
    }
    
    @Override
    public Text getDisplayName() {
        return Text.translatable("entity.lazyconomy.deep_dark_trader");
    }
    
    @Override
    public Text getName() {
        return Text.translatable("entity.lazyconomy.deep_dark_trader");
    }
}
