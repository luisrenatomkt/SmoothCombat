package com.smoothcombat.config;

import com.smoothcombat.SmoothCombat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.common.config.ConfigElement;

import java.util.List;

/** Tela de configuracao (Mods -> SmoothCombat -> Config). O botao "Default" restaura os padroes. */
public class SmoothCombatConfigScreen extends GuiConfig {

    @SuppressWarnings({"unchecked", "rawtypes"})
    public SmoothCombatConfigScreen(GuiScreen parent) {
        super(parent,
                (List<IConfigElement>) new ConfigElement(
                        SmoothCombatConfig.getConfig().getCategory(SmoothCombatConfig.CATEGORY))
                        .getChildElements(),
                SmoothCombat.MODID,
                false,
                false,
                I18n.format("smoothcombat.config.title"));
    }
}
