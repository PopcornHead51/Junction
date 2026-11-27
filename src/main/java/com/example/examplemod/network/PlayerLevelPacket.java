package com.example.examplemod.network;

import com.example.examplemod.event.PlayerLevelProperties;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Server -> client. Carries the packed progression flags so the client-side
 * EntityPlayer reports the correct level (extended properties NBT is only
 * ever read on the server).
 */
public class PlayerLevelPacket implements IMessage {

    private int flags;

    // Required no-arg constructor for reflection.
    public PlayerLevelPacket() {}

    public PlayerLevelPacket(int flags) {
        this.flags = flags;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.flags = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.flags);
    }

    public static class Handler implements IMessageHandler<PlayerLevelPacket, IMessage> {
        @Override
        public IMessage onMessage(PlayerLevelPacket message, MessageContext ctx) {
            if (ctx.side != Side.CLIENT) return null;
            ClientApply.apply(message.flags);
            return null;
        }
    }

    /**
     * Kept in its own @SideOnly class so that touching Minecraft.class can
     * never happen during class loading on a dedicated server.
     */
    @SideOnly(Side.CLIENT)
    private static class ClientApply {
        static void apply(int flags) {
            EntityPlayer player = Minecraft.getMinecraft().thePlayer;
            if (player == null) return;

            PlayerLevelProperties props = PlayerLevelProperties.get(player);
            if (props != null) props.setFlags(flags);
        }
    }
}
