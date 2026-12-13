package com.smoothcombat;

import com.smoothcombat.command.SmoothCombatCommand;
import com.smoothcombat.config.SmoothCombatConfig;
import com.smoothcombat.event.ClientEvents;
import com.smoothcombat.render.SwingRenderHandler;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

/**
 * SmoothCombat - suavizacao visual das animacoes de ataque (exclusivamente client-side).
 *
 * O mod nao envia pacotes, nao altera nenhuma mecanica e nao usa Mixin/ASM: somente eventos
 * do Forge. Ele remodela o progresso do swing apenas durante a renderizacao de cada quadro e
 * restaura os valores originais ao fim do quadro.
 */
@Mod(modid = SmoothCombat.MODID,
        name = SmoothCombat.NAME,
        version = SmoothCombat.VERSION,
        acceptedMinecraftVersions = "[1.8.9]",
        clientSideOnly = true,
        acceptableRemoteVersions = "*",
        guiFactory = "com.smoothcombat.config.SmoothCombatGuiFactory")
public class SmoothCombat {

    public static final String MODID = "smoothcombat";
    public static final String NAME = "SmoothCombat";
    /** Mantenha igual a mod_version em gradle.properties. */
    public static final String VERSION = "1.0.0";

    private static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        SmoothCombatConfig.init(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // Eventos de renderizacao do Forge ficam no barramento do Forge...
        MinecraftForge.EVENT_BUS.register(new SwingRenderHandler());
        // ...e eventos de tick, teclado e configuracao ficam no barramento do FML (1.8.9).
        FMLCommonHandler.instance().bus().register(new ClientEvents());

        ClientRegistry.registerKeyBinding(ClientEvents.TOGGLE_KEY);
        ClientCommandHandler.instance.registerCommand(new SmoothCombatCommand());

        logger.info("{} {} carregado (enabled={}, smoothness={}, curve={})", NAME, VERSION,
                SmoothCombatConfig.enabled, SmoothCombatConfig.smoothness, SmoothCombatConfig.curve);
    }
}
