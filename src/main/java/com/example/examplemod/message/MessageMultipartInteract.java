package com.example.examplemod.message;

import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.ilexiconn.llibrary.server.network.AbstractMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;


public class MessageMultipartInteract extends AbstractMessage<MessageMultipartInteract> {

    public int creatureID;
    public float dmg;

    public MessageMultipartInteract(int creatureID, float dmg) {
        this.creatureID = creatureID;
        this.dmg = dmg;
    }

    public MessageMultipartInteract() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        creatureID = buf.readInt();
        dmg = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(creatureID);
        buf.writeFloat(dmg);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onClientReceived(Minecraft client, MessageMultipartInteract message, EntityPlayer player, MessageContext messageContext) {
        if (player.worldObj != null) {
            Entity entity = player.worldObj.getEntityByID(message.creatureID);
            if (entity != null && entity instanceof EntityLivingBase) {
                double dist = player.getDistanceToEntity(entity);
                EntityLivingBase mob = (EntityLivingBase) entity;
                if(dist < 100) {
                    if (message.dmg > 0F) {
                        mob.attackEntityFrom(DamageSource.causeMobDamage(player), dmg);
                    } else {
                        mob.interactFirst(player);
                    }
                }
            }
        }
    }

    @Override
    public void onServerReceived(MinecraftServer server, MessageMultipartInteract message, EntityPlayer player, MessageContext messageContext) {
        if (player.worldObj != null) {
            Entity entity = player.worldObj.getEntityByID(message.creatureID);
            if (entity != null && entity instanceof EntityLivingBase) {
                double dist = player.getDistanceToEntity(entity);
                EntityLivingBase mob = (EntityLivingBase) entity;
                if(dist < 100) {
                    if (message.dmg > 0F) {
                        mob.attackEntityFrom(DamageSource.causeMobDamage(player), dmg);
                    } else {
                        mob.interactFirst(player);
                    }
                }
            }
        }
    }
}