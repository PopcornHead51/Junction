package com.example.examplemod.World;

import com.example.examplemod.block.BlockGoldPile;
import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.Random;

/** 1.7.10 port of I&F WorldGenRoostGoldPile — places layered gold piles. */
public class WorldGenRoostGoldPile {
    private final Block block;
    public WorldGenRoostGoldPile(Block block) { this.block = block; }

    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        int radius = rand.nextInt(3);
        for (int i = 0; i < radius; i++) {
            int j = radius - i, l = radius - i;
            float f = (j + l) * 0.333F + 0.5F;
            for (int bx = posX - j; bx <= posX + j; bx++) {
                for (int bz = posZ - l; bz <= posZ + l; bz++) {
                    double d = (bx-posX)*(double)(bx-posX) + (bz-posZ)*(double)(bz-posZ);
                    if (d <= f*f) {
                        // find surface height
                        int sy = world.getTopSolidOrLiquidBlock(bx, bz);
                        if (world.isAirBlock(bx, sy, bz) && block instanceof BlockGoldPile) {
                            int layers = 1 + rand.nextInt(7);
                            world.setBlock(bx, sy, bz, block, layers - 1, 3);
                            // fill layer below if already a gold pile
                            if (world.getBlock(bx, sy - 1, bz) instanceof BlockGoldPile) {
                                world.setBlock(bx, sy - 1, bz, block, 7, 3); // max layers
                            }
                        }
                    }
                }
            }
        }
        return true;
    }
}
