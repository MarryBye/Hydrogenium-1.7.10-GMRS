package com.marrybye.hydrogenium.mixins.world;

import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.common.spawn.OptimizedSpawner;

/**
 * Replaces the vanilla spawn pass inside SpawnerAnimals itself instead of redirecting the WorldServer call, so other
 * mods that inject into either method do not conflict with a redirect.
 */
@Mixin(SpawnerAnimals.class)
public abstract class MixinSpawnerAnimals {

    @Inject(method = "findChunksForSpawning", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$optimizedSpawning(WorldServer world, boolean spawnHostile, boolean spawnPeaceful,
        boolean spawnOnSetTickRate, CallbackInfoReturnable<Integer> cir) {
        if (!Config.enabled || !Config.optimizeMobSpawning) {
            return;
        }
        cir.setReturnValue(
            OptimizedSpawner.findChunksForSpawning(world, spawnHostile, spawnPeaceful, spawnOnSetTickRate));
    }
}
