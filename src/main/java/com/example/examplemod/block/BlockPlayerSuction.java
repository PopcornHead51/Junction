package com.example.examplemod.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class BlockPlayerSuction extends Block {

    public BlockPlayerSuction() {
        super(Material.rock); // or any material you want
        setBlockName("playerSuctionBlock");
        setBlockTextureName("examplemod:suction_block");
        setTickRandomly(true);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!world.isRemote) {
            world.scheduleBlockUpdate(x, y, z, this, 1);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!world.isRemote) {
            double radius = 5.0;
            AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                    x + 0.5 - radius, y - radius, z + 0.5 - radius,
                    x + 0.5 + radius, y + radius, z + 0.5 + radius
            );

            List<EntityPlayerMP> players = world.getEntitiesWithinAABB(EntityPlayerMP.class, aabb);

            for (EntityPlayerMP player : players) {
                double dx = x + 0.5 - player.posX;
                double dy = y + 0.5 - player.posY;
                double dz = z + 0.5 - player.posZ;

                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

                if (distance > 0.1) {
                    double strength = 0.2 / distance; // suction weakens with distance

                    player.motionX += dx * strength;
                    player.motionY += dy * strength;
                    player.motionZ += dz * strength;
                    player.velocityChanged = true;
                }
            }

            world.scheduleBlockUpdate(x, y, z, this, 1);
        }
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return true;
    }
}
