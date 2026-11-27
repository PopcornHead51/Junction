package com.example.examplemod.proxy;

import java.util.HashMap;
import java.util.UUID;

import com.example.examplemod.Rendering.armor.ModelTrollArmor;
import com.example.examplemod.particle.ParticleSirenMusic;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class CommonProxy {





    public void registerRenderers() {


        // NO-OP
    }

    public void registerEntities() {



    }

    public void spawnParticle(String particleName, double x, double y, double z, double motionX, double motionY, double motionZ) {
        // This method will handle the particle spawning on the client side
        if (particleName.equals("siren_music")) {
            // Use the particle class defined above to spawn your particle
            Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleSirenMusic(Minecraft.getMinecraft().theWorld, x, y, z, 0, motionY, motionZ));
        }
    }

    @SideOnly(Side.CLIENT)
    public Object getArmorModel(int armorId) {

        return null;
    }




}
