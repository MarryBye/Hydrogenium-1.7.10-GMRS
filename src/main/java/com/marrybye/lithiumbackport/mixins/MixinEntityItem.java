package com.marrybye.lithiumbackport.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.lithiumbackport.Config;

@Mixin(EntityItem.class)
public abstract class MixinEntityItem extends Entity {

    protected MixinEntityItem(World world) {
        super(world);
    }

    @Inject(method = "searchForOtherItemsNearby", at = @At("HEAD"), cancellable = true)
    private void lithium$throttleItemMergeSearch(CallbackInfo ci) {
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
