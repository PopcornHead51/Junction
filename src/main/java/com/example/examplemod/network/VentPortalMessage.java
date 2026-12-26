package com.example.examplemod.network;

import com.example.examplemod.immersive.VentPortals;
import com.example.examplemod.immersive.VentPortalsClient;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

import java.util.UUID;

/** Lets every player choose between see-through vent portals and the plain teleporters. */
public class VentPortalMessage {

    /** Server to client, on login: which do you want? */
    public static class Request implements IMessage {

        public Request() { }

        @Override
        public void fromBytes(ByteBuf buf) { }

        @Override
        public void toBytes(ByteBuf buf) { }
    }

    /** Client to server: the answer, sent again whenever it changes. */
    public static class Choice implements IMessage {

        boolean immersive;
        UUID clientId = new UUID(0, 0);

        public Choice() { }

        public Choice(boolean immersive, UUID clientId) {
            this.immersive = immersive;
            this.clientId = clientId;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            immersive = buf.readBoolean();
            clientId = new UUID(buf.readLong(), buf.readLong());
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeBoolean(immersive);
            buf.writeLong(clientId.getMostSignificantBits());
            buf.writeLong(clientId.getLeastSignificantBits());
        }
    }

    public static class RequestHandler implements IMessageHandler<Request, Choice> {

        @Override
        public Choice onMessage(Request message, MessageContext ctx) {
            // Only ever runs on a client, so a dedicated server never loads the class behind this.
            return VentPortalsClient.answer();
        }
    }

    public static class ChoiceHandler implements IMessageHandler<Choice, IMessage> {

        @Override
        public IMessage onMessage(Choice message, MessageContext ctx) {
            VentPortals.choose(ctx.getServerHandler().playerEntity, message.immersive, message.clientId);
            return null;
        }
    }
}
