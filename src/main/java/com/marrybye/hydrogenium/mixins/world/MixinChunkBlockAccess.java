package com.marrybye.hydrogenium.mixins.world;

import java.util.concurrent.Callable;

import net.minecraft.block.Block;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.init.Blocks;
import net.minecraft.util.ReportedException;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.hydrogenium.Config;

@Mixin(Chunk.class)
public abstract class MixinChunkBlockAccess {

    @Shadow
    private ExtendedBlockStorage[] storageArrays;

    @Inject(method = "getBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$getBlock(final int x, final int y, final int z, CallbackInfoReturnable<Block> cir) {
        if (!Config.enabled || !Config.optimizeChunkBlockAccess) {
            return;
        }
        Block block = Blocks.air;
        int sectionIndex = y >> 4;
        if (sectionIndex >= 0 && sectionIndex < this.storageArrays.length) {
            ExtendedBlockStorage section = this.storageArrays[sectionIndex];
            if (section != null && !section.isEmpty()) {
                try {
                    block = section.getBlockByExtId(x, y & 15, z);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Getting block");
                    CrashReportCategory category = crashReport.makeCategory("Block being got");
                    category.addCrashSectionCallable("Location", new Callable<String>() {

                        @Override
                        public String call() {
                            return CrashReportCategory.getLocationInfo(x, y, z);
                        }
                    });
                    throw new ReportedException(crashReport);
                }
            }
        }
        cir.setReturnValue(block);
    }

    @Inject(method = "getBlockMetadata", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$getBlockMetadata(int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        if (!Config.enabled || !Config.optimizeChunkBlockAccess) {
            return;
        }
        int sectionIndex = y >> 4;
        if (sectionIndex >= 0 && sectionIndex < this.storageArrays.length) {
            ExtendedBlockStorage section = this.storageArrays[sectionIndex];
            if (section != null) {
                cir.setReturnValue(section.getExtBlockMetadata(x, y & 15, z));
                return;
            }
        }
        cir.setReturnValue(0);
    }
}
