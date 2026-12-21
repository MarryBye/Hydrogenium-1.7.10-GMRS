package com.marrybye.hydrogenium.mixins.redstone;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.hydrogenium.Config;

import gnu.trove.map.hash.TLongByteHashMap;

/**
 * Batches redstone wire power recalculation and neighbor notifications in reusable primitive buffers. Coordinates are
 * deduplicated in insertion order, preserving the vanilla notification order while avoiding ChunkPosition allocations.
 */
@Mixin(BlockRedstoneWire.class)
public abstract class MixinBlockRedstoneWire {

    @Shadow
    private boolean field_150181_a;

    @Unique
    private final TLongByteHashMap hydrogenium$pendingSet = new TLongByteHashMap();

    @Unique
    private long[] hydrogenium$pendingPositions = new long[64];

    @Unique
    private int hydrogenium$pendingCount;

    @Inject(method = "func_150177_e", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$updateWire(World world, int x, int y, int z, CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeRedstone) {
            return;
        }
        ci.cancel();
        Block self = (Block) (Object) this;
        this.hydrogenium$pendingCount = 0;
        this.hydrogenium$pendingSet.clear();

        int oldMeta = world.getBlockMetadata(x, y, z);
        int computed = this.hydrogenium$strength(world, self, x, y, z, 0);
        this.field_150181_a = false;
        int indirect = world.getStrongestIndirectPower(x, y, z);
        this.field_150181_a = true;

        if (indirect > 0 && indirect > computed - 1) {
            computed = indirect;
        }

        int sideMax = 0;
        for (int side = 0; side < 4; ++side) {
            int nx = x;
            int nz = z;
            if (side == 0) {
                nx = x - 1;
            } else if (side == 1) {
                ++nx;
            } else if (side == 2) {
                nz = z - 1;
            } else {
                ++nz;
            }

            if (nx != x || nz != z) {
                sideMax = this.hydrogenium$strength(world, self, nx, y, nz, sideMax);
            }

            Block neighbor = world.getBlock(nx, y, nz);
            if (neighbor.isNormalCube() && !world.getBlock(x, y + 1, z)
                .isNormalCube()) {
                if ((nx != x || nz != z) && y >= y) {
                    sideMax = this.hydrogenium$strength(world, self, nx, y + 1, nz, sideMax);
                }
            } else if (!neighbor.isNormalCube() && (nx != x || nz != z) && y <= y) {
                sideMax = this.hydrogenium$strength(world, self, nx, y - 1, nz, sideMax);
            }
        }

        if (sideMax > computed) {
            computed = sideMax - 1;
        } else if (computed > 0) {
            --computed;
        } else {
            computed = 0;
        }

        if (indirect > computed - 1) {
            computed = indirect;
        }

        if (oldMeta != computed) {
            world.setBlockMetadataWithNotify(x, y, z, computed, 2);
            this.hydrogenium$addPosition(x, y, z);
            this.hydrogenium$addPosition(x - 1, y, z);
            this.hydrogenium$addPosition(x + 1, y, z);
            this.hydrogenium$addPosition(x, y - 1, z);
            this.hydrogenium$addPosition(x, y + 1, z);
            this.hydrogenium$addPosition(x, y, z - 1);
            this.hydrogenium$addPosition(x, y, z + 1);
        }

        for (int i = 0; i < this.hydrogenium$pendingCount; ++i) {
            long packed = this.hydrogenium$pendingPositions[i];
            int px = unpackX(packed);
            int py = unpackY(packed);
            int pz = unpackZ(packed);
            world.notifyBlocksOfNeighborChange(px, py, pz, self);
        }
        this.hydrogenium$pendingCount = 0;
        this.hydrogenium$pendingSet.clear();
    }

    @Unique
    private int hydrogenium$strength(World world, Block self, int x, int y, int z, int current) {
        if (world.getBlock(x, y, z) != self) {
            return current;
        }
        int meta = world.getBlockMetadata(x, y, z);
        return meta > current ? meta : current;
    }

    @Unique
    private void hydrogenium$addPosition(int x, int y, int z) {
        long packed = pack(x, y, z);
        if (this.hydrogenium$pendingSet.containsKey(packed)) {
            return;
        }
        this.hydrogenium$pendingSet.put(packed, (byte) 1);
        if (this.hydrogenium$pendingCount == this.hydrogenium$pendingPositions.length) {
            long[] grown = new long[this.hydrogenium$pendingPositions.length << 1];
            System.arraycopy(this.hydrogenium$pendingPositions, 0, grown, 0, this.hydrogenium$pendingCount);
            this.hydrogenium$pendingPositions = grown;
        }
        this.hydrogenium$pendingPositions[this.hydrogenium$pendingCount++] = packed;
    }

    @Unique
    private static long pack(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    @Unique
    private static int unpackX(long packed) {
        int value = (int) (packed >> 38);
        return (value & 0x2000000) != 0 ? value | ~0x3FFFFFF : value;
    }

    @Unique
    private static int unpackY(long packed) {
        int value = (int) (packed & 0xFFF);
        return (value & 0x800) != 0 ? value | ~0xFFF : value;
    }

    @Unique
    private static int unpackZ(long packed) {
        int value = (int) ((packed >>> 12) & 0x3FFFFFF);
        return (value & 0x2000000) != 0 ? value | ~0x3FFFFFF : value;
    }
}
