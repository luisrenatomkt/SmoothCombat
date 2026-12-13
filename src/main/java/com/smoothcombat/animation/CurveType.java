package com.smoothcombat.animation;

import com.smoothcombat.util.MathUtil;

/**
 * Curvas de reformatacao do progresso do swing.
 *
 * Todas cumprem as mesmas garantias, que sao o que mantem o mod "vanilla":
 *  - f(0) = 0 e f(1) = 1 (o swing comeca e termina exatamente nos mesmos instantes do jogo);
 *  - estritamente crescente (a espada nunca "volta atras" durante o golpe);
 *  - com strength = 0 a curva e a identidade (comportamento 100% vanilla).
 *
 * "strength" e o fator de mistura entre a curva linear do jogo e a curva suavizada.
 */
public enum CurveType {

    /**
     * Padrao. O inicio do golpe permanece identico ao vanilla (velocidade inicial = 1, sem
     * atraso perceptivel no clique) e somente o final e amortecido: a espada pousa na posicao
     * de repouso com velocidade reduzida em vez de "bater" nela. f(p) = p + k * p^2 * (1 - p).
     */
    SOFT_LANDING(0.90F) {
        @Override
        public float apply(float p, float strength) {
            p = MathUtil.clamp01(p);
            return p + strength * p * p * (1.0F - p);
        }
    },

    /**
     * Ease-in-out classico (smoothstep) misturado com a curva linear. Suaviza inicio e fim,
     * mas atrasa levemente o inicio visual do golpe; por isso nao e o padrao.
     * f(p) = p + k * (p^2 * (3 - 2p) - p).
     */
    SMOOTHSTEP(0.85F) {
        @Override
        public float apply(float p, float strength) {
            p = MathUtil.clamp01(p);
            float eased = p * p * (3.0F - 2.0F * p);
            return p + strength * (eased - p);
        }
    };

    private final float maxStrength;

    CurveType(float maxStrength) {
        this.maxStrength = maxStrength;
    }

    /** Forca maxima segura (sempre &lt; 1, garantindo curva estritamente crescente). */
    public float maxStrength() {
        return maxStrength;
    }

    /** Converte o slider de "Smoothness" (0..1) na forca real da curva. */
    public float strengthFor(float smoothness) {
        return MathUtil.clamp01(smoothness) * maxStrength;
    }

    /** Aplica a curva ao progresso p (0..1) com a forca informada. */
    public abstract float apply(float p, float strength);

    public static CurveType fromName(String name) {
        if (name != null) {
            for (CurveType type : values()) {
                if (type.name().equalsIgnoreCase(name.trim())) {
                    return type;
                }
            }
        }
        return SOFT_LANDING;
    }

    public static String[] names() {
        CurveType[] all = values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) {
            names[i] = all[i].name();
        }
        return names;
    }
}
