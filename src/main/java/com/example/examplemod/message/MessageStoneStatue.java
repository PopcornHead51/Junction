package com.example.examplemod.message;


import com.example.examplemod.entities.StoneEntityProperties;
import com.example.examplemod.packed.ExampleMod;
import io.netty.buffer.ByteBuf;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.ilexiconn.llibrary.server.network.AbstractMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class MessageStoneStatue extends AbstractMessage<MessageStoneStatue> {

    public int entityId;
    public boolean isStone;

    public MessageStoneStatue(int entityId, boolean isStone) {
        this.entityId = entityId;
        this.isStone = isStone;
    }

    public MessageStoneStatue() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        isStone = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(isStone);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onClientReceived(Minecraft client, MessageStoneStatue message, EntityPlayer player, MessageContext messageContext) {
        if (player.worldObj != null) {
            // Ensure the entity exists in the world before attempting to access it
            Entity entity = player.worldObj.getEntityByID(message.entityId);

            if (entity != null && entity instanceof EntityLiving) {
                // Ensure EntityPropertiesHandler can get properties
                StoneEntityProperties properties = EntityPropertiesHandler.INSTANCE.getProperties(entity, StoneEntityProperties.class);

                if (properties != null) {
                    properties.isStone = message.isStone;  // Apply the "isStone" status to the properties
                } else {
                //    System.out.println("StoneEntityProperties not found for entity: " + entity.getEntityId());
                }
            } else {
              //  System.out.println("Entity with ID " + message.entityId + " not found or is not an EntityLiving.");
            }
        }
    }


    @Override
    public void onServerReceived(MinecraftServer server, MessageStoneStatue message, EntityPlayer player, MessageContext messageContext) {
        if (player.worldObj != null) {
            // In 1.7.10, getCurrentEquippedItem() is used.
            if (player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == ExampleMod.gorgonHead) {
                Entity entity = player.worldObj.getEntityByID(message.entityId);
                if (entity != null && entity instanceof EntityLiving) {
                    StoneEntityProperties properties = EntityPropertiesHandler.INSTANCE.getProperties(entity, StoneEntityProperties.class);
                    properties.isStone = message.isStone;
                }
            }
        }
    }
}
