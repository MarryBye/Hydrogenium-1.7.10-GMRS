package com.marrybye.hydrogenium.mixins.ai.pathing;

import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.hydrogenium.Config;

/** Binary heap routines with cached local array access; the heap order matches vanilla exactly. */
@Mixin(Path.class)
public abstract class MixinPath {

    @Shadow
    private PathPoint[] pathPoints;

    @Shadow
    private int count;

    @Inject(method = "sortBack", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$sortBack(int index, CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizePathfinding) {
            return;
        }
        PathPoint[] points = this.pathPoints;
        PathPointAccessor point = (PathPointAccessor) (Object) points[index];
        float distance = point.hydrogenium$getDistanceToTarget();
        int position = index;
        while (position > 0) {
            int parent = position - 1 >> 1;
            PathPointAccessor parentPoint = (PathPointAccessor) (Object) points[parent];
            if (distance >= parentPoint.hydrogenium$getDistanceToTarget()) {
                break;
            }
            points[position] = (PathPoint) (Object) parentPoint;
            parentPoint.hydrogenium$setIndex(position);
            position = parent;
        }
        points[position] = (PathPoint) (Object) point;
        point.hydrogenium$setIndex(position);
        ci.cancel();
    }

    @Inject(method = "sortForward", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$sortForward(int index, CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizePathfinding) {
            return;
        }
        PathPoint[] points = this.pathPoints;
        int count = this.count;
        PathPointAccessor point = (PathPointAccessor) (Object) points[index];
        float distance = point.hydrogenium$getDistanceToTarget();
        int position = index;

        while (true) {
            int left = 1 + (position << 1);
            int right = left + 1;
            if (left >= count) {
                break;
            }
            PathPointAccessor leftPoint = (PathPointAccessor) (Object) points[left];
            float leftDistance = leftPoint.hydrogenium$getDistanceToTarget();
            PathPointAccessor rightPoint;
            float rightDistance;
            if (right >= count) {
                rightPoint = null;
                rightDistance = Float.POSITIVE_INFINITY;
            } else {
                rightPoint = (PathPointAccessor) (Object) points[right];
                rightDistance = rightPoint.hydrogenium$getDistanceToTarget();
            }
            if (leftDistance < rightDistance) {
                if (leftDistance >= distance) {
                    break;
                }
                points[position] = (PathPoint) (Object) leftPoint;
                leftPoint.hydrogenium$setIndex(position);
                position = left;
            } else {
                if (rightDistance >= distance) {
                    break;
                }
                points[position] = (PathPoint) (Object) rightPoint;
                rightPoint.hydrogenium$setIndex(position);
                position = right;
            }
        }
        points[position] = (PathPoint) (Object) point;
        point.hydrogenium$setIndex(position);
        ci.cancel();
    }
}
