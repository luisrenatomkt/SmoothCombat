package com.smoothcombat.animation;

import com.smoothcombat.util.MathUtil;

/**
 * Logica pura (sem classes do Minecraft) que decide qual progresso de swing deve ser mostrado.
 *
 * Como o swing funciona no 1.8.9 (EntityLivingBase):
 *  - a cada tick, swingProgress = swingProgressInt / duracao (0, 1/8, 2/8 ... 7/8);
 *  - getSwingProgress(partialTicks) interpola linearmente prev -> atual;
 *  - quando o swing acaba (ou e reiniciado no meio, o que o jogo permite apos 50%), o valor
 *    atual volta para 0 e a interpolacao vai de prev ate 1.0 (tratando o salto como "wrap").
 *
 * Esta classe mantem exatamente os mesmos instantes de inicio e fim do jogo e so remodela o
 * caminho entre eles. Nada aqui lida com tempo, entao e impossivel atrasar um golpe.
 */
public final class SwingMath {

    /** Abaixo disso consideramos o swing parado/imperceptivel e nao mexemos em nada. */
    private static final float EPSILON = 1.0E-4F;

    private SwingMath() {
    }

    /** Progresso bruto do jogo; equivale a EntityLivingBase#getSwingProgress. */
    public static float rawProgress(float prev, float current, float partialTicks) {
        float delta = current - prev;
        if (delta < 0.0F) {
            delta += 1.0F;
        }
        return prev + delta * partialTicks;
    }

    /**
     * Progresso a ser exibido.
     *
     * @param prev            prevSwingProgress
     * @param current         swingProgress
     * @param swingInProgress isSwingInProgress (diferencia fim normal de reinicio no meio do golpe)
     * @param partialTicks    fracao do tick atual (0..1)
     * @param curve           curva escolhida
     * @param strength        forca real da curva (ver {@link CurveType#strengthFor(float)})
     * @return o progresso bruto, se nada deve mudar, ou o progresso suavizado
     */
    public static float smooth(float prev, float current, boolean swingInProgress,
                               float partialTicks, CurveType curve, float strength) {
        partialTicks = MathUtil.clamp01(partialTicks);
        float raw = rawProgress(prev, current, partialTicks);

        if (strength <= EPSILON || raw <= EPSILON) {
            return raw; // desligado ou sem swing: vanilla puro
        }

        boolean wrapped = current < prev;
        if (wrapped && swingInProgress) {
            // Novo clique no meio do golpe: o jogo "termina" o swing antigo em 1 tick e reinicia.
            // Sem tratamento, o ponto de partida mostrado mudaria de g(prev) para prev, causando
            // um pulo. Aqui seguimos em linha reta de g(prev) ate 1.0 (repouso), chegando no
            // mesmo instante do vanilla e sem amortecer antes de um golpe que ja vai recomecar.
            float start = curve.apply(prev, strength);
            float span = 1.0F - prev;
            float t = span > EPSILON ? (raw - prev) / span : 1.0F;
            return start + (1.0F - start) * MathUtil.clamp01(t);
        }

        return curve.apply(raw, strength);
    }
}
