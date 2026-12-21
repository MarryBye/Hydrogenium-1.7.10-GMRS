package com.marrybye.hydrogenium.common.ai;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Vanilla-equivalent path obstacle check with one block lookup per coordinate. */
public final class PathFinderHelper {

    private PathFinderHelper() {}

    public static int getVerticalOffset(Entity entity, int baseX, int baseY, int baseZ, PathPoint size,
        boolean pathingInWater, boolean movementBlockAllowed, boolean woodenDoorAllowed) {
        boolean flag3 = false;
        World world = entity.worldObj;
        int maxX = baseX + size.xCoord;
        int maxY = baseY + size.yCoord;
        int maxZ = baseZ + size.zCoord;

        for (int x = baseX; x < maxX; ++x) {
            for (int y = baseY; y < maxY; ++y) {
                for (int z = baseZ; z < maxZ; ++z) {
                    Block block = world.getBlock(x, y, z);
                    if (block == Blocks.air || block.getMaterial() == Material.air) {
                        continue;
                    }

                    if (block == Blocks.trapdoor) {
                        flag3 = true;
                    } else if (block != Blocks.flowing_water && block != Blocks.water) {
                        if (!woodenDoorAllowed && block == Blocks.wooden_door) {
                            return 0;
                        }
                    } else {
                        if (pathingInWater) {
                            return -1;
                        }
                        flag3 = true;
                    }

                    int renderType = block.getRenderType();
                    if (renderType == 9) {
                        int floorX = MathHelper.floor_double(entity.posX);
                        int floorY = MathHelper.floor_double(entity.posY);
                        int floorZ = MathHelper.floor_double(entity.posZ);

                        if (world.getBlock(floorX, floorY, floorZ)
                            .getRenderType() != 9
                            && world.getBlock(floorX, floorY - 1, floorZ)
                                .getRenderType() != 9) {
                            return -3;
                        }
                    } else if (!block.getBlocksMovement(world, x, y, z)
                        && (!movementBlockAllowed || block != Blocks.wooden_door)) {
                            if (renderType == 11 || block == Blocks.fence_gate || renderType == 32) {
                                return -3;
                            }
                            if (block == Blocks.trapdoor) {
                                return -4;
                            }
                            Material material = block.getMaterial();
                            if (material != Material.lava) {
                                return 0;
                            }
                            if (!entity.handleLavaMovement()) {
                                return -2;
                            }
                        }
                }
            }
        }
        return flag3 ? 2 : 1;
    }
}
