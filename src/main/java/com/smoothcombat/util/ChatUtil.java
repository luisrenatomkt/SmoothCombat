package com.smoothcombat.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

/** Mensagens locais no chat (nunca enviadas ao servidor). */
public final class ChatUtil {

    private static final String PREFIX = EnumChatFormatting.AQUA + "[SmoothCombat] " + EnumChatFormatting.RESET;

    private ChatUtil() {
    }

    public static void send(String message) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(PREFIX + message));
        }
    }
}
