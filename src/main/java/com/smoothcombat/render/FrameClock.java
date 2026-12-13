package com.smoothcombat.render;

/** Guarda o partialTicks do quadro atual (publicado pelo RenderTickEvent START). */
public final class FrameClock {

    private static float partialTicks;

    private FrameClock() {
    }

    public static float getPartialTicks() {
        return partialTicks;
    }

    public static void setPartialTicks(float value) {
        partialTicks = value;
    }
}
