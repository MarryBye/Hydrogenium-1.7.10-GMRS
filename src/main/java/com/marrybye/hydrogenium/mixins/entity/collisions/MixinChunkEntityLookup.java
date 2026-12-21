package com.marrybye.hydrogenium.mixins.entity.collisions;

import java.util.List;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.hydrogenium.Config;

/** Indexed entity-list traversal without iterators and with empty-section fast exit. */
@Mixin(Chunk.class)
public abstract class MixinChunkEntityLookup {

    @Inject(method = "getEntitiesWithinAABBForEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$lookupEntitiesForEntity(Entity excluded, AxisAlignedBB aabb, List<Entity> result,
        IEntitySelector selector, CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeEntityLookup) {
            return;
        }
        Chunk self = (Chunk) (Object) this;
        List[] lists = self.entityLists;
        int minSection = MathHelper.floor_double((aabb.minY - World.MAX_ENTITY_RADIUS) / 16.0D);
        int maxSection = MathHelper.floor_double((aabb.maxY + World.MAX_ENTITY_RADIUS) / 16.0D);
        minSection = MathHelper.clamp_int(minSection, 0, lists.length - 1);
        maxSection = MathHelper.clamp_int(maxSection, 0, lists.length - 1);

        for (int section = minSection; section <= maxSection; ++section) {
            List list = lists[section];
            if (list == null || list.isEmpty()) {
                continue;
            }
            for (int i = 0, size = list.size(); i < size; ++i) {
                Entity entity = (Entity) list.get(i);
                if (entity != excluded && entity.boundingBox.intersectsWith(aabb)
                    && (selector == null || selector.isEntityApplicable(entity))) {
                    result.add(entity);
                    Entity[] parts = entity.getParts();
                    if (parts != null) {
                        for (int partIndex = 0; partIndex < parts.length; ++partIndex) {
                            Entity part = parts[partIndex];
                            if (part != excluded && part.boundingBox.intersectsWith(aabb)
                                && (selector == null || selector.isEntityApplicable(part))) {
                                result.add(part);
                            }
                        }
                    }
                }
            }
        }
        ci.cancel();
    }

    @Inject(method = "getEntitiesOfTypeWithinAAAB", at = @At("HEAD"), cancellable = true, require = 0)
    private <T> void hydrogenium$lookupEntitiesOfType(Class<T> type, AxisAlignedBB aabb, List<T> result,
        IEntitySelector selector, CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeEntityLookup) {
            return;
        }
        Chunk self = (Chunk) (Object) this;
        List[] lists = self.entityLists;
        int minSection = MathHelper.floor_double((aabb.minY - World.MAX_ENTITY_RADIUS) / 16.0D);
        int maxSection = MathHelper.floor_double((aabb.maxY + World.MAX_ENTITY_RADIUS) / 16.0D);
        minSection = MathHelper.clamp_int(minSection, 0, lists.length - 1);
        maxSection = MathHelper.clamp_int(maxSection, 0, lists.length - 1);

        for (int section = minSection; section <= maxSection; ++section) {
            List list = lists[section];
            if (list == null || list.isEmpty()) {
                continue;
            }
            for (int i = 0, size = list.size(); i < size; ++i) {
                Entity entity = (Entity) list.get(i);
                if (type.isAssignableFrom(entity.getClass()) && entity.boundingBox.intersectsWith(aabb)
                    && (selector == null || selector.isEntityApplicable(entity))) {
                    result.add((T) entity);
                }
            }
        }
        ci.cancel();
    }
}
