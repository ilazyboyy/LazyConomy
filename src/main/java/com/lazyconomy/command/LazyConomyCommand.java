package com.lazyconomy.command;

import com.lazyconomy.item.ModItems;
import com.lazyconomy.villager.ModVillagers;
import com.lazyconomy.block.ModBlocks;
import com.lazyconomy.entity.ModEntities;
import com.lazyconomy.entity.BankerVillagerEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.village.VillagerData;
import net.minecraft.village.VillagerType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import com.lazyconomy.block.ModBlocks;
import com.lazyconomy.world.DeepDarkTraderSpawning;

import java.util.concurrent.CompletableFuture;
import java.util.List;

public class LazyConomyCommand {
    
    private static final SuggestionProvider<ServerCommandSource> HELP_SUGGESTIONS = 
        (context, builder) -> CommandSource.suggestMatching(
            new String[]{"shop", "banker", "trade", "coins", "makebanker", "spawnbanker", "debugpoi", "testnatural", "makelibrarian", "spawndeeptrader"}, builder);
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("lazycon")
            .executes(LazyConomyCommand::showMainHelp)
            .then(CommandManager.argument("topic", StringArgumentType.word())
                .suggests(HELP_SUGGESTIONS)
                .executes(LazyConomyCommand::showSpecificHelp)));
    }
    
    private static int showMainHelp(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        
        // Header
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("═══════════════════════════════════════")
            .formatted(Formatting.GOLD, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("    🏛️ LazyConomy Help System 💰")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("═══════════════════════════════════════")
            .formatted(Formatting.GOLD, Formatting.BOLD), false);
        
        source.sendFeedback(() -> Text.literal("Welcome to the Ancient Coin economy system!")
            .formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        // Commands section
        source.sendFeedback(() -> Text.literal("📚 Available Help Topics:")
            .formatted(Formatting.AQUA, Formatting.BOLD), false);
        
        sendClickableHelp(source, "/lazycon coins", "Learn about Ancient Coins and how to find them", "coins");
        sendClickableHelp(source, "/lazycon shop", "How to set up and use Shop Chests for trading", "shop");
        source.sendFeedback(() -> Text.literal("      🆕 /shop").formatted(Formatting.DARK_GREEN)
            .append(Text.literal(" - Manage player chest shops").formatted(Formatting.GRAY)), false);
        sendClickableHelp(source, "/lazycon banker", "Trading with the Banker villager", "banker");
        sendClickableHelp(source, "/lazycon makebanker", "Convert nearby villagers to Bankers", "makebanker");
        sendClickableHelp(source, "/lazycon spawnbanker", "Spawn a new Banker villager", "spawnbanker");
        sendClickableHelp(source, "/lazycon spawndeeptrader", "Manually spawn a Deep Dark Trader (also spawn naturally in Deep Dark biomes)", "spawndeeptrader");
        sendClickableHelp(source, "/lazycon trade", "Complete trading guide and economy tips", "trade");
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("💡 Tip: Click any command above for detailed help!")
            .formatted(Formatting.GRAY, Formatting.ITALIC), false);
        
        return 1;
    }
    
    private static int showSpecificHelp(CommandContext<ServerCommandSource> context) {
        String topic = StringArgumentType.getString(context, "topic").toLowerCase();
        ServerCommandSource source = context.getSource();
        
        switch (topic) {
            case "coins" -> showCoinsHelp(source);
            case "shop" -> showShopHelp(source);  
            case "banker" -> showBankerHelp(source);
            case "trade" -> showTradeHelp(source);
            case "makebanker" -> makeBankerCommand(source);
            case "spawnbanker" -> spawnBankerCommand(source);
            case "debugpoi" -> debugPOICommand(source);
            case "testnatural" -> testNaturalCommand(source);
            case "makelibrarian" -> makeLibrarianBankerCommand(source);
            case "spawndeeptrader" -> spawnDeepDarkTraderCommand(source);
            default -> {
                source.sendFeedback(() -> Text.literal("❌ Unknown help topic: " + topic)
                    .formatted(Formatting.RED), false);
                source.sendFeedback(() -> Text.literal("Available topics: coins, shop, banker, trade")
                    .formatted(Formatting.GRAY), false);
                return 0;
            }
        }
        
        return 1;
    }
    
    private static void showCoinsHelp(ServerCommandSource source) {
        sendHelpHeader(source, "🪙 Ancient Coins Guide");
        
        source.sendFeedback(() -> Text.literal("Ancient Coins are the rare currency of LazyConomy!")
            .formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        source.sendFeedback(() -> Text.literal("📍 Where to Find Coins:")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("• Ancient Cities: ").formatted(Formatting.GRAY)
            .append(Text.literal("15% chance, 2-4 coins").formatted(Formatting.GREEN)), false);
        source.sendFeedback(() -> Text.literal("• Bastion Treasure: ").formatted(Formatting.GRAY)
            .append(Text.literal("15% chance, 2-4 coins").formatted(Formatting.GREEN)), false);
        source.sendFeedback(() -> Text.literal("• End Cities: ").formatted(Formatting.GRAY)
            .append(Text.literal("15% chance, 2-4 coins").formatted(Formatting.GREEN)), false);
        source.sendFeedback(() -> Text.literal("• Strongholds & Temples: ").formatted(Formatting.GRAY)
            .append(Text.literal("8% chance, 1-3 coins").formatted(Formatting.YELLOW)), false);
        source.sendFeedback(() -> Text.literal("• Trial Chambers: ").formatted(Formatting.GRAY)
            .append(Text.literal("12% chance, 1-3 coins").formatted(Formatting.YELLOW)), false);
        source.sendFeedback(() -> Text.literal("• Dungeons & Mineshafts: ").formatted(Formatting.GRAY)
            .append(Text.literal("3% chance, 1-2 coins").formatted(Formatting.RED)), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("💡 Strategy: ").formatted(Formatting.AQUA, Formatting.BOLD)
            .append(Text.literal("Focus on high-tier structures for better coin rates!").formatted(Formatting.WHITE)), false);
    }
    
    private static void showShopHelp(ServerCommandSource source) {
        sendHelpHeader(source, "🏪 Shop Chest Guide");
        
        source.sendFeedback(() -> Text.literal("Shop Chests let players trade items for Ancient Coins!")
            .formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        source.sendFeedback(() -> Text.literal("📦 Getting Shop Chests:")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("• Librarian (Level 4): ").formatted(Formatting.GRAY)
            .append(Text.literal("12 emeralds + 1 book").formatted(Formatting.GREEN)), false);
        source.sendFeedback(() -> Text.literal("• Cartographer (Level 3): ").formatted(Formatting.GRAY)  
            .append(Text.literal("10 emeralds + 1 paper").formatted(Formatting.GREEN)), false);
        source.sendFeedback(() -> Text.literal("• Mason (Level 4): ").formatted(Formatting.GRAY)
            .append(Text.literal("8 emeralds + 4 smooth stone").formatted(Formatting.GREEN)), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("⚙️ Setting Up Your Shop:")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("1. Place Shop Chest").formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal("2. Right-click to open GUI").formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal("3. Put items to sell in the chest").formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal("4. Set your coin prices").formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal("5. Customers pay with Ancient Coins!").formatted(Formatting.WHITE), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("🆕 NEW: Player Chest Shops!")
            .formatted(Formatting.GOLD, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("• Hold any wooden sign and sneak + right-click a chest").formatted(Formatting.GREEN), false);
        source.sendFeedback(() -> Text.literal("• Creates a simple shop from any chest!").formatted(Formatting.GREEN), false);
        source.sendFeedback(() -> Text.literal("• Use /shop commands for management").formatted(Formatting.GREEN), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("💰 Pro Tip: ").formatted(Formatting.AQUA, Formatting.BOLD)
            .append(Text.literal("Price items competitively - check other shops first!").formatted(Formatting.WHITE)), false);
    }
    
    private static void showBankerHelp(ServerCommandSource source) {
        sendHelpHeader(source, "🏛️ Banker Villager Guide");
        
        source.sendFeedback(() -> Text.literal("The Banker offers exclusive trades for Ancient Coins!")
            .formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        source.sendFeedback(() -> Text.literal("🔧 Getting a Banker:")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("Option 1: Natural Method").formatted(Formatting.AQUA, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("1. Find an unemployed villager").formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal("2. Place a Banker Workstation nearby").formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal("3. They'll claim the job!").formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("Option 2: Force Convert (Testing)").formatted(Formatting.AQUA, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("• Use /lazycon makebanker near any villager").formatted(Formatting.GREEN), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("💎 Banker Trade Tiers:")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("• Level 1 (Novice): ").formatted(Formatting.GRAY)
            .append(Text.literal("Golden Apples, Food, Arrows").formatted(Formatting.WHITE)), false);
        source.sendFeedback(() -> Text.literal("• Level 2 (Apprentice): ").formatted(Formatting.GRAY)
            .append(Text.literal("Diamond Tools & Enchanted Books").formatted(Formatting.AQUA)), false);
        source.sendFeedback(() -> Text.literal("• Level 3 (Journeyman): ").formatted(Formatting.GRAY)
            .append(Text.literal("Elytra, Totems, Ender Pearls").formatted(Formatting.LIGHT_PURPLE)), false);
        source.sendFeedback(() -> Text.literal("• Level 4 (Expert): ").formatted(Formatting.GRAY)
            .append(Text.literal("Netherite Tools & Armor").formatted(Formatting.DARK_PURPLE)), false);
        source.sendFeedback(() -> Text.literal("• Level 5 (Master): ").formatted(Formatting.GRAY)
            .append(Text.literal("Mending Books, Nether Stars!").formatted(Formatting.GOLD)), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("⚡ Premium Tip: ").formatted(Formatting.AQUA, Formatting.BOLD)
            .append(Text.literal("Trade with them regularly to unlock higher tiers!").formatted(Formatting.WHITE)), false);
    }
    
    private static void showTradeHelp(ServerCommandSource source) {
        sendHelpHeader(source, "📈 Complete Trading Guide");
        
        source.sendFeedback(() -> Text.literal("Master the LazyConomy economic system!")
            .formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        source.sendFeedback(() -> Text.literal("🔄 Economic Flow:")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("1. ").formatted(Formatting.GOLD, Formatting.BOLD)
            .append(Text.literal("Explore structures → Find Ancient Coins").formatted(Formatting.WHITE)), false);
        source.sendFeedback(() -> Text.literal("2. ").formatted(Formatting.GOLD, Formatting.BOLD)
            .append(Text.literal("Trade emeralds → Get Shop Chests").formatted(Formatting.WHITE)), false);
        source.sendFeedback(() -> Text.literal("3. ").formatted(Formatting.GOLD, Formatting.BOLD)
            .append(Text.literal("Sell items to players → Earn more coins").formatted(Formatting.WHITE)), false);
        source.sendFeedback(() -> Text.literal("4. ").formatted(Formatting.GOLD, Formatting.BOLD)
            .append(Text.literal("Trade coins with Banker → Get premium items").formatted(Formatting.WHITE)), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("💡 Trading Strategies:")
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("• ").formatted(Formatting.GRAY)
            .append(Text.literal("Mass-produce common items (food, tools)").formatted(Formatting.WHITE)), false);
        source.sendFeedback(() -> Text.literal("• ").formatted(Formatting.GRAY)
            .append(Text.literal("Price competitively against other shops").formatted(Formatting.WHITE)), false);
        source.sendFeedback(() -> Text.literal("• ").formatted(Formatting.GRAY)
            .append(Text.literal("Advertise your shop location").formatted(Formatting.WHITE)), false);
        source.sendFeedback(() -> Text.literal("• ").formatted(Formatting.GRAY)
            .append(Text.literal("Reinvest earnings in better Banker trades").formatted(Formatting.WHITE)), false);
        
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("🎯 Success Formula: ").formatted(Formatting.AQUA, Formatting.BOLD)
            .append(Text.literal("Exploration + Production + Smart Pricing = Profit!").formatted(Formatting.WHITE)), false);
    }
    
    private static void sendHelpHeader(ServerCommandSource source, String title) {
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("═══════════════════════════════════════")
            .formatted(Formatting.GOLD, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("  " + title)
            .formatted(Formatting.YELLOW, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal("═══════════════════════════════════════")
            .formatted(Formatting.GOLD, Formatting.BOLD), false);
        source.sendFeedback(() -> Text.literal(""), false);
    }
    
    private static void sendClickableHelp(ServerCommandSource source, String command, String description, String topic) {
        MutableText clickableCommand = Text.literal(command)
            .setStyle(Style.EMPTY
                .withColor(Formatting.GREEN)
                .withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/lazycon " + topic))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                    Text.literal("Click to view " + topic + " help").formatted(Formatting.YELLOW))));
        
        MutableText line = Text.literal("• ").formatted(Formatting.GRAY)
            .append(clickableCommand)
            .append(Text.literal(" - " + description).formatted(Formatting.WHITE));
        
        source.sendFeedback(() -> line, false);
    }
    
    private static int makeBankerCommand(ServerCommandSource source) {
        try {
            Vec3d pos = source.getPosition();
            ServerWorld world = source.getWorld();
            
            source.sendFeedback(() -> Text.literal("🏦 === Creating Custom Banker Villager ===")
                .formatted(Formatting.YELLOW, Formatting.BOLD), false);
            
            // Place a Banker Workstation nearby
            BlockPos workstationPos = new BlockPos((int) pos.x + 2, (int) pos.y, (int) pos.z);
            world.setBlockState(workstationPos, ModBlocks.BANKER_WORKSTATION.getDefaultState());
            
            // Create our custom Banker entity
            BankerVillagerEntity banker = new BankerVillagerEntity(ModEntities.BANKER_VILLAGER, world);
            banker.setPosition(pos.x, pos.y, pos.z);
            
            // Set proper villager data
            VillagerData bankerData = banker.getVillagerData()
                .withProfession(ModVillagers.BANKER)
                .withLevel(1)
                .withType(VillagerType.forBiome(world.getBiome(banker.getBlockPos())));
            banker.setVillagerData(bankerData);
            
            // Initialize trades - this will call our custom fillRecipes() method
            banker.reinitializeBrain(world);
            
            // Spawn the banker
            world.spawnEntity(banker);
            
            source.sendFeedback(() -> Text.literal("✅ Spawned custom Banker villager!")
                .formatted(Formatting.GREEN), false);
            source.sendFeedback(() -> Text.literal("🏢 Placed workstation at: " + workstationPos)
                .formatted(Formatting.GREEN), false);
            source.sendFeedback(() -> Text.literal("💰 This Banker has " + banker.getOffers().size() + " Ancient Coin trades!")
                .formatted(Formatting.YELLOW), false);
            source.sendFeedback(() -> Text.literal("🔥 This is a completely custom entity - trades guaranteed to work!")
                .formatted(Formatting.GOLD), false);
            
            return 1;
            
        } catch (Exception e) {
            source.sendFeedback(() -> Text.literal("❌ Error creating Banker: " + e.getMessage())
                .formatted(Formatting.RED), false);
            return 0;
        }
    }
    
    private static int spawnBankerCommand(ServerCommandSource source) {
        try {
            Vec3d pos = source.getPosition();
            ServerWorld world = source.getWorld();
            
            source.sendFeedback(() -> Text.literal("✨ === Spawning Custom Banker Villager ===")
                .formatted(Formatting.YELLOW, Formatting.BOLD), false);
            
            // Place a Banker Workstation nearby
            BlockPos workstationPos = new BlockPos((int) pos.x + 1, (int) pos.y, (int) pos.z);
            world.setBlockState(workstationPos, ModBlocks.BANKER_WORKSTATION.getDefaultState());
            
            // Create our custom Banker entity
            BankerVillagerEntity banker = new BankerVillagerEntity(ModEntities.BANKER_VILLAGER, world);
            banker.setPosition(pos.x, pos.y, pos.z);
            
            // Set proper villager data
            VillagerData bankerData = banker.getVillagerData()
                .withProfession(ModVillagers.BANKER)
                .withLevel(1)
                .withType(VillagerType.forBiome(world.getBiome(banker.getBlockPos())));
            banker.setVillagerData(bankerData);
            
            // Initialize trades immediately
            banker.reinitializeBrain(world);
            
            // Spawn the banker
            world.spawnEntity(banker);
            
            source.sendFeedback(() -> Text.literal("✅ Spawned custom Banker with workstation!")
                .formatted(Formatting.GREEN), false);
            source.sendFeedback(() -> Text.literal("💰 Ready to trade " + banker.getOffers().size() + " Ancient Coin trades immediately!")
                .formatted(Formatting.YELLOW), false);
            source.sendFeedback(() -> Text.literal("🔥 No delays, no profession issues - just pure banking!")
                .formatted(Formatting.GOLD), false);
            
            return 1;
            
        } catch (Exception e) {
            source.sendFeedback(() -> Text.literal("❌ Error spawning Banker: " + e.getMessage())
                .formatted(Formatting.RED), false);
            return 0;
        }
    }
    
    private static int debugPOICommand(ServerCommandSource source) {
        try {
            Vec3d pos = source.getPosition();
            ServerWorld world = source.getWorld();
            
            source.sendFeedback(() -> Text.literal("🔍 === POI Debug Information ===")
                .formatted(Formatting.YELLOW, Formatting.BOLD), false);
            
            // Check POI registration status
            var bankerPOI = com.lazyconomy.villager.ModVillagers.BANKER_POI;
            var bankerProfession = com.lazyconomy.villager.ModVillagers.BANKER;
            
            source.sendFeedback(() -> Text.literal("🏢 POI Information:")
                .formatted(Formatting.AQUA, Formatting.BOLD), false);
            source.sendFeedback(() -> Text.literal("POI Object: " + bankerPOI)
                .formatted(Formatting.WHITE), false);
            source.sendFeedback(() -> Text.literal("POI ID: " + net.minecraft.registry.Registries.POINT_OF_INTEREST_TYPE.getId(bankerPOI))
                .formatted(Formatting.WHITE), false);
            source.sendFeedback(() -> Text.literal("Block States: " + bankerPOI.blockStates())
                .formatted(Formatting.WHITE), false);
            
            source.sendFeedback(() -> Text.literal("👨‍💼 Profession Information:")
                .formatted(Formatting.AQUA, Formatting.BOLD), false);
            source.sendFeedback(() -> Text.literal("Profession Object: " + bankerProfession)
                .formatted(Formatting.WHITE), false);
            source.sendFeedback(() -> Text.literal("Profession ID: " + net.minecraft.registry.Registries.VILLAGER_PROFESSION.getId(bankerProfession))
                .formatted(Formatting.WHITE), false);
            // Note: workstation() method may not be available in this version
            
            // Check POI blocks in area
            BlockPos center = new BlockPos((int)pos.x, (int)pos.y, (int)pos.z);
            int found = 0;
            for (int x = -5; x <= 5; x++) {
                for (int y = -3; y <= 3; y++) {
                    for (int z = -5; z <= 5; z++) {
                        BlockPos checkPos = center.add(x, y, z);
                        var blockState = world.getBlockState(checkPos);
                        if (blockState.getBlock() == ModBlocks.BANKER_WORKSTATION) {
                            found++;
                            source.sendFeedback(() -> Text.literal("🏢 Found Banker Workstation at: " + checkPos)
                                .formatted(Formatting.GREEN), false);
                            
                            // Check if there's a POI at this location
                            var poiOptional = world.getPointOfInterestStorage().getType(checkPos);
                            if (poiOptional.isPresent()) {
                                source.sendFeedback(() -> Text.literal("  ✓ POI exists: " + poiOptional.get())
                                    .formatted(Formatting.GREEN), false);
                            } else {
                                source.sendFeedback(() -> Text.literal("  ❌ No POI found at this position")
                                    .formatted(Formatting.RED), false);
                            }
                        }
                    }
                }
            }
            
            if (found == 0) {
                source.sendFeedback(() -> Text.literal("⚠️ No Banker Workstation blocks found in 10x6x10 area")
                    .formatted(Formatting.YELLOW), false);
            }
            
            return 1;
            
        } catch (Exception e) {
            source.sendFeedback(() -> Text.literal("❌ Error debugging POI: " + e.getMessage())
                .formatted(Formatting.RED), false);
            return 0;
        }
    }
    
    private static int testNaturalCommand(ServerCommandSource source) {
        try {
            Vec3d pos = source.getPosition();
            ServerWorld world = source.getWorld();
            
            source.sendFeedback(() -> Text.literal("🌱 === Testing Natural Profession Assignment ===")
                .formatted(Formatting.YELLOW, Formatting.BOLD), false);
            
            // Place a workstation
            BlockPos workstationPos = new BlockPos((int) pos.x + 2, (int) pos.y, (int) pos.z);
            world.setBlockState(workstationPos, ModBlocks.BANKER_WORKSTATION.getDefaultState());
            
            // Spawn an unemployed villager nearby
            VillagerEntity unemployedVillager = new VillagerEntity(EntityType.VILLAGER, world);
            unemployedVillager.setPosition(pos.x, pos.y, pos.z);
            
            // Make sure it's unemployed
            VillagerData unemployedData = unemployedVillager.getVillagerData()
                .withProfession(net.minecraft.village.VillagerProfession.NONE)
                .withLevel(1)
                .withType(VillagerType.forBiome(world.getBiome(unemployedVillager.getBlockPos())));
            unemployedVillager.setVillagerData(unemployedData);
            
            world.spawnEntity(unemployedVillager);
            
            source.sendFeedback(() -> Text.literal("👨‍🌾 Spawned unemployed villager at: " + unemployedVillager.getBlockPos())
                .formatted(Formatting.GREEN), false);
            source.sendFeedback(() -> Text.literal("🏢 Placed Banker Workstation at: " + workstationPos)
                .formatted(Formatting.GREEN), false);
            
            // Set up monitoring
            source.sendFeedback(() -> Text.literal("🕰️ Wait for villager to claim profession naturally...")
                .formatted(Formatting.YELLOW), false);
            source.sendFeedback(() -> Text.literal("📝 Note: Villagers typically claim professions during work hours (10:00-16:00 Minecraft time)")
                .formatted(Formatting.GRAY), false);
            source.sendFeedback(() -> Text.literal("🔍 Monitor profession changes in server logs")
                .formatted(Formatting.GRAY), false);
            
            return 1;
            
        } catch (Exception e) {
            source.sendFeedback(() -> Text.literal("❌ Error testing natural assignment: " + e.getMessage())
                .formatted(Formatting.RED), false);
            return 0;
        }
    }
    
    private static int makeLibrarianBankerCommand(ServerCommandSource source) {
        try {
            Vec3d pos = source.getPosition();
            ServerWorld world = source.getWorld();
            
            source.sendFeedback(() -> Text.literal("📚 === Creating Librarian-Banker (Fallback) ===")
                .formatted(Formatting.YELLOW, Formatting.BOLD), false);
            
            // Place a lectern for the librarian
            BlockPos lecternPos = new BlockPos((int) pos.x + 1, (int) pos.y, (int) pos.z);
            world.setBlockState(lecternPos, net.minecraft.block.Blocks.LECTERN.getDefaultState());
            
            // Spawn a villager
            VillagerEntity librarian = new VillagerEntity(EntityType.VILLAGER, world);
            librarian.setPosition(pos.x, pos.y, pos.z);
            
            // Set as librarian
            VillagerData librarianData = librarian.getVillagerData()
                .withProfession(net.minecraft.village.VillagerProfession.LIBRARIAN)
                .withLevel(1)
                .withType(VillagerType.forBiome(world.getBiome(librarian.getBlockPos())));
            librarian.setVillagerData(librarianData);
            
            // Mark this villager as a custom banker to prevent vanilla trade generation
            ((com.lazyconomy.villager.CustomBankerTracker) librarian).setCustomBanker(true);
            
            world.spawnEntity(librarian);
            
            // Delay the custom trade assignment until after the villager is fully initialized
            world.getServer().execute(() -> {
                try {
                    // Wait for villager to fully initialize
                    Thread.sleep(300);
                    
                    com.lazyconomy.LazyConomy.LOGGER.info("🔧 Before setup: Villager has {} trades", librarian.getOffers().size());
                    
                    // Clear any existing trades
                    librarian.getOffers().clear();
                    
                    // Add our custom banker trades directly - NO reinitializeBrain!
                    var offers = librarian.getOffers();
                    
                    // Level 1 Banker trades using Ancient Coins
                    offers.add(new net.minecraft.village.TradeOffer(
                        new net.minecraft.village.TradedItem(ModItems.ANCIENT_COIN, 6),
                        new ItemStack(net.minecraft.item.Items.COOKED_BEEF, 32),
                        12, 5, 0.05f
                    ));
                    
                    offers.add(new net.minecraft.village.TradeOffer(
                        new net.minecraft.village.TradedItem(ModItems.ANCIENT_COIN, 8),
                        new ItemStack(net.minecraft.item.Items.GOLDEN_APPLE, 16), 
                        12, 5, 0.05f
                    ));
                    
                    offers.add(new net.minecraft.village.TradeOffer(
                        new net.minecraft.village.TradedItem(ModItems.ANCIENT_COIN, 10),
                        new ItemStack(net.minecraft.item.Items.ARROW, 64),
                        12, 5, 0.05f
                    ));
                    
                    // Add a high-value trade for testing
                    offers.add(new net.minecraft.village.TradeOffer(
                        new net.minecraft.village.TradedItem(ModItems.ANCIENT_COIN, 15),
                        new ItemStack(net.minecraft.item.Items.DIAMOND_SWORD),
                        8, 10, 0.05f
                    ));
                    
                    com.lazyconomy.LazyConomy.LOGGER.info("📚 Final result: Protected Librarian-Banker has {} custom trades", offers.size());
                    com.lazyconomy.LazyConomy.LOGGER.info("🛡️ Villager is marked as protected from vanilla trade generation");
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    com.lazyconomy.LazyConomy.LOGGER.error("Failed to assign custom trades: {}", e.getMessage());
                }
            });
            
            source.sendFeedback(() -> Text.literal("🏦 Spawned Librarian-Banker with lectern!")
                .formatted(Formatting.GREEN), false);
            source.sendFeedback(() -> Text.literal("💰 This villager accepts Ancient Coins like a Banker!")
                .formatted(Formatting.YELLOW), false);
            source.sendFeedback(() -> Text.literal("📝 Note: Appears as Librarian but trades like a Banker")
                .formatted(Formatting.GRAY), false);
            
            return 1;
            
        } catch (Exception e) {
            source.sendFeedback(() -> Text.literal("❌ Error creating Librarian-Banker: " + e.getMessage())
                .formatted(Formatting.RED), false);
            return 0;
        }
    }
    
    private static int spawnDeepDarkTraderCommand(ServerCommandSource source) {
        try {
            Vec3d pos = source.getPosition();
            ServerWorld world = source.getWorld();
            
            source.sendFeedback(() -> Text.literal("🌑 === Spawning Deep Dark Trader ===")
                .formatted(Formatting.DARK_PURPLE, Formatting.BOLD), false);
            
            BlockPos spawnPos = new BlockPos((int) pos.x, (int) pos.y, (int) pos.z);
            
            // Use the DeepDarkTraderSpawning utility to spawn the trader
            boolean success = DeepDarkTraderSpawning.trySpawnTrader(world, spawnPos, world.getRandom());
            
            if (success) {
                source.sendFeedback(() -> Text.literal("✅ Successfully spawned Deep Dark Trader!")
                    .formatted(Formatting.GREEN), false);
                source.sendFeedback(() -> Text.literal("🏪 The trader comes with their Banker Workstation")
                    .formatted(Formatting.YELLOW), false);
                source.sendFeedback(() -> Text.literal("💰 They accept Ancient Coins for exclusive trades")
                    .formatted(Formatting.GOLD), false);
            } else {
                source.sendFeedback(() -> Text.literal("❌ Failed to spawn Deep Dark Trader")
                    .formatted(Formatting.RED), false);
                source.sendFeedback(() -> Text.literal("💡 Make sure you're in a suitable location (Deep Dark biome preferred)")
                    .formatted(Formatting.GRAY), false);
                source.sendFeedback(() -> Text.literal("💡 Or there may already be a trader nearby")
                    .formatted(Formatting.GRAY), false);
            }
            
            return success ? 1 : 0;
            
        } catch (Exception e) {
            source.sendFeedback(() -> Text.literal("❌ Error spawning Deep Dark Trader: " + e.getMessage())
                .formatted(Formatting.RED), false);
            return 0;
        }
    }
}
