package com.marrybye.hydrogenium.mixins.hopper;

import net.minecraft.block.BlockHopper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.hydrogenium.Config;
import com.marrybye.hydrogenium.common.hopper.HopperHelper;

/**
 * Vanilla-cooldown hopper optimization: skips inventory and item searches that cannot find anything while keeping every
 * slot, side and 8-tick cooldown rule unchanged.
 */
@Mixin(TileEntityHopper.class)
public abstract class MixinTileEntityHopper {

    @Shadow
    public abstract boolean func_145888_j();

    @Inject(method = "func_145887_i", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$optimizedTransfer(CallbackInfoReturnable<Boolean> cir) {
        if (!Config.enabled || !Config.optimizeHoppers) {
            return;
        }
        TileEntityHopper hopper = (TileEntityHopper) (Object) this;
        if (hopper.getWorldObj() == null || hopper.getWorldObj().isRemote) {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }
        if (!this.func_145888_j() && BlockHopper.func_149917_c(hopper.getBlockMetadata())) {
            boolean transferred = false;
            if (HopperHelper.hasItems(hopper)) {
                transferred = HopperHelper.push(hopper);
            }
            if (!HopperHelper.isFull(hopper)) {
                transferred = HopperHelper.pull(hopper) || transferred;
            }
            if (transferred) {
                hopper.func_145896_c(8);
                hopper.markDirty();
                cir.setReturnValue(Boolean.TRUE);
                return;
            }
        }
        cir.setReturnValue(Boolean.FALSE);
    }

    @Inject(method = "func_145893_b", at = @At("HEAD"), cancellable = true, require = 0)
    private static void hydrogenium$findInventory(World world, double x, double y, double z,
        CallbackInfoReturnable<IInventory> cir) {
        if (!Config.enabled || !Config.optimizeHoppers) {
            return;
        }
        cir.setReturnValue(HopperHelper.findInventory(world, x, y, z));
    }

    @Inject(method = "func_145897_a", at = @At("HEAD"), cancellable = true, require = 0)
    private static void hydrogenium$skipItemSearchOverSolidBlock(World world, double x, double y, double z,
        CallbackInfoReturnable<EntityItem> cir) {
        if (!Config.enabled || !Config.optimizeHoppers) {
            return;
        }
        if (HopperHelper.isSolidBlockWithoutInventory(world, x, y, z)) {
            cir.setReturnValue(null);
        }
    }
}
