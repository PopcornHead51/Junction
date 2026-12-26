package com.example.examplemod.block;

import com.example.examplemod.dimension.TeleporterDepths;
import com.example.examplemod.dimension.TeleporterVoid;
import com.example.examplemod.immersive.VentPortals;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;

public class BlockTeleporterDepths extends Block implements IVentPortal {

    int targetDimension;

    public BlockTeleporterDepths(int targetDim, String name) {
        super(Material.rock);
        targetDimension = targetDim;
        setBlockName(name);
        setBlockTextureName("examplemod:dimension_portal");
        setTickRandomly(false);
        setLightLevel(0F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null; // Non-solid
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) entity;
            if (VentPortals.covers(player, world, x, y, z)) {
                return;
            }
            if (player.timeUntilPortal > 0) {
                return;
            }
            transfer(player);
        }
    }

    @Override
    public int getTargetDimension() {
        return targetDimension;
    }

    @Override
    public void transfer(EntityPlayerMP player) {
        double speed = player.motionY;
        //MinecraftServer server = MinecraftServer.getServer();
        player.timeUntilPortal = 60;
        player.mcServer.getConfigurationManager().transferPlayerToDimension(
                player,
                targetDimension,
                new TeleporterDepths(player.mcServer.worldServerForDimension(targetDimension))
        );
        player.timeUntilPortal = 60;
        player.motionY = speed;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canCollideCheck(int meta, boolean hitIfLiquid) {
        return true;
    }
}
