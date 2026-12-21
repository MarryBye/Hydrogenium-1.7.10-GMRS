package com.marrybye.hydrogenium.common.math;

/** Compact 4096-entry sine table that fits in L1 cache. */
public final class MathHelperTables {

    private static final int SIZE = 4096;
    private static final int MASK = SIZE - 1;
    private static final float SCALE = 10430.378F / 16.0F;
    private static final float[] SIN_TABLE = new float[SIZE];

    static {
        for (int i = 0; i < SIZE; i++) {
            SIN_TABLE[i] = (float) Math.sin((double) i * (Math.PI * 2.0D) / (double) SIZE);
        }
    }

    private MathHelperTables() {}

    public static float sin(float value) {
        return SIN_TABLE[(int) (value * SCALE) & MASK];
    }

    public static float cos(float value) {
        return SIN_TABLE[(int) (value * SCALE + 1024.0F) & MASK];
    }
}
