package com.marrybye.hydrogenium.mixins.entity;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.hydrogenium.Config;

/**
 * A full stack cannot merge with any other stack, so it does not need the surrounding AABB entity search.
 */
@Mixin(EntityItem.class)
public abstract class MixinEntityItemStackSearch {

    @Inject(method = "searchForOtherItemsNearby", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$skipSearchForFullStack(CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeEntityLookup) {
            return;
        }
        ItemStack stack = ((EntityItem) (Object) this).getEntityItem();
        if (stack != null && stack.stackSize >= stack.getMaxStackSize()) {
            ci.cancel();
        }
    }
}
