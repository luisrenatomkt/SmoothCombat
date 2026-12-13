package com.smoothcombat.config;

import com.smoothcombat.animation.CurveType;
import com.smoothcombat.util.MathUtil;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Configuracao persistente (config/smoothcombat.cfg). Os valores lidos pelo codigo de render sao
 * campos estaticos simples, ja validados e limitados, atualizados por {@link #sync()}.
 */
public final class SmoothCombatConfig {

    public static final String CATEGORY = Configuration.CATEGORY_GENERAL;

    public static final boolean DEFAULT_ENABLED = true;
    public static final double DEFAULT_SMOOTHNESS = 0.5D;
    public static final double MIN_SMOOTHNESS = 0.0D;
    public static final double MAX_SMOOTHNESS = 1.0D;
    public static final String DEFAULT_CURVE = CurveType.SOFT_LANDING.name();
    public static final boolean DEFAULT_FIRST_PERSON = true;
    public static final boolean DEFAULT_THIRD_PERSON = true;

    // Valores efetivos (somente leitura para o resto do mod)
    public static boolean enabled = DEFAULT_ENABLED;
    public static float smoothness = (float) DEFAULT_SMOOTHNESS;
    public static CurveType curve = CurveType.SOFT_LANDING;
    public static boolean firstPerson = DEFAULT_FIRST_PERSON;
    public static boolean thirdPerson = DEFAULT_THIRD_PERSON;

    private static Configuration config;
    private static Property propEnabled;
    private static Property propSmoothness;
    private static Property propCurve;
    private static Property propFirstPerson;
    private static Property propThirdPerson;

    private SmoothCombatConfig() {
    }

    public static void init(File file) {
        config = new Configuration(file);
        sync();
    }

    public static Configuration getConfig() {
        return config;
    }

    /** Le o arquivo/GUI, valida, atualiza os campos estaticos e grava se algo mudou. */
    public static void sync() {
        propEnabled = config.get(CATEGORY, "enabled", DEFAULT_ENABLED,
                "Liga/desliga o Smooth Combat. Desligado = animacao 100% vanilla.");
        propEnabled.setLanguageKey("smoothcombat.config.enabled");

        propSmoothness = config.get(CATEGORY, "smoothness", DEFAULT_SMOOTHNESS,
                "Intensidade da suavizacao (0.0 = vanilla, 1.0 = maximo seguro).",
                MIN_SMOOTHNESS, MAX_SMOOTHNESS);
        propSmoothness.setLanguageKey("smoothcombat.config.smoothness");

        propCurve = config.get(CATEGORY, "curve", DEFAULT_CURVE,
                "Curva de suavizacao: SOFT_LANDING (padrao, sem atraso no inicio do golpe) "
                        + "ou SMOOTHSTEP (ease-in-out, atrasa levemente o inicio).",
                CurveType.names());
        propCurve.setLanguageKey("smoothcombat.config.curve");

        propFirstPerson = config.get(CATEGORY, "firstPerson", DEFAULT_FIRST_PERSON,
                "Aplica a suavizacao na espada da primeira pessoa.");
        propFirstPerson.setLanguageKey("smoothcombat.config.firstPerson");

        propThirdPerson = config.get(CATEGORY, "thirdPerson", DEFAULT_THIRD_PERSON,
                "Aplica a suavizacao no modelo dos jogadores (terceira pessoa e outros jogadores).");
        propThirdPerson.setLanguageKey("smoothcombat.config.thirdPerson");

        List<String> order = new ArrayList<String>();
        order.add("enabled");
        order.add("smoothness");
        order.add("curve");
        order.add("firstPerson");
        order.add("thirdPerson");
        config.setCategoryPropertyOrder(CATEGORY, order);

        enabled = propEnabled.getBoolean(DEFAULT_ENABLED);
        smoothness = (float) MathUtil.clamp(propSmoothness.getDouble(DEFAULT_SMOOTHNESS),
                MIN_SMOOTHNESS, MAX_SMOOTHNESS);
        curve = CurveType.fromName(propCurve.getString());
        firstPerson = propFirstPerson.getBoolean(DEFAULT_FIRST_PERSON);
        thirdPerson = propThirdPerson.getBoolean(DEFAULT_THIRD_PERSON);

        if (config.hasChanged()) {
            config.save();
        }
    }

    public static void setEnabled(boolean value) {
        propEnabled.setValue(value);
        sync();
    }

    public static void setSmoothness(double value) {
        propSmoothness.setValue(MathUtil.clamp(value, MIN_SMOOTHNESS, MAX_SMOOTHNESS));
        sync();
    }

    public static void setCurve(CurveType type) {
        propCurve.setValue(type.name());
        sync();
    }

    /** Restaura todos os valores para o padrao e grava no disco. */
    public static void resetToDefaults() {
        propEnabled.setValue(DEFAULT_ENABLED);
        propSmoothness.setValue(DEFAULT_SMOOTHNESS);
        propCurve.setValue(DEFAULT_CURVE);
        propFirstPerson.setValue(DEFAULT_FIRST_PERSON);
        propThirdPerson.setValue(DEFAULT_THIRD_PERSON);
        sync();
    }

    /** Forca real da curva (0 = vanilla) com os limites seguros da curva escolhida. */
    public static float effectiveStrength() {
        return curve.strengthFor(smoothness);
    }
}
