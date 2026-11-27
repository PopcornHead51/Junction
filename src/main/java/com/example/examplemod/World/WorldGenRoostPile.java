package com.example.examplemod.World;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.Random;

/** 1.7.10 port of I&F WorldGenRoostPile — places a mound of a block. */
public class WorldGenRoostPile {
    private final Block block;
    public WorldGenRoostPile(Block block) { this.block = block; }

    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        int radius = rand.nextInt(4);
        for (int i = 0; i < radius; i++) {
            int j = radius - i, l = radius - i;
            float f = (j + l) * 0.333F + 0.5F;
            for (int bx = posX - j; bx <= posX + j; bx++) {
                for (int bz = posZ - l; bz <= posZ + l; bz++) {
                    double d = (bx-posX)*(double)(bx-posX) + (bz-posZ)*(double)(bz-posZ);
                    if (d <= f*f)
                        world.setBlock(bx, posY + i, bz, block, 0, 2);
                }
            }
        }
        return true;
    }
}
