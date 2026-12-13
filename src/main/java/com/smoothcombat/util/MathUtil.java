package com.smoothcombat.util;

/** Utilidades numericas pequenas, sem dependencia do Minecraft (testaveis isoladamente). */
public final class MathUtil {

    private MathUtil() {
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static float clamp01(float value) {
        return clamp(value, 0.0F, 1.0F);
    }
}
