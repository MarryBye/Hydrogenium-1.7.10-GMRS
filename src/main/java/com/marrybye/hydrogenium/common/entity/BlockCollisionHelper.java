package com.marrybye.hydrogenium.common.entity;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/** Vanilla-equivalent block collision collection with a cached chunk and section lookup per column. */
public final class BlockCollisionHelper {

    private BlockCollisionHelper() {}

    public static List<AxisAlignedBB> getCollidingBoundingBoxes(World world, Entity entity, AxisAlignedBB aabb,
        List<AxisAlignedBB> collidingBoundingBoxes) {
        collidingBoundingBoxes.clear();
        int minX = MathHelper.floor_double(aabb.minX);
        int maxX = MathHelper.floor_double(aabb.maxX + 1.0D);
        int minY = MathHelper.floor_double(aabb.minY);
        int maxY = MathHelper.floor_double(aabb.maxY + 1.0D);
        int minZ = MathHelper.floor_double(aabb.minZ);
        int maxZ = MathHelper.floor_double(aabb.maxZ + 1.0D);

        int startY = minY - 1;
        for (int x = minX; x < maxX; ++x) {
            boolean xInWorld = x >= -30000000 && x < 30000000;
            int localX = x & 15;
            for (int z = minZ; z < maxZ; ++z) {
                if (!world.blockExists(x, 64, z)) {
                    continue;
                }
                boolean zInWorld = z >= -30000000 && z < 30000000;
                if (!xInWorld || !zInWorld) {
                    for (int y = startY; y < maxY; ++y) {
                        Blocks.stone.addCollisionBoxesToList(world, x, y, z, aabb, collidingBoundingBoxes, entity);
                    }
                    continue;
                }

                Chunk chunk = world.getChunkFromChunkCoords(x >> 4, z >> 4);
                ExtendedBlockStorage[] storage = chunk.getBlockStorageArray();
                int localZ = z & 15;
                for (int y = startY; y < maxY; ++y) {
                    Block block;
                    if (y < 0 || y >= 256) {
                        block = Blocks.air;
                    } else {
                        int sectionIndex = y >> 4;
                        if (sectionIndex >= storage.length) {
                            block = Blocks.air;
                        } else {
                            ExtendedBlockStorage section = storage[sectionIndex];
                            if (section == null || section.isEmpty()) {
                                block = Blocks.air;
                            } else {
                                block = section.getBlockByExtId(localX, y & 15, localZ);
                            }
                        }
                    }
                    if (block == Blocks.air) {
                        continue;
                    }
                    block.addCollisionBoxesToList(world, x, y, z, aabb, collidingBoundingBoxes, entity);
                }
            }
        }

        double expansion = 0.25D;
        List<?> entities = world
            .getEntitiesWithinAABBExcludingEntity(entity, aabb.expand(expansion, expansion, expansion));

        for (int i = 0; i < entities.size(); ++i) {
            Entity other = (Entity) entities.get(i);
            AxisAlignedBB otherBox = other.getBoundingBox();

            if (otherBox != null && otherBox.intersectsWith(aabb)) {
                collidingBoundingBoxes.add(otherBox);
            }

            otherBox = entity.getCollisionBox(other);
            if (otherBox != null && otherBox.intersectsWith(aabb)) {
                collidingBoundingBoxes.add(otherBox);
            }
        }

        return collidingBoundingBoxes;
    }
}
