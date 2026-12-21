package com.marrybye.hydrogenium.mixins.ai;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.profiler.Profiler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.hydrogenium.Config;

/**
 * Iterator-free AI task scheduling. Active mutex bits give an O(1) fast path for canUse; the fallback loop over
 * executing tasks preserves the exact vanilla priority and interruptibility rules.
 */
@Mixin(EntityAITasks.class)
public abstract class MixinEntityAITasks {

    @Shadow
    public List<EntityAITasks.EntityAITaskEntry> taskEntries;

    @Shadow
    private List<EntityAITasks.EntityAITaskEntry> executingTaskEntries;

    @Shadow
    private Profiler theProfiler;

    @Shadow
    private int tickCount;

    @Shadow
    private int tickRate;

    @Unique
    private final ArrayList<EntityAITasks.EntityAITaskEntry> hydrogenium$startingTasks = new ArrayList<EntityAITasks.EntityAITaskEntry>();

    @Unique
    private int hydrogenium$activeMutexBits;

    @Unique
    private int hydrogenium$maxNonInterruptiblePriority = Integer.MIN_VALUE;

    @Inject(method = "onUpdateTasks", at = @At("HEAD"), cancellable = true, require = 0)
    private void hydrogenium$updateTasks(CallbackInfo ci) {
        if (!Config.enabled || !Config.optimizeAiTasks) {
            return;
        }
        ci.cancel();
        this.hydrogenium$runTasks();
    }

    @Unique
    private void hydrogenium$runTasks() {
        ArrayList<EntityAITasks.EntityAITaskEntry> starting = this.hydrogenium$startingTasks;
        starting.clear();
        List<EntityAITasks.EntityAITaskEntry> entries = this.taskEntries;
        List<EntityAITasks.EntityAITaskEntry> executing = this.executingTaskEntries;

        if (this.tickCount++ % this.tickRate == 0) {
            for (int i = 0; i < entries.size(); ++i) {
                EntityAITasks.EntityAITaskEntry entry = entries.get(i);
                int execIndex = executing.indexOf(entry);
                if (execIndex >= 0) {
                    if (this.hydrogenium$canUse(entry) && this.hydrogenium$canContinue(entry)) {
                        continue;
                    }
                    entry.action.resetTask();
                    executing.remove(execIndex);
                    this.hydrogenium$updateActiveMasks();
                }
                if (this.hydrogenium$canUse(entry) && entry.action.shouldExecute()) {
                    starting.add(entry);
                    executing.add(entry);
                    this.hydrogenium$updateActiveMasks();
                }
            }
        } else {
            for (int i = 0; i < executing.size();) {
                EntityAITasks.EntityAITaskEntry entry = executing.get(i);
                if (!entry.action.continueExecuting()) {
                    entry.action.resetTask();
                    executing.remove(i);
                    this.hydrogenium$updateActiveMasks();
                } else {
                    ++i;
                }
            }
        }

        this.theProfiler.startSection("goalStart");
        for (int i = 0; i < starting.size(); ++i) {
            EntityAITasks.EntityAITaskEntry entry = starting.get(i);
            this.theProfiler.startSection(
                entry.action.getClass()
                    .getSimpleName());
            entry.action.startExecuting();
            this.theProfiler.endSection();
        }
        this.theProfiler.endSection();

        this.theProfiler.startSection("goalTick");
        for (int i = 0; i < executing.size(); ++i) {
            executing.get(i).action.updateTask();
        }
        this.theProfiler.endSection();
    }

    @Unique
    private boolean hydrogenium$canContinue(EntityAITasks.EntityAITaskEntry entry) {
        this.theProfiler.startSection("canContinue");
        boolean result = entry.action.continueExecuting();
        this.theProfiler.endSection();
        return result;
    }

    @Unique
    private boolean hydrogenium$canUse(EntityAITasks.EntityAITaskEntry entry) {
        this.theProfiler.startSection("canUse");
        int mutexBits = entry.action.getMutexBits();
        if ((this.hydrogenium$activeMutexBits & mutexBits) == 0
            && this.hydrogenium$maxNonInterruptiblePriority <= entry.priority) {
            this.theProfiler.endSection();
            return true;
        }
        List<EntityAITasks.EntityAITaskEntry> executing = this.executingTaskEntries;
        for (int i = 0, size = executing.size(); i < size; ++i) {
            EntityAITasks.EntityAITaskEntry other = executing.get(i);
            if (other == entry) {
                continue;
            }
            if (entry.priority >= other.priority) {
                if ((mutexBits & other.action.getMutexBits()) != 0) {
                    this.theProfiler.endSection();
                    return false;
                }
            } else if (!other.action.isInterruptible()) {
                this.theProfiler.endSection();
                return false;
            }
        }
        this.theProfiler.endSection();
        return true;
    }

    @Unique
    private void hydrogenium$updateActiveMasks() {
        int mask = 0;
        int maxNonInterruptible = Integer.MIN_VALUE;
        List<EntityAITasks.EntityAITaskEntry> executing = this.executingTaskEntries;
        for (int i = 0, size = executing.size(); i < size; ++i) {
            EntityAITasks.EntityAITaskEntry entry = executing.get(i);
            mask |= entry.action.getMutexBits();
            if (!entry.action.isInterruptible() && entry.priority > maxNonInterruptible) {
                maxNonInterruptible = entry.priority;
            }
        }
        this.hydrogenium$activeMutexBits = mask;
        this.hydrogenium$maxNonInterruptiblePriority = maxNonInterruptible;
    }
}
