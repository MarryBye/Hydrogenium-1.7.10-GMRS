package com.marrybye.lithiumbackport.mixins;

import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.lithiumbackport.Config;
import com.marrybye.lithiumbackport.common.spawn.OptimizedSpawner;

@Mixin(WorldServer.class)
public abstract class MixinWorldServer {

    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/SpawnerAnimals;findChunksForSpawning(Lnet/minecraft/world/WorldServer;ZZZ)I"))
    private int lithium$paceMobSpawning(SpawnerAnimals spawner, WorldServer world, boolean spawnHostile,
        boolean spawnPeaceful, boolean spawnOnSetTickRate) {
        if (Config.enabled && Config.optimizeMobSpawning) {
            int interval = Config.mobSpawnIntervalTicks;
            if (interval > 1 && (world.getTotalWorldTime() % interval) != 0L) {
                return 0;
            }
            return OptimizedSpawner.findChunksForSpawning(world, spawnHostile, spawnPeaceful, spawnOnSetTickRate);
        }
        return spawner.findChunksForSpawning(world, spawnHostile, spawnPeaceful, spawnOnSetTickRate);
    }
}
