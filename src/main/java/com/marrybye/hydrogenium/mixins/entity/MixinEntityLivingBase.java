package com.marrybye.hydrogenium.mixins.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.hydrogenium.Config;

/**
 * Experimental throttle. Disabled by default and disabled in the mixin plugin unless explicitly enabled.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

    protected MixinEntityLivingBase(World world) {
        super(world);
    }

    @Inject(method = "collideWithNearbyEntities", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$paceEntityCollisions(CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeEntityCollisions) {
            return;
        }
        if ((Object) this instanceof EntityPlayer) {
            return;
        }
        if (((this.ticksExisted + this.getEntityId()) & 1) != 0) {
            ci.cancel();
        }
    }
}
