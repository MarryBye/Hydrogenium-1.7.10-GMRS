package com.marrybye.hydrogenium.mixins.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.hydrogenium.Config;

/**
 * Experimental throttle. Disabled by default and disabled in the mixin plugin unless explicitly enabled.
 */
@Mixin(EntityItem.class)
public abstract class MixinEntityItem extends Entity {

    protected MixinEntityItem(World world) {
        super(world);
    }

    @Inject(method = "searchForOtherItemsNearby", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$throttleItemMergeSearch(CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeItemMerge) {
            return;
        }
        int interval = Config.itemMergeInterval;
        if (interval <= 2 || this.ticksExisted <= 20) {
            return;
        }
        if (((this.ticksExisted + this.getEntityId()) % interval) != 0) {
            ci.cancel();
        }
    }
}
