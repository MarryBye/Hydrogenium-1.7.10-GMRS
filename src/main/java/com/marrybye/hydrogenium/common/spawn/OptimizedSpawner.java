package com.marrybye.hydrogenium.common.spawn;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.ForgeEventFactory;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.Hydrogenium;

import cpw.mods.fml.common.eventhandler.Event.Result;
import gnu.trove.map.hash.TLongByteHashMap;
import gnu.trove.procedure.TLongByteProcedure;

/**
 * Allocation-free replacement for the vanilla/Forge mob spawning pass.
 *
 * <p>
 * Vanilla rebuilds and shuffles the whole 289-chunk area per player for every creature type on every tick and counts
 * all loaded entities per type. This implementation caches the eligible chunk set between player chunk changes in a
 * primitive Trove map, shuffles a reusable long array in place, counts all creature types in one pass through the
 * loaded entity list and keeps vanilla spawn rules, pack sizes, Forge spawn events and the top-of-chunk height limit.
 */
public final class OptimizedSpawner {

    private static final ConcurrentHashMap<Class<?>, Constructor<?>> CONSTRUCTORS = new ConcurrentHashMap<Class<?>, Constructor<?>>();
    private static final ConcurrentHashMap<WorldServer, ChunkCache> CACHES = new ConcurrentHashMap<WorldServer, ChunkCache>();

    private OptimizedSpawner() {}

    public static int findChunksForSpawning(WorldServer world, boolean spawnHostile, boolean spawnPeaceful,
        boolean spawnOnSetTickRate) {
        if (!spawnHostile && !spawnPeaceful) {
            return 0;
        }
        int interval = Config.mobSpawnIntervalTicks;
        if (interval > 1 && !spawnOnSetTickRate && (world.getTotalWorldTime() % interval) != 0L) {
            return 0;
        }
        ChunkCache cache = CACHES.get(world);
        if (cache == null) {
            cache = new ChunkCache();
            ChunkCache previous = CACHES.putIfAbsent(world, cache);
            if (previous != null) {
                cache = previous;
            }
        }
        cache.refresh(world);
        int chunkCount = cache.eligibleCount;
        if (chunkCount == 0) {
            return 0;
        }

        EnumCreatureType[] types = EnumCreatureType.values();
        int[] counts = cache.counts;
        if (counts.length != types.length) {
            counts = new int[types.length];
            cache.counts = counts;
        } else {
            for (int i = 0; i < counts.length; i++) {
                counts[i] = 0;
            }
        }
        countEntities(world, types, counts);
        ChunkCoordinates spawnPoint = world.getSpawnPoint();
        int total = 0;

        for (int typeIndex = 0; typeIndex < types.length; typeIndex++) {
            EnumCreatureType type = types[typeIndex];
            boolean peaceful = type.getPeacefulCreature();
            if ((peaceful && !spawnPeaceful) || (!peaceful && !spawnHostile)) {
                continue;
            }
            if (type.getAnimal() && !spawnOnSetTickRate) {
                continue;
            }

            int cap = type.getMaxNumberOfCreature() * chunkCount / 256;
            if (counts[typeIndex] >= cap) {
                continue;
            }

            cache.shuffle(world.rand);
            int spawned = 0;
            for (int step = 0; step < chunkCount; step++) {
                int remaining = cap - counts[typeIndex] - spawned;
                if (remaining <= 0) {
                    break;
                }
                long key = cache.eligibleKeys[step];
                int chunkX = (int) key;
                int chunkZ = (int) (key >> 32);
                spawned += spawnInChunk(world, type, chunkX, chunkZ, remaining, spawnPoint);
            }
            counts[typeIndex] += spawned;
            total += spawned;
        }
        return total;
    }

