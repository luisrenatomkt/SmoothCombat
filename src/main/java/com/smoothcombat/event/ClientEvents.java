package com.smoothcombat.event;

import com.smoothcombat.SmoothCombat;
import com.smoothcombat.config.SmoothCombatConfig;
import com.smoothcombat.render.FrameClock;
import com.smoothcombat.render.SwingRenderHandler;
import com.smoothcombat.util.ChatUtil;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/** Eventos do barramento FML (1.8.9): ciclo do quadro, teclado e alteracoes de configuracao. */
public class ClientEvents {

    /** Sem tecla padrao (evita conflitos); o jogador escolhe em Opcoes -> Controles. */
    public static final KeyBinding TOGGLE_KEY =
            new KeyBinding("key.smoothcombat.toggle", Keyboard.KEY_NONE, "key.categories.smoothcombat");

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            FrameClock.setPartialTicks(event.renderTickTime);
        }
        // START: defensivo. END: devolve ao jogo os valores originais do swing, depois do quadro inteiro.
        SwingRenderHandler.restoreAll();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            SwingRenderHandler.restoreAll(); // a logica de tick nunca enxerga valores alterados
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (TOGGLE_KEY.isPressed()) {
            SmoothCombatConfig.setEnabled(!SmoothCombatConfig.enabled);
            ChatUtil.send(SmoothCombatConfig.enabled ? "\u00a7aLigado" : "\u00a7cDesligado (vanilla)");
        }
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (SmoothCombat.MODID.equals(event.modID)) {
            SmoothCombatConfig.sync();
        }
    }
}
