package com.example.examplemod.Rendering.Entity;

import net.minecraft.util.MathHelper;

/**
 * Simplified custom animation handler for 1.7.10 Forge.
 * Handles Catmull–Rom interpolation and keyframe-based animation timing.
 */
public class CustomModelAnimation {

    // Keyframe data (in seconds; total length 0.6667)
    private static final float[][] BONE_ROT_XYZ = {
            {0.0F, 0.0F, 0.0F},
            {17.4375F, 1.5018F, 25.2303F},
            {0.0F, 0.0F, 0.0F}
    };
    private static final float[][] BONE2_ROT_XYZ = {
            {0.0F, 0.0F, 0.0F},
            {15.0F, 0.0F, 25.0F},
            {0.0F, 0.0F, 0.0F}
    };

    private static final float[] TIMES = {0.0F, 0.3333F, 0.6667F};
    private static final float LENGTH = 0.6667F; // seconds
    private static final boolean LOOP = true;

    public static float animationLength() {
        return LENGTH;
    }

    /**
     * Returns Catmull–Rom interpolation for 3D rotation vector.
     */
    public static float[] getInterpolatedBoneRotation(float time, float partialTicks) {
        return interpolateCatmullRom(time, TIMES, BONE_ROT_XYZ);
    }

    public static float[] getInterpolatedBone2Rotation(float time, float partialTicks) {
        return interpolateCatmullRom(time, TIMES, BONE2_ROT_XYZ);
    }

    private static float[] interpolateCatmullRom(float time, float[] times, float[][] values) {
        // Looping behavior
        float total = times[times.length - 1];
        time = (time % total + total) % total;

        // Find keyframe segment
        int i;
        for (i = 0; i < times.length - 1; i++) {
            if (time >= times[i] && time <= times[i + 1]) break;
        }

        float t0 = (i > 0) ? times[i - 1] : times[i];
        float t1 = times[i];
        float t2 = times[i + 1];
        float t3 = (i + 2 < times.length) ? times[i + 2] : times[i + 1];

        float localT = (time - t1) / (t2 - t1);

        float[] p0 = (i > 0) ? values[i - 1] : values[i];
        float[] p1 = values[i];
        float[] p2 = values[i + 1];
        float[] p3 = (i + 2 < values.length) ? values[i + 2] : values[i + 1];

        float[] result = new float[3];
        for (int j = 0; j < 3; j++) {
            result[j] = catmullRom(p0[j], p1[j], p2[j], p3[j], localT);
        }
        return result;
    }

    private static float catmullRom(float p0, float p1, float p2, float p3, float t) {
        return 0.5F * ((2.0F * p1)
                + (-p0 + p2) * t
                + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * t * t
                + (-p0 + 3.0F * p1 - 3.0F * p2 + p3) * t * t * t);
    }
}
