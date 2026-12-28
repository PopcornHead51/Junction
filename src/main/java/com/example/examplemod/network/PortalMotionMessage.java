package com.example.examplemod.network;

import com.example.examplemod.immersive.PortalMotionClient;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

/** Server to client: all moving portals and how they move, on login and whenever that changes. */
public class PortalMotionMessage implements IMessage {

    NBTTagCompound portals;

    public PortalMotionMessage() { }

    public PortalMotionMessage(NBTTagCompound portals) {
        this.portals = portals;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        portals = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, portals);
    }

    public static class Handler implements IMessageHandler<PortalMotionMessage, IMessage> {

        @Override
        public IMessage onMessage(PortalMotionMessage message, MessageContext ctx) {
            // Only ever runs on a client, so a dedicated server never loads the class behind this.
            if (message.portals != null) PortalMotionClient.receive(message.portals);
            return null;
        }
    }
}
