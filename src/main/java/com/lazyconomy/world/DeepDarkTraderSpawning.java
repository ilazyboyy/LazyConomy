package com.lazyconomy.world;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.block.ModBlocks;
import com.lazyconomy.entity.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.registry.RegistryWrapper;

import java.util.HashSet;
import java.util.Set;

/**
 * Handles spawning Deep Dark Traders in deep dark biome with their workstations
 * Ensures only one trader per biome area and protects them from Wardens
 */
public class DeepDarkTraderSpawning {
    
    public static void initialize() {
        LazyConomy.LOGGER.info("Initializing Deep Dark Trader spawning...");
        
        // Listen for chunk loads to spawn traders
        ServerChunkEvents.CHUNK_LOAD.register(DeepDarkTraderSpawning::onChunkLoad);
    }
    
    /**
     * Called when a chunk is loaded - check if we should spawn a trader
     */
    private static void onChunkLoad(ServerWorld world, WorldChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        Random random = world.getRandom();
        
        // Only spawn in overworld
        if (world.getRegistryKey() != World.OVERWORLD) {
            return;
        }
        
        // 5% chance to attempt spawning when a Deep Dark chunk loads
        if (random.nextFloat() > 0.05f) {
            return;
        }
        
        // Check if chunk contains Deep Dark biome
        BlockPos centerPos = chunkPos.getCenterAtY(64);
        if (!world.getBiome(centerPos).matchesKey(BiomeKeys.DEEP_DARK)) {
            return;
        }
        
        // Get or create persistent data for this world
        DeepDarkTraderData data = world.getPersistentStateManager()
            .getOrCreate(DeepDarkTraderData.getPersistentStateType(), "deep_dark_traders");
        
        // Check if we already spawned a trader in this biome area
        if (data.hasTraderNear(chunkPos)) {
            return;
        }
        
        // Try to spawn a trader
        if (trySpawnTrader(world, centerPos, random)) {
            data.addTraderLocation(chunkPos);
            data.markDirty();
        }
    }
    
    /**
     * Try to spawn a Deep Dark Trader at a suitable location in the deep dark
     */
    public static boolean trySpawnTrader(ServerWorld world, BlockPos center, Random random) {
        // Find suitable spawn location
        BlockPos spawnPos = findSuitableSpawnLocation(world, center, random);
        if (spawnPos == null) {
            return false;
        }
        
        // Place workstation first
        BlockPos workstationPos = spawnPos.down();
        world.setBlockState(workstationPos, ModBlocks.BANKER_WORKSTATION.getDefaultState());
        
        // Spawn the Deep Dark Trader
        VillagerEntity trader = ModEntities.DEEP_DARK_TRADER.create(world);
        if (trader != null) {
            trader.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0, 0);
            trader.initialize(world, world.getLocalDifficulty(spawnPos), SpawnReason.STRUCTURE, null);
            
            // Make them persistent so they don't despawn
            trader.setPersistent();
            
            // Initialize villager brain/AI (important for movement and behavior)
            if (trader instanceof com.lazyconomy.entity.DeepDarkTraderEntity deepDarkTrader) {
                deepDarkTrader.reinitializeBrain(world);
            }
            
            // Register this trader as protected from Warden damage
            ProtectedTraderRegistry.registerProtectedTrader(trader.getUuid());
            
            world.spawnEntity(trader);
            
            LazyConomy.LOGGER.info("Spawned Deep Dark Trader at {} in chunk {}", spawnPos, new ChunkPos(spawnPos));
            return true;
        }
        
        return false;
    }
    
    /**
     * Find a suitable location to spawn a trader in Deep Dark
     */
    private static BlockPos findSuitableSpawnLocation(ServerWorld world, BlockPos center, Random random) {
        for (int attempts = 0; attempts < 30; attempts++) {
            // Search in a wider radius for Deep Dark
            int x = center.getX() + random.nextInt(32) - 16;
            int z = center.getZ() + random.nextInt(32) - 16;
            
            // Deep Dark is typically around Y -52 to -64, search this range
            for (int y = -45; y >= -64; y--) {
                BlockPos testPos = new BlockPos(x, y, z);
                
                if (isSuitableSpawnLocation(world, testPos)) {
                    return testPos;
                }
            }
        }
        return null;
    }
    
    /**
     * Check if a location is suitable for spawning a trader
     */
    private static boolean isSuitableSpawnLocation(ServerWorld world, BlockPos pos) {
        // Must be in deep dark
        if (!world.getBiome(pos).matchesKey(BiomeKeys.DEEP_DARK)) {
            return false;
        }
        
        // Need solid ground below (but allow sculk blocks which are common in Deep Dark)
        if (!world.getBlockState(pos.down()).isOpaque()) {
            return false;
        }
        
        // Need air space for entity (2 blocks high)
        if (!world.getBlockState(pos).isAir() || !world.getBlockState(pos.up()).isAir()) {
            return false;
        }
        
        // Make sure there's space for workstation below
        if (!world.getBlockState(pos.down(2)).isOpaque()) {
            return false;
        }
        
        // Check for nearby existing traders (don't spawn too close to each other)
        boolean hasNearbyTrader = world.getEntitiesByType(ModEntities.DEEP_DARK_TRADER, 
            entity -> pos.isWithinDistance(entity.getPos(), 200)).size() > 0;
            
        return !hasNearbyTrader;
    }
    
    /**
     * Check if an entity should be immune to Warden damage
     */
    public static boolean isImmuneToWarden(net.minecraft.entity.Entity entity, DamageSource source) {
        // Check if it's a Deep Dark Trader being attacked by a Warden
        if (source.getAttacker() instanceof WardenEntity) {
            return ProtectedTraderRegistry.isProtectedTrader(entity.getUuid());
        }
        return false;
    }
    
    /**
     * Persistent data to track where we've spawned traders
     */
    public static class DeepDarkTraderData extends PersistentState {
        private final Set<ChunkPos> traderLocations = new HashSet<>();
        
        public DeepDarkTraderData() {}
        
        public DeepDarkTraderData(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
            // Load trader locations from NBT
            if (nbt.contains("trader_chunks")) {
                int[] chunks = nbt.getIntArray("trader_chunks");
                for (int i = 0; i < chunks.length; i += 2) {
                    if (i + 1 < chunks.length) {
                        traderLocations.add(new ChunkPos(chunks[i], chunks[i + 1]));
                    }
                }
            }
        }
        
        @Override
        public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
            // Save trader locations to NBT
            int[] chunks = new int[traderLocations.size() * 2];
            int i = 0;
            for (ChunkPos pos : traderLocations) {
                chunks[i++] = pos.x;
                chunks[i++] = pos.z;
            }
            nbt.putIntArray("trader_chunks", chunks);
            return nbt;
        }
        
        public boolean hasTraderNear(ChunkPos pos) {
            // Check if there's a trader within 10 chunks (160 blocks)
            for (ChunkPos traderPos : traderLocations) {
                int dx = Math.abs(traderPos.x - pos.x);
                int dz = Math.abs(traderPos.z - pos.z);
                if (dx <= 10 && dz <= 10) {
                    return true;
                }
            }
            return false;
        }
        
        public void addTraderLocation(ChunkPos pos) {
            traderLocations.add(pos);
        }
        
        public static Type<DeepDarkTraderData> getPersistentStateType() {
            return new Type<>(
                DeepDarkTraderData::new, // supplier
                DeepDarkTraderData::new, // deserializer
                null // codec (optional)
            );
        }
    }
}
