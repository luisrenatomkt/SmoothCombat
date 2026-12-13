package com.smoothcombat.render;

import com.smoothcombat.config.SmoothCombatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Ganchos de renderizacao (barramento MinecraftForge.EVENT_BUS).
 *
 *  - RenderHandEvent: disparado imediatamente antes da mao/espada em primeira pessoa ser
 *    desenhada pelo ItemRenderer. Nao cancelamos o evento; so ajustamos o progresso do swing.
 *  - RenderPlayerEvent.Pre/Post: envolve o desenho do modelo de um jogador (terceira pessoa e
 *    outros jogadores).
 *
 * A restauracao dos valores acontece no Post / no fim do quadro (ver ClientEvents).
 */
public class SwingRenderHandler {

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        if (!SmoothCombatConfig.enabled || !SmoothCombatConfig.firstPerson) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.thePlayer;
        if (player == null || mc.gameSettings.thirdPersonView != 0 || mc.getRenderViewEntity() != player) {
            return;
        }
        SwingStateGuard.apply(player, SwingStateGuard.KIND_FIRST_PERSON, FrameClock.getPartialTicks());
    }

    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (!SmoothCombatConfig.enabled || !SmoothCombatConfig.thirdPerson) {
            return;
        }
        SwingStateGuard.apply(event.entityPlayer, SwingStateGuard.KIND_MODEL, FrameClock.getPartialTicks());
    }

    @SubscribeEvent
    public void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        // Sempre restaura (mesmo se o mod foi desligado no meio do quadro): e inofensivo se nada foi aplicado.
        SwingStateGuard.restore(event.entityPlayer, SwingStateGuard.KIND_MODEL);
    }

    /** Chamado pelo ClientEvents para restaurar qualquer estado pendente. */
    public static void restoreAll() {
        SwingStateGuard.restoreAll();
    }
}
