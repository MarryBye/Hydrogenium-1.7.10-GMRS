package com.marrybye.lithiumbackport.mixins;

import net.minecraft.tileentity.TileEntityHopper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.lithiumbackport.Config;

/**
 * Lithium-style idle hopper pacing: when a hopper finds nothing to push or pull, it sleeps for a few ticks instead of
 * scanning inventories and item AABBs every single server tick. Active transfers keep vanilla's exact 8-tick cooldown.
 */
@Mixin(TileEntityHopper.class)
public abstract class MixinTileEntityHopper {

    @Shadow
    public abstract void func_145896_c(int cooldown);

    @Inject(method = "func_145887_i", at = @At("RETURN"))
    private void lithium$sleepIdleHopper(CallbackInfoReturnable<Boolean> cir) {
        if (!Config.enabled || !Config.optimizeHoppers) {
            return;
        }
        if (Boolean.FALSE.equals(cir.getReturnValue())) {
            int cooldown = Config.hopperIdleCooldown;
            if (cooldown > 0) {
                this.func_145896_c(cooldown);
            }
        }
    }
}
