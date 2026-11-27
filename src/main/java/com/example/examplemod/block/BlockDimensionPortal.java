package com.example.examplemod.block;

import com.example.examplemod.dimension.TeleporterVoid;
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

public class BlockDimensionPortal extends Block {

    int targetDimension;

    public BlockDimensionPortal(int targetDim) {
        super(Material.portal);
        targetDimension = targetDim;
        setBlockName("dimensionPortal");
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
            double speed;
            speed = player.motionY;
            if (player.timeUntilPortal > 0) {
                System.out.println("COLLISION BLOCKED BY COOLDOWN");
                return;
            }
            //MinecraftServer server = MinecraftServer.getServer();
            player.timeUntilPortal = 60;
            player.mcServer.getConfigurationManager().transferPlayerToDimension(
                    player,
                    targetDimension,
                    new TeleporterVoid(player.mcServer.worldServerForDimension(targetDimension))
            );
            player.timeUntilPortal = 60;
            player.motionY = speed;

        }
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
