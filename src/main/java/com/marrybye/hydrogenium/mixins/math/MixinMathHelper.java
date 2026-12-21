package com.marrybye.hydrogenium.mixins.math;

import net.minecraft.util.MathHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.common.math.MathHelperTables;

@Mixin(MathHelper.class)
public abstract class MixinMathHelper {

    @Inject(method = "sin", at = @At("HEAD"), cancellable = true, require = 0)
    private static void hydrogenium$sin(float value, CallbackInfoReturnable<Float> cir) {
        if (!Config.enabled || !Config.optimizeMath) {
            return;
        }
        cir.setReturnValue(Float.valueOf(MathHelperTables.sin(value)));
    }

    @Inject(method = "cos", at = @At("HEAD"), cancellable = true, require = 0)
    private static void hydrogenium$cos(float value, CallbackInfoReturnable<Float> cir) {
        if (!Config.enabled || !Config.optimizeMath) {
            return;
        }
        cir.setReturnValue(Float.valueOf(MathHelperTables.cos(value)));
    }
}
