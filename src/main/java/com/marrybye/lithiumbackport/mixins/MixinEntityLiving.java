package com.marrybye.lithiumbackport.mixins;

import java.util.List;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.lithiumbackport.Config;

@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving extends EntityLivingBase {

    protected MixinEntityLiving(World world) {
        super(world);
    }

    @Shadow
    public abstract EntityLivingBase getAttackTarget();

    @Shadow
    public abstract boolean getLeashed();

    @Inject(method = "updateAITasks", at = @At("HEAD"), cancellable = true)
    private void lithium$throttleDistantIdleAi(CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeAi || this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        int interval = Config.aiThrottleInterval;
        if (interval <= 1) {
            return;
        }
        if (((this.ticksExisted + this.getEntityId()) % interval) == 0) {
            return;
        }
        if (this.hurtTime > 0 || this.getAttackTarget() != null || this.getLeashed()) {
            return;
        }
        if ((Object) this instanceof IBossDisplayData) {
            return;
        }
        double distSqLimit = (double) Config.aiThrottleDistance * (double) Config.aiThrottleDistance;
        @SuppressWarnings("unchecked")
        List<EntityPlayer> players = this.worldObj.playerEntities;
        for (int i = 0; i < players.size(); i++) {
            EntityPlayer player = players.get(i);
            if (this.getDistanceSqToEntity(player) <= distSqLimit) {
                return;
            }
        }
        ci.cancel();
    }
}
