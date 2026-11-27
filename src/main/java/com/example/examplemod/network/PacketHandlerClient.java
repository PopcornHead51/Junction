////
//// Source code recreated from a .class file by IntelliJ IDEA
//// (powered by FernFlower decompiler)
////
//
//package com.example.examplemod.network;
//
//import com.example.examplemod.message.MessageSirenSong;
//import com.example.examplemod.particle.ParticleSirenMusic;
//import com.example.examplemod.particle.SirenParticle;
//import cpw.mods.fml.common.network.simpleimpl.IMessage;
//import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
//import cpw.mods.fml.common.network.simpleimpl.MessageContext;
//import cpw.mods.fml.relauncher.Side;
//import cpw.mods.fml.relauncher.SideOnly;
//import java.io.ByteArrayInputStream;
//import java.io.DataInputStream;
//import java.io.IOException;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.entity.EntityClientPlayerMP;
//import net.minecraft.client.particle.EntityFX;
//import net.minecraft.world.World;
//
//public class PacketHandlerClient implements IMessageHandler<MessageSirenSong, IMessage> {
//    public static final int MOB_APPEARANCE = 10;
//
//    public PacketHandlerClient() {
//    }
//
//    public IMessage onMessage(MessageSirenSong packet, MessageContext context) {
//        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
//        World world = player.worldObj;
//        ByteArrayInputStream stream = new ByteArrayInputStream(packet.getData());
//        DataInputStream dis = new DataInputStream(stream);
//
//        try {
//            int effectID = dis.readInt();
//            if (effectID == 10) {
//                drawParticle(player.worldObj, player.posX, player.posY, player.posZ, "mobappearance", 0, player);
//            }
//        } catch (IOException var9) {
//            IOException e = var9;
//            e.printStackTrace();
//            System.out.println("Failed to read packet");
//        }
//
//        return null;
//    }
//
//    @SideOnly(Side.CLIENT)
//    private static void drawParticle(World worldObj, double srcX, double srcY, double srcZ, String particleName, int age, EntityClientPlayerMP target) {
//        EntityFX particle = null;
//        //if (particleName.equals("mobappearance")) {
//            particle = new SirenParticle(worldObj, srcX, srcY, srcZ, target);
//            target.worldObj.playSound(target.posX, target.posY, target.posZ, "VillageNames:curse", 1.0F, 1.0F, false);
//       // }
//
//        if (particle != null) {
//            Minecraft.getMinecraft().effectRenderer.addEffect(new SirenParticle(worldObj, srcX, srcY, srcZ, target));
//        }
//
//    }
//}
