package com.example.examplemod.block;

import com.example.examplemod.particle.EntityParticleSuctionFX;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

import java.util.Random;

public class TileEntityVoidPortal extends TileEntity {

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) {
            spawnSuctionParticle();
        }
    }

    // In TileEntityVoidPortal
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }



    @SideOnly(Side.CLIENT)
    private void spawnSuctionParticle() {

        int x = xCoord;
        int y = yCoord;
        int z = zCoord;

        int maxDepth = 30;
        Block sourceBlock = null;
        int sourceY = -1;
        int meta = 0;

        for (int i = 1; i <= maxDepth; i++) {
            Block b = worldObj.getBlock(x, y - i, z);
            if (b != null && b.getMaterial().isSolid() && b != worldObj.getBlock(x, y, z)) {
                sourceBlock = b;
                sourceY = y - i;
                meta = worldObj.getBlockMetadata(x, sourceY, z);
                break;
            }
        }



        if (sourceBlock != null) {
            Random rand = worldObj.rand;

            double startX = x  + (rand.nextDouble() - 0.5) * 0.6;
            double startY = sourceY + 1.0;
            double startZ = z  + (rand.nextDouble() - 0.5) * 0.6;

            double targetX = x + 0.5;
            double targetY = y + 0.5;
            double targetZ = z + 0.5;

            Minecraft.getMinecraft().effectRenderer.addEffect(
                    new EntityParticleSuctionFX(worldObj, startX, startY, startZ, targetX, targetY, targetZ, sourceBlock, meta)
            );
        }
    }
}
