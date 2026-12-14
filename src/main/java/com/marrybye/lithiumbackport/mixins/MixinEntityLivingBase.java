package com.marrybye.lithiumbackport.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.lithiumbackport.Config;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

    protected MixinEntityLivingBase(World world) {
        super(world);
    }

    @Inject(method = "collideWithNearbyEntities", at = @At("HEAD"), cancellable = true)
    private void lithium$paceEntityCollisions(CallbackInfo ci) {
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
