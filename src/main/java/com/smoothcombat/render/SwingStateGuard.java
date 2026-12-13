package com.smoothcombat.render;

import com.smoothcombat.animation.SwingMath;
import com.smoothcombat.config.SmoothCombatConfig;
import net.minecraft.entity.EntityLivingBase;

import java.util.ArrayList;
import java.util.List;

/**
 * Aplica o progresso suavizado numa entidade SOMENTE enquanto ela e desenhada e devolve os
 * valores originais logo depois.
 *
 * Como funciona: o jogo le o swing por EntityLivingBase#getSwingProgress(partialTicks), que
 * interpola prevSwingProgress -> swingProgress. Calculamos o valor suavizado e gravamos o MESMO
 * valor nos dois campos; assim a interpolacao devolve exatamente o valor suavizado. Os campos
 * voltam ao original antes de qualquer logica de tick, entao a simulacao do jogo (ataques,
 * hit registration, pacotes) nunca enxerga um valor alterado.
 */
final class SwingStateGuard {

    static final int KIND_FIRST_PERSON = 0;
    static final int KIND_MODEL = 1;

    /** Margem abaixo da qual a diferenca e invisivel e nao vale mexer nos campos. */
    private static final float MIN_DIFFERENCE = 1.0E-5F;

    private static final class Saved {
        final EntityLivingBase entity;
        final int kind;
        final float prev;
        final float current;

        Saved(EntityLivingBase entity, int kind, float prev, float current) {
            this.entity = entity;
            this.kind = kind;
            this.prev = prev;
            this.current = current;
        }
    }

    private static final List<Saved> SAVED = new ArrayList<Saved>();

    private SwingStateGuard() {
    }

    /** @return true se os campos foram alterados (e precisam ser restaurados). */
    static boolean apply(EntityLivingBase entity, int kind, float partialTicks) {
        if (entity == null || has(entity)) {
            return false; // ja aplicado neste quadro (ex.: duas passadas do anaglyph): nunca aplicar duas vezes
        }
        float prev = entity.prevSwingProgress;
        float current = entity.swingProgress;

        float raw = SwingMath.rawProgress(prev, current, partialTicks);
        float shown = SwingMath.smooth(prev, current, entity.isSwingInProgress, partialTicks,
                SmoothCombatConfig.curve, SmoothCombatConfig.effectiveStrength());

        if (Math.abs(shown - raw) < MIN_DIFFERENCE) {
            return false;
        }

        SAVED.add(new Saved(entity, kind, prev, current));
        entity.prevSwingProgress = shown;
        entity.swingProgress = shown;
        return true;
    }

    static void restore(EntityLivingBase entity, int kind) {
        for (int i = SAVED.size() - 1; i >= 0; i--) {
            Saved saved = SAVED.get(i);
            if (saved.entity == entity && saved.kind == kind) {
                saved.entity.prevSwingProgress = saved.prev;
                saved.entity.swingProgress = saved.current;
                SAVED.remove(i);
                return;
            }
        }
    }

    /** Rede de seguranca: restaura tudo que ficou pendente (ex.: outro mod cancelou um evento Post). */
    static void restoreAll() {
        for (int i = SAVED.size() - 1; i >= 0; i--) {
            Saved saved = SAVED.get(i);
            saved.entity.prevSwingProgress = saved.prev;
            saved.entity.swingProgress = saved.current;
        }
        SAVED.clear();
    }

    private static boolean has(EntityLivingBase entity) {
        for (int i = 0; i < SAVED.size(); i++) {
            if (SAVED.get(i).entity == entity) {
                return true;
            }
        }
        return false;
    }
}
