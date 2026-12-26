package com.example.examplemod.block;

import com.example.examplemod.dimension.TeleporterOverworldVent;
import com.example.examplemod.dimension.TeleporterVoid;
import com.example.examplemod.immersive.VentPortals;
import com.example.examplemod.packed.ExampleMod;
import com.example.examplemod.particle.EntityParticleSuctionFX;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class OverworldPortal extends Block implements IVentPortal {

    int targetDim;
    public OverworldPortal(int targetDim) {
        super(Material.rock);
        this.targetDim = targetDim;
        setBlockName("overworldPortal");
        setBlockTextureName("examplemod:dimension_portal");
        setTickRandomly(true);
        setLightLevel(0.1F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null; // Non-solid
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, 1);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) entity;
            if (VentPortals.covers(player, world, x, y, z)) {
                return;
            }

//            if (player.timeUntilPortal > 0) {
//                return; // Still on cooldown
//            }
            if (player.timeUntilPortal > 0) {
                return;
            }
            transfer(player);
        }
    }

    @Override
    public int getTargetDimension() {
        return targetDim;
    }

    @Override
    public void transfer(EntityPlayerMP player) {
        player.timeUntilPortal = 10;
        player.mcServer.getConfigurationManager().transferPlayerToDimension(
                player,
                this.targetDim,
                new TeleporterOverworldVent(player.mcServer.worldServerForDimension(this.targetDim),ExampleMod.crumblingBedrock)
        );
    }


    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!world.isRemote) {
            double radius = 20.0;
            AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                    x + 0.5 , y - radius, z + 0.5 ,
                    x + 0.5 , y -0.5, z + 0.5
            );

            List<EntityPlayerMP> players = world.getEntitiesWithinAABB(EntityPlayerMP.class, aabb);

            for (EntityPlayerMP player : players) {
                double dx = x + 0.1 - player.posX;
                double dy = y + 0.1 - player.posY;
                double dz = z + 0.1 - player.posZ;

                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

                if (distance > 1 && player.timeUntilPortal ==0  ) {
                    double strength = 0.025 ;

                   // player.motionX += dx * strength;
                    player.motionY += dy * strength;
                   // player.motionZ += dz * strength;
                    player.velocityChanged = true;
                }
            }

            world.scheduleBlockUpdate(x, y, z, this, 1);
        }
    }



    @Override
    public boolean isOpaqueCube() {
        return true;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return true;
    }

    @Override
    public boolean canCollideCheck(int meta, boolean hitIfLiquid) {
        return true;
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return new TileEntityVoidPortal();
    }
}
