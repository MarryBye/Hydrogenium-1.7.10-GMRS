package com.marrybye.hydrogenium.mixins.world;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.hydrogenium.Config;

@Mixin(World.class)
public abstract class MixinWorldPlayerLookup {

    @Inject(method = "getClosestPlayer", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$closestPlayer(double x, double y, double z, double distance,
        CallbackInfoReturnable<EntityPlayer> cir) {
        if (!Config.enabled || !Config.optimizePlayerLookup) {
            return;
        }
        World self = (World) (Object) this;
        List<?> players = self.playerEntities;
        if (players.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        double bestDistance = -1.0D;
        EntityPlayer bestPlayer = null;
        double maxDistanceSq = distance < 0.0D ? -1.0D : distance * distance;
        for (int i = 0; i < players.size(); ++i) {
            EntityPlayer player = (EntityPlayer) players.get(i);
            double dx = player.posX - x;
            double dy = player.posY - y;
            double dz = player.posZ - z;
            if (distance >= 0.0D && (dx > distance || dx < -distance
                || dy > distance
                || dy < -distance
                || dz > distance
                || dz < -distance)) {
                continue;
            }
            double distSq = dx * dx + dy * dy + dz * dz;
            if ((distance < 0.0D || distSq < maxDistanceSq) && (bestDistance == -1.0D || distSq < bestDistance)) {
                bestDistance = distSq;
                bestPlayer = player;
            }
        }
        cir.setReturnValue(bestPlayer);
    }

    @Inject(method = "getClosestVulnerablePlayer", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$closestVulnerablePlayer(double x, double y, double z, double distance,
        CallbackInfoReturnable<EntityPlayer> cir) {
        if (!Config.enabled || !Config.optimizePlayerLookup) {
            return;
        }
        World self = (World) (Object) this;
        List<?> players = self.playerEntities;
        if (players.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        double bestDistance = -1.0D;
        EntityPlayer bestPlayer = null;
        for (int i = 0; i < players.size(); ++i) {
            EntityPlayer player = (EntityPlayer) players.get(i);
            if (player.capabilities.disableDamage || !player.isEntityAlive()) {
                continue;
            }
            double dx = player.posX - x;
            double dy = player.posY - y;
            double dz = player.posZ - z;
            if (distance >= 0.0D && (dx > distance || dx < -distance
                || dy > distance
                || dy < -distance
                || dz > distance
                || dz < -distance)) {
                continue;
            }
            double distSq = dx * dx + dy * dy + dz * dz;
            double effectiveDistance = distance;
            if (player.isSneaking()) {
                effectiveDistance = distance * 0.800000011920929D;
            }
            if (player.isInvisible()) {
                float visibility = player.getArmorVisibility();
                if (visibility < 0.1F) {
                    visibility = 0.1F;
                }
                effectiveDistance *= (double) (0.7F * visibility);
            }
            if ((distance < 0.0D || distSq < effectiveDistance * effectiveDistance)
                && (bestDistance == -1.0D || distSq < bestDistance)) {
                bestDistance = distSq;
                bestPlayer = player;
            }
        }
        cir.setReturnValue(bestPlayer);
    }
}
