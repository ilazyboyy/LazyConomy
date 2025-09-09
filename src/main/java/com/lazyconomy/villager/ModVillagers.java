package com.lazyconomy.villager;

import com.google.common.collect.ImmutableSet;
import com.lazyconomy.LazyConomy;
import com.lazyconomy.item.ModItems;
import com.lazyconomy.item.ShopLicense;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.villager.VillagerProfessionBuilder;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvents;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;
import net.minecraft.util.Identifier;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.VillagerProfession;
import net.minecraft.village.VillagerType;
import net.minecraft.world.poi.PointOfInterestType;
import java.util.Optional;
import com.lazyconomy.block.ModBlocks;

public class ModVillagers {
    
    // POI and Profession declarations
    public static PointOfInterestType BANKER_POI;
    public static VillagerProfession BANKER;
    
    // Initialize POI and Profession in proper order
    static {
        // Step 1: Register POI first
        LazyConomy.LOGGER.info("🔍 Step 1: Registering Banker POI...");
        BANKER_POI = PointOfInterestHelper.register(
            LazyConomy.id("banker_poi"), 
            1, // validRange
            1, // maxTickets
            ImmutableSet.of(ModBlocks.BANKER_WORKSTATION.getDefaultState())
        );
        LazyConomy.LOGGER.info("🔍 POI registered successfully: " + BANKER_POI);
        
        // Step 2: Register Profession after POI is ready
        LazyConomy.LOGGER.info("🔍 Step 2: Registering Banker Profession...");
        BANKER = Registry.register(
            Registries.VILLAGER_PROFESSION, 
            LazyConomy.id("banker"),
            VillagerProfessionBuilder.create()
                .id(LazyConomy.id("banker"))
                .workstation(RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, LazyConomy.id("banker_poi")))
                .workSound(SoundEvents.ENTITY_VILLAGER_WORK_LIBRARIAN)
                .build()
        );
        LazyConomy.LOGGER.info("🔍 Profession registered successfully: " + BANKER);
    }
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Registering Banker villager profession...");
        
        // Just verify registration worked - we use BankerVillagerEntity for trades now
        LazyConomy.LOGGER.info("🏢 Banker POI registered: " + BANKER_POI);
        LazyConomy.LOGGER.info("👨‍💼 Banker profession registered: " + BANKER);
        LazyConomy.LOGGER.info("🧱 Banker workstation block: " + ModBlocks.BANKER_WORKSTATION);
        
        // Note: Trade registration disabled - using BankerVillagerEntity instead
        // Note: Shop chest trades disabled - using simple shop chest block for now
        
        // Register Shop License trades with Librarians
        registerShopLicenseTrades();
    }
    
    /* Disabled - using BankerVillagerEntity for trades now
    private static void registerBankerTrades() {
        // Level 1 (Novice) - Basic valuable items
        TradeOfferHelper.registerVillagerOffers(BANKER, 1, factories -> {
            // 8 coins -> 16 Golden Apples
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 8),
                new ItemStack(Items.GOLDEN_APPLE, 16)
            ));
            
            // 6 coins -> 32 Cooked Beef
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 6),
                new ItemStack(Items.COOKED_BEEF, 32)
            ));
            
            // 10 coins -> 64 Arrows
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 10),
                new ItemStack(Items.ARROW, 64)
            ));
        });
        
        // Level 2 (Apprentice) - Better gear and enchanted books
        TradeOfferHelper.registerVillagerOffers(BANKER, 2, factories -> {
            // 15 coins -> Diamond Sword
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 15),
                new ItemStack(Items.DIAMOND_SWORD)
            ));
            
            // 12 coins -> Diamond Pickaxe
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 12),
                new ItemStack(Items.DIAMOND_PICKAXE)
            ));
            
            // 20 coins -> Enchanted Book (Unbreaking III)
            ItemStack unbreakingBook = new ItemStack(Items.ENCHANTED_BOOK);
            // Note: In a real implementation, you'd add the enchantment here
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 20),
                unbreakingBook
            ));
        });
        
        // Level 3 (Journeyman) - High-value items
        TradeOfferHelper.registerVillagerOffers(BANKER, 3, factories -> {
            // 25 coins -> Elytra
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 25),
                new ItemStack(Items.ELYTRA)
            ));
            
            // 30 coins -> Totem of Undying
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 30),
                new ItemStack(Items.TOTEM_OF_UNDYING)
            ));
            
            // 18 coins -> 8 Ender Pearls
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 18),
                new ItemStack(Items.ENDER_PEARL, 8)
            ));
        });
        
        // Level 4 (Expert) - Netherite and rare enchanted books
        TradeOfferHelper.registerVillagerOffers(BANKER, 4, factories -> {
            // 40 coins -> Netherite Sword
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 40),
                new ItemStack(Items.NETHERITE_SWORD)
            ));
            
            // 35 coins -> Netherite Pickaxe
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 35),
                new ItemStack(Items.NETHERITE_PICKAXE)
            ));
            
            // 45 coins -> Netherite Chestplate
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 45),
                new ItemStack(Items.NETHERITE_CHESTPLATE)
            ));
        });
        
        // Level 5 (Master) - Ultimate trades
        TradeOfferHelper.registerVillagerOffers(BANKER, 5, factories -> {
            // 60 coins -> Full Netherite Armor Set (as separate items)
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 60),
                new ItemStack(Items.NETHERITE_HELMET)
            ));
            
            // 50 coins -> Mending Book
            ItemStack mendingBook = new ItemStack(Items.ENCHANTED_BOOK);
            // Note: In a real implementation, you'd add Mending enchantment here
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 50),
                mendingBook
            ));
            
            // 80 coins -> Nether Star
            factories.add(new SimpleTradeFactory(
                new ItemStack(ModItems.ANCIENT_COIN, 80),
                new ItemStack(Items.NETHER_STAR)
            ));
        });
    }
    */
    
    /* Disabled - using simple shop chest block for now
    private static void registerShopChestTrades() {
        // Add Shop Chest trades to Librarian (Level 4 - Expert)
        // 12 emeralds + 1 book -> 1 Shop Chest
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.LIBRARIAN, 4, factories -> {
            factories.add(new VanillaTradeFactory(
                new ItemStack(Items.EMERALD, 12),
                new ItemStack(Items.BOOK, 1),
                new ItemStack(ModBlocks.SHOP_CHEST_BLOCK, 1)
            ));
        });
        
        // Add Shop Chest trades to Cartographer (Level 3 - Journeyman)  
        // 10 emeralds + 1 paper -> 1 Shop Chest
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.CARTOGRAPHER, 3, factories -> {
            factories.add(new VanillaTradeFactory(
                new ItemStack(Items.EMERALD, 10),
                new ItemStack(Items.PAPER, 1),
                new ItemStack(ModBlocks.SHOP_CHEST_BLOCK, 1)
            ));
        });
        
        // Add Shop Chest trades to Mason (Level 4 - Expert)
        // 8 emeralds + 4 smooth stone -> 1 Shop Chest  
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.MASON, 4, factories -> {
            factories.add(new VanillaTradeFactory(
                new ItemStack(Items.EMERALD, 8),
                new ItemStack(Items.SMOOTH_STONE, 4),
                new ItemStack(ModBlocks.SHOP_CHEST_BLOCK, 1)
            ));
        });
    }
    */
    
    // Simple trade factory that only accepts coins as input
    private static class SimpleTradeFactory implements TradeOffers.Factory {
        private final ItemStack input;
        private final ItemStack output;
        
        public SimpleTradeFactory(ItemStack input, ItemStack output) {
            this.input = input;
            this.output = output;
        }
        
        @Override
        public TradeOffer create(net.minecraft.entity.Entity entity, net.minecraft.util.math.random.Random random) {
            LazyConomy.LOGGER.info("Creating Banker trade: {} -> {}", input, output);
            return new TradeOffer(
                new TradedItem(input.getItem(), input.getCount()),
                output,
                12, // maxUses
                5,  // experience
                0.05f // multiplier
            );
        }
    }
    
    /**
     * Register Shop License trades with Librarians
     */
    private static void registerShopLicenseTrades() {
        LazyConomy.LOGGER.info("Registering Shop License trades with Librarians...");
        
        // Level 1: Basic Shop License (3 shops) - 5 emeralds + 2 books
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.LIBRARIAN, 1, factories -> {
            factories.add(new VanillaTradeFactory(
                new ItemStack(Items.EMERALD, 5),
                new ItemStack(Items.BOOK, 2),
                ShopLicense.createLicense(1),
                8, 2, 0.02f
            ));
        });
        
        // Level 2: Advanced Shop License (5 shops) - 10 emeralds + Basic License
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.LIBRARIAN, 2, factories -> {
            factories.add(new VanillaTradeFactory(
                new ItemStack(Items.EMERALD, 10),
                ShopLicense.createLicense(1), // Requires basic license
                ShopLicense.createLicense(2),
                6, 5, 0.02f
            ));
        });
        
        // Level 3: Professional Shop License (10 shops) - 15 emeralds + 1 Ancient Coin
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.LIBRARIAN, 3, factories -> {
            factories.add(new VanillaTradeFactory(
                new ItemStack(Items.EMERALD, 15),
                new ItemStack(ModItems.ANCIENT_COIN, 1),
                ShopLicense.createLicense(3),
                4, 10, 0.02f
            ));
        });
        
        // Level 4: Master Shop License (15 shops) - 25 emeralds + 5 Ancient Coins
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.LIBRARIAN, 4, factories -> {
            factories.add(new VanillaTradeFactory(
                new ItemStack(Items.EMERALD, 25),
                new ItemStack(ModItems.ANCIENT_COIN, 5),
                ShopLicense.createLicense(4),
                2, 20, 0.02f
            ));
        });
        
        LazyConomy.LOGGER.info("Shop License trades registered successfully!");
    }
    
    // Trade factory for vanilla villager trades (emeralds + item -> output)
    private static class VanillaTradeFactory implements TradeOffers.Factory {
        private final ItemStack firstInput;
        private final ItemStack secondInput;
        private final ItemStack output;
        private final int maxUses;
        private final int experience;
        private final float multiplier;
        
        public VanillaTradeFactory(ItemStack firstInput, ItemStack secondInput, ItemStack output, int maxUses, int experience, float multiplier) {
            this.firstInput = firstInput;
            this.secondInput = secondInput;
            this.output = output;
            this.maxUses = maxUses;
            this.experience = experience;
            this.multiplier = multiplier;
        }
        
        @Override
        public TradeOffer create(net.minecraft.entity.Entity entity, net.minecraft.util.math.random.Random random) {
            return new TradeOffer(
                new TradedItem(firstInput.getItem(), firstInput.getCount()),
                Optional.of(new TradedItem(secondInput.getItem(), secondInput.getCount())),
                output,
                maxUses,
                experience,
                multiplier
            );
        }
    }
}
