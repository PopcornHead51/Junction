package com.example.examplemod.message;

import com.example.examplemod.entities.EntityFireDragon;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.ilexiconn.llibrary.server.network.AbstractMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;

/**
 * Syncs fire breath particle/destruction coordinates between server and clients.
 *
 * syncType values:
 *   0 = stream particles (server → all clients)
 *   2 = rider stream (client → server, server relays as type 0)
 *   5 = fire bomb/explosion (server → all clients)
 */
public class MessageDragonSyncFire extends AbstractMessage<MessageDragonSyncFire> {

    public int dragonId;
    public double burnX, burnY, burnZ;
    public int syncType;

    public MessageDragonSyncFire() {}

    public MessageDragonSyncFire(int dragonId, double burnX, double burnY, double burnZ, int syncType) {
        this.dragonId = dragonId;
        this.burnX = burnX;
        this.burnY = burnY;
        this.burnZ = burnZ;
        this.syncType = syncType;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        dragonId = buf.readInt();
        burnX    = buf.readDouble();
        burnY    = buf.readDouble();
        burnZ    = buf.readDouble();
        syncType = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeDouble(burnX);
        buf.writeDouble(burnY);
        buf.writeDouble(burnZ);
        buf.writeInt(syncType);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onClientReceived(Minecraft mc, MessageDragonSyncFire msg, EntityPlayer player,
                                 MessageContext ctx) {
        if (player.worldObj == null) return;
        Entity entity = player.worldObj.getEntityByID(msg.dragonId);
        if (entity instanceof EntityFireDragon) {
            // Received from server — stimulate client-side particles (syncType=2 routes to client particle pass)
        }
    }

    @Override
    public void onServerReceived(MinecraftServer server, MessageDragonSyncFire msg,
                                 EntityPlayer player, MessageContext ctx) {
        if (player.worldObj == null) return;
        Entity entity = player.worldObj.getEntityByID(msg.dragonId);
        if (entity instanceof EntityFireDragon) {
            // Received from riding client — relay to all clients and apply server-side destruction
        }
    }
}
