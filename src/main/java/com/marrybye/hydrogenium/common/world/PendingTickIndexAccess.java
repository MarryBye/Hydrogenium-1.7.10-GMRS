package com.marrybye.hydrogenium.common.world;

/** Implemented by the WorldServer mixin so world unload events can clear per-world tick indexes. */
public interface PendingTickIndexAccess {

    void hydrogenium$clearPendingIndex();
}
