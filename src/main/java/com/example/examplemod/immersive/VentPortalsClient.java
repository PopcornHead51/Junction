package com.example.examplemod.immersive;

import com.example.examplemod.network.ModNetwork;
import com.example.examplemod.network.VentPortalMessage;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;

/**
 * Client only. See-through vent portals follow the video settings: Fancy graphics turns them on, Fast turns them
 * off. The server is told on login and whenever the setting changes during play.
 */
public class VentPortalsClient {

    /** What this server was last told, or null if it has not asked. */
    private static Boolean told;

    private static boolean wanted() {
        return VentPortals.enabledInConfig() && Minecraft.getMinecraft().gameSettings.fancyGraphics;
    }

    public static VentPortalMessage.Choice answer() {
        Minecraft client = Minecraft.getMinecraft();
        if (client.thePlayer == null) return null;
        told = wanted();
        return new VentPortalMessage.Choice(told, client.thePlayer.getUniqueID());
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || told == null) return;
        if (Minecraft.getMinecraft().thePlayer == null) {
            told = null; // Disconnected. The next server asks for itself.
        } else if (told != wanted()) {
            ModNetwork.INSTANCE.sendToServer(answer());
        }
    }
}
