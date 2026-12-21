package com.marrybye.hydrogenium.mixins.entity.collisions;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.common.entity.BlockCollisionHelper;

@Mixin(World.class)
public abstract class MixinWorldCollisions {

    @Shadow
    private java.util.ArrayList<AxisAlignedBB> collidingBoundingBoxes;

    @Inject(method = "getCollidingBoundingBoxes", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$optimizedCollidingBoxes(Entity entity, AxisAlignedBB aabb,
        CallbackInfoReturnable<List<AxisAlignedBB>> cir) {
        if (!Config.enabled || !Config.optimizeBlockCollisions) {
            return;
        }
        cir.setReturnValue(
            BlockCollisionHelper
                .getCollidingBoundingBoxes((World) (Object) this, entity, aabb, this.collidingBoundingBoxes));
    }
}
