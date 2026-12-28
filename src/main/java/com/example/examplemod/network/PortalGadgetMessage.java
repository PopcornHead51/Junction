package com.example.examplemod.network;

import com.example.examplemod.immersive.PortalGadget;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

/** Client to server: something was done with the portal gadget in hand. */
public class PortalGadgetMessage implements IMessage {

    public int action, stage;
    public NBTTagCompound data;

    public PortalGadgetMessage() { }

    /** @param stage the step the player saw, so that the server can ignore a click meant for another one */
    public PortalGadgetMessage(PortalGadget.Action action, PortalGadget.Stage stage, NBTTagCompound data) {
        this.action = action.ordinal();
        this.stage = stage.ordinal();
        this.data = data;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        action = buf.readByte();
        stage = buf.readByte();
        data = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(action);
        buf.writeByte(stage);
        ByteBufUtils.writeTag(buf, data);
    }

    public static class Handler implements IMessageHandler<PortalGadgetMessage, IMessage> {

        @Override
        public IMessage onMessage(PortalGadgetMessage message, MessageContext ctx) {
            PortalGadget.receive(ctx.getServerHandler().playerEntity, message);
            return null;
        }
    }
}
