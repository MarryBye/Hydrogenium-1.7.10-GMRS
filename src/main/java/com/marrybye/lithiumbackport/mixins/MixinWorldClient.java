package com.marrybye.lithiumbackport.mixins;

import net.minecraft.client.multiplayer.WorldClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.lithiumbackport.Config;

@Mixin(WorldClient.class)
public abstract class MixinWorldClient {

    private int lithium$chunkTickCounter;

    @Inject(method = "func_147456_g", at = @At("HEAD"), cancellable = true)
    private void lithium$paceClientChunkTick(CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeClientChunkTick) {
            return;
        }
        int interval = Config.clientChunkTickInterval;
        if (interval > 1 && (++this.lithium$chunkTickCounter % interval) != 0) {
            ci.cancel();
        }
    }
}