    private static int spawnInChunk(WorldServer world, EnumCreatureType type, int chunkX, int chunkZ,
        int remainingBudget, ChunkCoordinates spawnPoint) {
        if (!world.theChunkProviderServer.chunkExists(chunkX, chunkZ)) {
            return 0;
        }
        Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
        if (chunk == null) {
            return 0;
        }
        int height = chunk.getTopFilledSegment() + 16 - 1;
        if (height <= 0) {
            return 0;
        }
        int baseX = chunkX * 16 + world.rand.nextInt(16);
        int baseZ = chunkZ * 16 + world.rand.nextInt(16);
        int baseY = world.rand.nextInt(height);

        net.minecraft.block.Block baseBlock = world.getBlock(baseX, baseY, baseZ);
        if (baseBlock.isNormalCube() || baseBlock.getMaterial() != type.getCreatureMaterial()) {
            return 0;
        }

        int spawnedTotal = 0;
        for (int attempt = 0; attempt < 3; attempt++) {
            int x = baseX;
            int y = baseY;
            int z = baseZ;
            BiomeGenBase.SpawnListEntry entry = null;
            IEntityLivingData data = null;
            int spawnedInPack = 0;
            boolean packComplete = false;

            for (int tryIndex = 0; tryIndex < 4; tryIndex++) {
                x += world.rand.nextInt(6) - world.rand.nextInt(6);
                y += world.rand.nextInt(1) - world.rand.nextInt(1);
                z += world.rand.nextInt(6) - world.rand.nextInt(6);

                if (!SpawnerAnimals.canCreatureTypeSpawnAtLocation(type, world, x, y, z)) {
                    continue;
                }
                if (world.getClosestPlayer(x + 0.5D, y, z + 0.5D, 24.0D) != null) {
                    continue;
                }
                double dx = x + 0.5D - spawnPoint.posX;
                double dy = y - spawnPoint.posY;
                double dz = z + 0.5D - spawnPoint.posZ;
                if (dx * dx + dy * dy + dz * dz < 576.0D) {
                    continue;
                }

                if (entry == null) {
                    entry = world.spawnRandomCreature(type, x, y, z);
                    if (entry == null) {
                        break;
                    }
                }

                EntityLiving entity = create(entry.entityClass, world);
                if (entity == null) {
                    break;
                }
                entity.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);

                Result result = ForgeEventFactory
                    .canEntitySpawn(entity, world, (float) x + 0.5F, (float) y, (float) z + 0.5F);
                if (result == Result.ALLOW || (result == Result.DEFAULT && entity.getCanSpawnHere())) {
                    spawnedInPack++;
                    spawnedTotal++;
                    world.spawnEntityInWorld(entity);
                    if (!ForgeEventFactory
                        .doSpecialSpawn(entity, world, (float) x + 0.5F, (float) y, (float) z + 0.5F)) {
                        data = entity.onSpawnWithEgg(data);
                    }
                    if (spawnedInPack >= ForgeEventFactory.getMaxSpawnPackSize(entity)) {
                        packComplete = true;
                        break;
                    }
                    if (spawnedTotal >= remainingBudget) {
                        break;
                    }
                }
            }
            if (packComplete || spawnedTotal >= remainingBudget) {
                break;
            }
        }
        return spawnedTotal;
    }

    private static EntityLiving create(Class<? extends EntityLiving> type, WorldServer world) {
        try {
            Constructor<?> constructor = CONSTRUCTORS.get(type);
            if (constructor == null) {
                constructor = type.getConstructor(net.minecraft.world.World.class);
                CONSTRUCTORS.putIfAbsent(type, constructor);
            }
            return (EntityLiving) constructor.newInstance(world);
        } catch (Throwable throwable) {
            Hydrogenium.LOG.warn("Could not instantiate spawn class {}", type.getName(), throwable);
            return null;
        }
    }

    private static void countEntities(WorldServer world, EnumCreatureType[] types, int[] counts) {
        List<?> loaded = world.loadedEntityList;
        for (int i = 0; i < loaded.size(); i++) {
            Entity entity = (Entity) loaded.get(i);
            for (int typeIndex = 0; typeIndex < types.length; typeIndex++) {
                if (entity.isCreatureType(types[typeIndex], true)) {
                    counts[typeIndex]++;
                }
            }
        }
    }

    public static void onWorldUnload(WorldServer world) {
        CACHES.remove(world);
    }

    /** Eligible chunk set for vanilla's 17x17 area per player; border chunks are excluded as in vanilla. */
    private static final class ChunkCache {

        private final TLongByteHashMap states = new TLongByteHashMap();
        private final TLongByteProcedure collectEligible = new TLongByteProcedure() {

            @Override
            public boolean execute(long key, byte value) {
                if (value == 0) {
                    if (eligibleCount == eligibleKeys.length) {
                        long[] grown = new long[eligibleKeys.length << 1];
                        System.arraycopy(eligibleKeys, 0, grown, 0, eligibleCount);
                        eligibleKeys = grown;
                    }
                    eligibleKeys[eligibleCount++] = key;
                }
                return true;
            }
        };
        private long[] playerChunks = new long[8];
        private int playerCount;
        private long[] eligibleKeys = new long[512];
        private int eligibleCount;
        private int[] counts = new int[0];

        void refresh(WorldServer world) {
            List<?> players = world.playerEntities;
            int count = players.size();
            if (count > playerChunks.length) {
                long[] grown = new long[Math.max(count, playerChunks.length << 1)];
                System.arraycopy(playerChunks, 0, grown, 0, playerCount);
                playerChunks = grown;
            }
            boolean changed = count != playerCount;
            for (int i = 0; i < count; i++) {
                EntityPlayer player = (EntityPlayer) players.get(i);
                int chunkX = MathHelper.floor_double(player.posX / 16.0D);
                int chunkZ = MathHelper.floor_double(player.posZ / 16.0D);
                long key = ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
                if (playerChunks[i] != key) {
                    changed = true;
                }
                playerChunks[i] = key;
            }
            if (!changed) {
                return;
            }
            playerCount = count;
            states.clear();
            for (int i = 0; i < count; i++) {
                long playerKey = playerChunks[i];
                int centerX = (int) playerKey;
                int centerZ = (int) (playerKey >> 32);
                for (int dx = -8; dx <= 8; dx++) {
                    for (int dz = -8; dz <= 8; dz++) {
                        boolean border = dx == -8 || dx == 8 || dz == -8 || dz == 8;
                        long key = ChunkCoordIntPair.chunkXZ2Int(centerX + dx, centerZ + dz);
                        if (border) {
                            if (!states.containsKey(key)) {
                                states.put(key, (byte) 1);
                            }
                        } else {
                            states.put(key, (byte) 0);
                        }
                    }
                }
            }
            eligibleCount = 0;
            states.forEachEntry(collectEligible);
        }

        void shuffle(Random random) {
            for (int i = eligibleCount - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                long swap = eligibleKeys[i];
                eligibleKeys[i] = eligibleKeys[j];
                eligibleKeys[j] = swap;
            }
        }
    }
}
