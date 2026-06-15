/**
 * This file contains code derived from Aetheria (JEF), originally licensed
 * under the Aetheria Mod License (AML-1.0).
 * Original source: https://github.com/[your-org]/[your-repo]
 *<p>
 * Copyright (C) [year] Hamlock and Contributors
 * Licensed under AML-1.0
 */
package com.github.ginafro1.videoutility.command;

import com.github.ginafro1.videoutility.init.RegisterEvents;
import com.github.ginafro1.videoutility.utils.ChatUtils;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@RegisterEvents
public class CommandIntercept {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onChat(ClientChatReceivedEvent event) {
        String msg = String.valueOf(event.message);
        String firstWord = CommandRegistry.firstWordOf(msg);
        if (CommandRegistry.isRegistered(firstWord)) {
            event.setCanceled(true);
            redirectToCommand(msg);
        }
    }

    private static void redirectToCommand(String msg) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            ChatUtils.sendChatCommand("/" + msg);
        } else {
            ChatUtils.sendMessage("§c[ATHR] §7You must be in a world to use commands.");
        }
    }
}
