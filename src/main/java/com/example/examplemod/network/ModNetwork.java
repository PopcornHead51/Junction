package com.example.examplemod.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class ModNetwork {

    // Channel names are capped at 20 characters.
    public static final SimpleNetworkWrapper INSTANCE =
            NetworkRegistry.INSTANCE.newSimpleChannel("examplemod");

    private static int nextId = 0;

    /** Call from preInit. */
    public static void init() {
        INSTANCE.registerMessage(
                PlayerLevelPacket.Handler.class,
                PlayerLevelPacket.class,
                nextId++,
                Side.CLIENT);
        INSTANCE.registerMessage(
                VentPortalMessage.RequestHandler.class,
                VentPortalMessage.Request.class,
                nextId++,
                Side.CLIENT);
        INSTANCE.registerMessage(
                VentPortalMessage.ChoiceHandler.class,
                VentPortalMessage.Choice.class,
                nextId++,
                Side.SERVER);
        INSTANCE.registerMessage(
                PortalGadgetMessage.Handler.class,
                PortalGadgetMessage.class,
                nextId++,
                Side.SERVER);
        INSTANCE.registerMessage(
                PortalMotionMessage.Handler.class,
                PortalMotionMessage.class,
                nextId++,
                Side.CLIENT);
    }
}
