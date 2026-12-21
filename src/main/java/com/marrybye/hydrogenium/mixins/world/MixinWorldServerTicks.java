package com.marrybye.hydrogenium.mixins.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.common.world.PendingTickIndexAccess;

import gnu.trove.map.hash.TLongObjectHashMap;

/**
 * Indexes scheduled block ticks by chunk so saving or unloading a chunk no longer scans every pending tick in the
 * world. The vanilla TreeSet remains the source of truth for execution order.
 */
@Mixin(WorldServer.class)
public abstract class MixinWorldServerTicks implements PendingTickIndexAccess {

    @Shadow
    private Set pendingTickListEntriesHashSet;

    @Shadow
    private TreeSet pendingTickListEntriesTreeSet;

    @Shadow
    private List pendingTickListEntriesThisTick;

    @Unique
    private TLongObjectHashMap<List<NextTickListEntry>> hydrogenium$pendingByChunk;

    @Unique
    private TLongObjectHashMap<List<NextTickListEntry>> hydrogenium$index() {
        TLongObjectHashMap<List<NextTickListEntry>> index = this.hydrogenium$pendingByChunk;
        if (index == null) {
            index = new TLongObjectHashMap<List<NextTickListEntry>>();
            this.hydrogenium$pendingByChunk = index;
        }
        return index;
    }

    @WrapWithCondition(
        method = { "scheduleBlockUpdateWithPriority", "func_147446_b" },
        at = @At(value = "INVOKE", target = "Ljava/util/TreeSet;add(Ljava/lang/Object;)Z"),
        require = 0)
    private boolean hydrogenium$indexPendingTick(TreeSet set, Object entry) {
        if (Config.enabled && Config.optimizeWorldTicks) {
            this.hydrogenium$addToIndex((NextTickListEntry) entry);
        }
        return true;
    }

    @Unique
    private void hydrogenium$addToIndex(NextTickListEntry entry) {
        long key = ChunkCoordIntPair.chunkXZ2Int(entry.xCoord >> 4, entry.zCoord >> 4);
        List<NextTickListEntry> bucket = this.hydrogenium$index()
            .get(key);
        if (bucket == null) {
            bucket = new ArrayList<NextTickListEntry>();
            this.hydrogenium$index()
                .put(key, bucket);
        }
        for (int i = 0; i < bucket.size(); i++) {
            if (bucket.get(i)
                .equals(entry)) {
                bucket.set(i, entry);
                return;
            }
        }
        bucket.add(entry);
    }

    @Inject(method = "getPendingBlockUpdates", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$getPendingBlockUpdates(Chunk chunk, boolean remove,
        CallbackInfoReturnable<List<NextTickListEntry>> cir) {
        if (!Config.enabled || !Config.optimizeWorldTicks) {
            return;
        }
        ChunkCoordIntPair pair = chunk.getChunkCoordIntPair();
        int minX = (pair.chunkXPos << 4) - 2;
        int maxX = minX + 16 + 2;
        int minZ = (pair.chunkZPos << 4) - 2;
        int maxZ = minZ + 16 + 2;
        ArrayList<NextTickListEntry> result = null;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                long key = ChunkCoordIntPair.chunkXZ2Int(pair.chunkXPos + dx, pair.chunkZPos + dz);
                List<NextTickListEntry> bucket = this.hydrogenium$index()
                    .get(key);
                if (bucket == null || bucket.isEmpty()) {
                    continue;
                }
                for (int i = bucket.size() - 1; i >= 0; i--) {
                    NextTickListEntry entry = bucket.get(i);
                    boolean pending = this.pendingTickListEntriesTreeSet.contains(entry)
                        || this.pendingTickListEntriesThisTick.contains(entry);
                    if (!pending) {
                        bucket.remove(i);
                        continue;
                    }
                    if (entry.xCoord >= minX && entry.xCoord < maxX && entry.zCoord >= minZ && entry.zCoord < maxZ) {
                        if (result == null) {
                            result = new ArrayList<NextTickListEntry>();
                        }
                        result.add(entry);
                        if (remove) {
                            this.pendingTickListEntriesHashSet.remove(entry);
                            this.pendingTickListEntriesTreeSet.remove(entry);
                            this.pendingTickListEntriesThisTick.remove(entry);
                            bucket.remove(i);
                        }
                    }
                }
            }
        }
        if (result != null && result.size() > 1) {
            Collections.sort((List) result);
        }
        cir.setReturnValue(result);
    }

    @Override
    @Unique
    public void hydrogenium$clearPendingIndex() {
        if (this.hydrogenium$pendingByChunk != null) {
            this.hydrogenium$pendingByChunk.clear();
        }
    }
}
