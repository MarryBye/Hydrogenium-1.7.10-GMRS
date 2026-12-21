package com.marrybye.hydrogenium.common;

import net.minecraft.world.WorldServer;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.hydrogenium.common.spawn.OptimizedSpawner;
import com.marrybye.hydrogenium.common.world.PendingTickIndexAccess;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class WorldEventHandler {

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world instanceof WorldServer) {
            WorldServer world = (WorldServer) event.world;
            OptimizedSpawner.onWorldUnload(world);
            if (world instanceof PendingTickIndexAccess) {
                ((PendingTickIndexAccess) world).hydrogenium$clearPendingIndex();
            }
        }
    }
}
