package com.marrybye.lithiumbackport.common.spawn;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;

import com.marrybye.lithiumbackport.LithiumBackport;

import cpw.mods.fml.common.eventhandler.Event.Result;

/**
 * Lithium-style replacement for the vanilla/Forge mob spawning pass.
 *
 * <p>
 * The 1.7.10 spawner is expensive for three reasons: it recounts every loaded entity per creature type, it copies and
 * shuffles the whole eligible-chunk map for every type on every tick, and it never rechecks the population cap while
 * iterating chunks. The last point is what turns an ocean into hundreds of squids in a single tick, because the cap is
 * evaluated once before the loop and every chunk may then spawn a full pack.
 *
 * <p>
 * This implementation keeps the vanilla rules (distance to players, world spawn protection, biome spawn lists, Forge
 * spawn events, pack sizes) but caches the chunk map between player chunk changes, counts all creature types in one
 * pass, caches entity constructors and enforces the cap after every spawned entity.
 */
public final class OptimizedSpawner {

    private static final Map<Class<?>, Constructor<?>> CONSTRUCTORS = new ConcurrentHashMap<Class<?>, Constructor<?>>();
    private static final Map<WorldServer, ChunkCache> CACHES = new WeakHashMap<WorldServer, ChunkCache>();

    private OptimizedSpawner() {}

    public static int findChunksForSpawning(WorldServer world, boolean spawnHostile, boolean spawnPeaceful,
        boolean spawnOnSetTickRate) {
        if (!spawnHostile && !spawnPeaceful) {
            return 0;
        }
        ChunkCache cache = CACHES.get(world);
        if (cache == null) {
            cache = new ChunkCache();
            CACHES.put(world, cache);
        }
        cache.refresh(world);
        int chunkCount = cache.eligible.size();
        if (chunkCount == 0) {
            return 0;
        }

        EnumCreatureType[] types = EnumCreatureType.values();
        int[] counts = countEntities(world, types);
        int total = 0;

        for (int typeIndex = 0; typeIndex < types.length; typeIndex++) {
            EnumCreatureType type = types[typeIndex];
            if (type.getPeacefulCreature() && !spawnPeaceful) {
                continue;
            }
            if (!type.getPeacefulCreature() && !spawnHostile) {
                continue;
            }
            if (type.getAnimal() && !spawnOnSetTickRate) {
                continue;
            }

            int cap = type.getMaxNumberOfCreature() * chunkCount / 256;
            if (counts[typeIndex] >= cap) {
                continue;
            }

            int spawned = 0;
            int start = world.rand.nextInt(chunkCount);
            for (int step = 0; step < chunkCount; step++) {
                int remaining = cap - counts[typeIndex] - spawned;
                if (remaining <= 0) {
                    break;
                }
                ChunkCoordIntPair pair = cache.eligible.get((start + step) % chunkCount);
                spawned += spawnInChunk(world, type, pair, remaining);
            }
            counts[typeIndex] += spawned;
            total += spawned;
        }
        return total;
    }

    private static int spawnInChunk(WorldServer world, EnumCreatureType type, ChunkCoordIntPair pair,
        int remainingBudget) {
        int baseX = pair.chunkXPos * 16 + world.rand.nextInt(16);
        int baseZ = pair.chunkZPos * 16 + world.rand.nextInt(16);
        int baseY = world.rand.nextInt(world.getActualHeight());

        if (world.getBlock(baseX, baseY, baseZ)
            .isNormalCube()
            || world.getBlock(baseX, baseY, baseZ)
                .getMaterial() != type.getCreatureMaterial()) {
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
                ChunkCoordinates spawnPoint = world.getSpawnPoint();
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
                        // Vanilla leaves the chunk after a completed pack; do the same so a single chunk cannot
                        // produce several packs in a row.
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
                constructor.setAccessible(true);
                CONSTRUCTORS.put(type, constructor);
            }
            return (EntityLiving) constructor.newInstance(world);
        } catch (Throwable throwable) {
            LithiumBackport.LOG.warn("Could not instantiate spawn class {}", type.getName(), throwable);
            return null;
        }
    }

    private static int[] countEntities(WorldServer world, EnumCreatureType[] types) {
        int[] counts = new int[types.length];
        List<?> loaded = world.loadedEntityList;
        for (int i = 0; i < loaded.size(); i++) {
            Entity entity = (Entity) loaded.get(i);
            if (entity instanceof EntityLiving && ((EntityLiving) entity).isNoDespawnRequired()) {
                continue;
            }
            for (int typeIndex = 0; typeIndex < types.length; typeIndex++) {
                if (types[typeIndex].getCreatureClass()
                    .isAssignableFrom(entity.getClass())) {
                    counts[typeIndex]++;
                }
            }
        }
        return counts;
    }

    /** Eligible chunk set for vanilla's 17x17 area per player; border chunks are excluded as in vanilla. */
    private static final class ChunkCache {

        private final HashMap<Long, Boolean> states = new HashMap<Long, Boolean>();
        private final ArrayList<ChunkCoordIntPair> eligible = new ArrayList<ChunkCoordIntPair>();
        private final long[] playerChunks = new long[64];
        private int playerCount;

        void refresh(WorldServer world) {
            List<?> players = world.playerEntities;
            int count = Math.min(players.size(), playerChunks.length);
            long[] current = new long[count];
            for (int i = 0; i < count; i++) {
                EntityPlayer player = (EntityPlayer) players.get(i);
                int chunkX = ((int) Math.floor(player.posX)) >> 4;
                int chunkZ = ((int) Math.floor(player.posZ)) >> 4;
                current[i] = ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
            }
            if (count == playerCount && sameChunks(current)) {
                return;
            }
            playerCount = count;
            System.arraycopy(current, 0, playerChunks, 0, count);

            states.clear();
            for (int i = 0; i < count; i++) {
                int centerX = (int) playerChunks[i];
                int centerZ = (int) (playerChunks[i] >> 32);
                for (int dx = -8; dx <= 8; dx++) {
                    for (int dz = -8; dz <= 8; dz++) {
                        boolean border = dx == -8 || dx == 8 || dz == -8 || dz == 8;
                        long key = ChunkCoordIntPair.chunkXZ2Int(centerX + dx, centerZ + dz);
                        if (border) {
                            if (!states.containsKey(key)) {
                                states.put(key, Boolean.TRUE);
                            }
                        } else {
                            states.put(key, Boolean.FALSE);
                        }
                    }
                }
            }
            eligible.clear();
            for (Map.Entry<Long, Boolean> entry : states.entrySet()) {
                if (!entry.getValue()) {
                    long key = entry.getKey();
                    eligible.add(new ChunkCoordIntPair((int) key, (int) (key >> 32)));
                }
            }
        }

        private boolean sameChunks(long[] current) {
            for (int i = 0; i < current.length; i++) {
                if (current[i] != playerChunks[i]) {
                    return false;
                }
            }
            return true;
        }
    }
}
