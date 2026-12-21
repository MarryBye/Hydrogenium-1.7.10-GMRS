package com.marrybye.hydrogenium.mixins.ai.pathing;

import net.minecraft.pathfinding.PathPoint;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PathPoint.class)
public interface PathPointAccessor {

    @Accessor("index")
    int hydrogenium$getIndex();

    @Accessor("index")
    void hydrogenium$setIndex(int index);

    @Accessor("distanceToTarget")
    float hydrogenium$getDistanceToTarget();
}
