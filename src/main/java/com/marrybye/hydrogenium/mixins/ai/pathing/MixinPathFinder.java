package com.marrybye.hydrogenium.mixins.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.common.ai.PathFinderHelper;

@Mixin(PathFinder.class)
public abstract class MixinPathFinder {

    @Shadow
    private boolean isWoddenDoorAllowed;

    @Shadow
    private boolean isMovementBlockAllowed;

    @Shadow
    private boolean isPathingInWater;

    @Inject(method = "getVerticalOffset", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$optimizedVerticalOffset(Entity entity, int x, int y, int z, PathPoint size,
        CallbackInfoReturnable<Integer> cir) {
        if (!Config.enabled || !Config.optimizePathfinding) {
            return;
        }
        cir.setReturnValue(
            PathFinderHelper.getVerticalOffset(
                entity,
                x,
                y,
                z,
                size,
                this.isPathingInWater,
                this.isMovementBlockAllowed,
                this.isWoddenDoorAllowed));
    }
}
