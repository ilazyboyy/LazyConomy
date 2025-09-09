package com.lazyconomy.entity;

import com.lazyconomy.item.ModItems;
import com.lazyconomy.villager.ModVillagers;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerData;
import net.minecraft.village.VillagerProfession;
import net.minecraft.village.VillagerType;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

/**
 * Custom Banker villager that extends VillagerEntity with fixed Ancient Coin trades.
 * This bypasses the complex profession/POI system by directly controlling trade generation.
 */
public class BankerVillagerEntity extends VillagerEntity {
    
    public BankerVillagerEntity(EntityType<? extends VillagerEntity> entityType, World world) {
        super(entityType, world);
        // Set as Banker profession immediately
        this.setVillagerData(this.getVillagerData().withProfession(ModVillagers.BANKER));
    }
    
    @Override
    public void setVillagerData(VillagerData villagerData) {
        // Always maintain our Banker profession
        VillagerData bankerData = villagerData.withProfession(ModVillagers.BANKER);
        super.setVillagerData(bankerData);
    }
    
    @Override
    public boolean canRefreshTrades() {
        // Prevent vanilla trade refreshing that might interfere with our custom trades
        return false;
    }
    
    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient) {
            // Server side - ensure trades are populated
            if (this.getOffers().isEmpty()) {
                this.fillRecipes();
            }
            
            // Debug logging
            String professionName = this.getVillagerData().getProfession().toString();
            int tradeCount = this.getOffers().size();
            System.out.println("🏦 CUSTOM BANKER INTERACTION - Profession: " + professionName + ", Trades: " + tradeCount);
            
            // Force profession to stay as Banker
            if (!this.getVillagerData().getProfession().equals(ModVillagers.BANKER)) {
                this.setVillagerData(this.getVillagerData().withProfession(ModVillagers.BANKER));
                System.out.println("🏦 FIXED profession back to Banker");
            }
        }
        
        // Call parent interaction (opens trading GUI)
        return super.interactMob(player, hand);
    }
    
    @Override
    public void reinitializeBrain(net.minecraft.server.world.ServerWorld world) {
        // Call super FIRST to initialize proper villager AI/brain
        super.reinitializeBrain(world);
        
        // THEN ensure our custom trades are maintained
        if (this.getOffers().isEmpty()) {
            this.fillRecipes();
        }
        
        // Brain reinitialized with AI and trades
    }
    
    @Override
    protected void fillRecipes() {
        // Clear any existing trades
        this.getOffers().clear();
        
        VillagerData villagerData = this.getVillagerData();
        int level = villagerData.getLevel();
        
        // Add trades based on level
        switch (level) {
            case 1: // Novice
                addLevel1Trades();
                break;
            case 2: // Apprentice  
                addLevel1Trades();
                addLevel2Trades();
                break;
            case 3: // Journeyman
                addLevel1Trades();
                addLevel2Trades();
                addLevel3Trades();
                break;
            case 4: // Expert
                addLevel1Trades();
                addLevel2Trades();
                addLevel3Trades();
                addLevel4Trades();
                break;
            case 5: // Master
                addLevel1Trades();
                addLevel2Trades();
                addLevel3Trades();
                addLevel4Trades();
                addLevel5Trades();
                break;
            default:
                addLevel1Trades();
                break;
        }
    }
    
    private void addLevel1Trades() {
        // Level 1: Basic supplies
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 6),
            new ItemStack(Items.COOKED_BEEF, 32),
            12, 5, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 8),
            new ItemStack(Items.GOLDEN_APPLE, 16),
            12, 5, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 10),
            new ItemStack(Items.ARROW, 64),
            12, 5, 0.05f
        ));
    }
    
    private void addLevel2Trades() {
        // Level 2: Diamond tools and enchanted books
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 15),
            new ItemStack(Items.DIAMOND_SWORD),
            8, 10, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 12),
            new ItemStack(Items.DIAMOND_PICKAXE),
            8, 10, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 20),
            new ItemStack(Items.ENCHANTED_BOOK), // TODO: Add specific enchantments
            6, 15, 0.05f
        ));
    }
    
    private void addLevel3Trades() {
        // Level 3: Rare items
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 35),
            new ItemStack(Items.ELYTRA),
            3, 20, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 25),
            new ItemStack(Items.TOTEM_OF_UNDYING),
            4, 20, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 18),
            new ItemStack(Items.ENDER_PEARL, 8),
            6, 15, 0.05f
        ));
    }
    
    private void addLevel4Trades() {
        // Level 4: Netherite gear
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 45),
            new ItemStack(Items.NETHERITE_SWORD),
            2, 30, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 40),
            new ItemStack(Items.NETHERITE_PICKAXE),
            2, 30, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 50),
            new ItemStack(Items.NETHERITE_CHESTPLATE),
            2, 30, 0.05f
        ));
    }
    
    private void addLevel5Trades() {
        // Level 5: Ultimate items
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 30),
            new ItemStack(Items.ENCHANTED_BOOK), // Mending book - TODO: specify mending
            3, 50, 0.05f
        ));
        
        this.getOffers().add(new TradeOffer(
            new TradedItem(ModItems.ANCIENT_COIN, 80),
            new ItemStack(Items.NETHER_STAR),
            1, 100, 0.05f
        ));
    }
    
    // Allow leveling up through trades (removing @Override as method may not exist in 1.21.1)
    public boolean canLevelUp() {
        return true;
    }
    
    @Override
    public Text getDisplayName() {
        return Text.translatable("entity.lazyconomy.banker_villager");
    }
    
    @Override
    public Text getName() {
        return Text.translatable("entity.lazyconomy.banker_villager");
    }
}
