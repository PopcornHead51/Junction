package com.example.examplemod.World;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.Random;

/** 1.7.10 port of I&F WorldGenCaveStalactites. */
public class WorldGenCaveStalactites {
    private final Block block;
    public WorldGenCaveStalactites(Block block) { this.block = block; }

    public boolean generate(World world, Random rand, int x, int y, int z) {
        int height = 3 + rand.nextInt(3);
        for (int i = 0; i < height; i++) {
            if (i < height / 2) {
                world.setBlock(x,   y - i, z - 1, block, 0, 2);
                world.setBlock(x + 1, y - i, z,   block, 0, 2);
                world.setBlock(x,   y - i, z + 1, block, 0, 2);
                world.setBlock(x - 1, y - i, z,   block, 0, 2);
            }
            world.setBlock(x, y - i, z, block, 0, 2);
        }
        return true;
    }
}
