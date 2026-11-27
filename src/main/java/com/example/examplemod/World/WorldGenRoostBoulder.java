package com.example.examplemod.World;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

/** 1.7.10 port of I&F WorldGenRoostBoulder. */
public class WorldGenRoostBoulder {
    private final Block block;
    private final int startRadius;
    private final boolean replaceAir;

    public WorldGenRoostBoulder(Block block, int startRadius, boolean replaceAir) {
        this.block = block; this.startRadius = startRadius; this.replaceAir = replaceAir;
    }

    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        int x = posX, y = posY, z = posZ;
        while (true) {
            if (y > 3) {
                Block below = world.getBlock(x, y - 1, z);
                if (!world.isAirBlock(x, y - 1, z) &&
                        (below == Blocks.grass || below == Blocks.dirt || below == Blocks.stone)) {
                    break;
                }
            }
            if (y <= 3) return false;
            y--;
        }
        int i1 = startRadius;
        for (int i = 0; i1 >= 0 && i < 3; i++) {
            int j = i1 + rand.nextInt(2), k2 = i1 + rand.nextInt(2), l = i1 + rand.nextInt(2);
            float f = (j + k2 + l) * 0.333F + 0.5F;
            for (int bx = x - j; bx <= x + j; bx++)
                for (int by = y - k2; by <= y + k2; by++)
                    for (int bz = z - l; bz <= z + l; bz++) {
                        double d = (bx-x)*(double)(bx-x)+(by-y)*(double)(by-y)+(bz-z)*(double)(bz-z);
                        if (d <= f*f && (replaceAir || world.getBlock(bx,by,bz).isOpaqueCube()))
                            world.setBlock(bx, by, bz, block, 0, 2);
                    }
            x += -(i1+1)+rand.nextInt(2+i1*2); y -= rand.nextInt(2); z += -(i1+1)+rand.nextInt(2+i1*2);
            i1--;
        }
        return true;
    }
}
