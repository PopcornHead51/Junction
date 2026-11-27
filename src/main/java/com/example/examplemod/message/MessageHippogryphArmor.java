package com.example.examplemod.message;

import com.example.examplemod.entities.EntityHippocampus;
import com.example.examplemod.entities.EntityHippogryph;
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
 * Syncs saddle / chest / armor state from client inventory changes to the server entity.
 * Used by both EntityHippocampus and EntityHippogryph.
 */
public class MessageHippogryphArmor extends AbstractMessage<MessageHippogryphArmor> {

    public int dragonId;
    public int slot_index;
    public int armor_type;

    public MessageHippogryphArmor(int dragonId, int slot_index, int armor_type) {
        this.dragonId   = dragonId;
        this.slot_index = slot_index;
        this.armor_type = armor_type;
    }

    public MessageHippogryphArmor() {}

    @Override
    public void fromBytes(ByteBuf buf) {
        dragonId   = buf.readInt();
        slot_index = buf.readInt();
        armor_type = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeInt(slot_index);
        buf.writeInt(armor_type);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onClientReceived(Minecraft client, MessageHippogryphArmor message,
                                  EntityPlayer player, MessageContext ctx) {
        // no-op — server→client sync is handled via DataWatcher
    }

    @Override
    public void onServerReceived(MinecraftServer server, MessageHippogryphArmor message,
                                  EntityPlayer player, MessageContext ctx) {
        if (player.worldObj == null) return;
        Entity entity = player.worldObj.getEntityByID(message.dragonId);

        if (entity instanceof EntityHippogryph) {
            EntityHippogryph hippo = (EntityHippogryph) entity;
            if (message.slot_index == 0) hippo.setSaddled(message.armor_type == 1);
            if (message.slot_index == 1) hippo.setChested(message.armor_type == 1);
            if (message.slot_index == 2) hippo.setArmor(message.armor_type);
        } else if (entity instanceof EntityHippocampus) {
            EntityHippocampus hippo = (EntityHippocampus) entity;
            if (message.slot_index == 0) hippo.setSaddled(message.armor_type == 1);
            if (message.slot_index == 1) hippo.setChested(message.armor_type == 1);
            if (message.slot_index == 2) hippo.setArmor(message.armor_type);
        }
    }
}
