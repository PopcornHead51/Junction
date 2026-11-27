package com.example.examplemod.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public class ItemClearArea extends Item {

    public ItemClearArea() {
        this.setUnlocalizedName("clearAreaWand");
        this.setTextureName("examplemod:clear_area_wand");
        this.setTextureName("minecraft:stick");
        this.setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            MovingObjectPosition target = getTargetBlock(world, player, 100.0D); // Up to 100 blocks away
            if (target != null && target.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                int radius = 10;
                int centerX = target.blockX;
                int centerY = target.blockY;
                int centerZ = target.blockZ;

                for (int x = -radius; x <= radius; x++) {
                    for (int y = -radius; y <= radius; y++) {
                        for (int z = -radius; z <= radius; z++) {
                            int bx = centerX + x;
                            int by = centerY + y;
                            int bz = centerZ + z;

                            Block block = world.getBlock(bx, by, bz);
                            if (block != Blocks.air) {
                                world.setBlockToAir(bx, by, bz);
                            }
                        }
                    }
                }
            }
        }

        return stack;
    }

    // Ray trace method to find what block the player is looking at
    private MovingObjectPosition getTargetBlock(World world, EntityPlayer player, double reach) {
        Vec3 eyePos = Vec3.createVectorHelper(
                player.posX,
                player.posY + player.getEyeHeight(),
                player.posZ
        );
        Vec3 lookVec = player.getLookVec();
        Vec3 reachVec = eyePos.addVector(lookVec.xCoord * reach, lookVec.yCoord * reach, lookVec.zCoord * reach);

        return world.rayTraceBlocks(eyePos, reachVec);
    }
}
