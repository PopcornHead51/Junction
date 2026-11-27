package com.example.examplemod.World;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.Random;

/** 1.7.10 port of I&F WorldGenRoostArch — places a stone arch decoration. */
public class WorldGenRoostArch {
    // Cardinal direction offsets: N/S/E/W
    private static final int[][] DIRS = {{0,0,-1},{0,0,1},{1,0,0},{-1,0,0}};

    private final Block block;
    public WorldGenRoostArch(Block block) { this.block = block; }

    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        int height = 3 + rand.nextInt(3);
        int width  = Math.min(3, height - 2);
        int[] dir  = DIRS[rand.nextInt(DIRS.length)];
        boolean diagonal = rand.nextBoolean();

        // Vertical pillar
        for (int i = 0; i < height; i++)
            world.setBlock(posX, posY + i, posZ, block, 0, 2);

        // Horizontal span + descending pillar
        int ox = posX, oy = posY + height, oz = posZ;
        int placed = 0;
        for (int i = 0; i < width; i++) {
            ox = posX + dir[0] * i + (diagonal ? dir[2] * i : 0);
            oz = posZ + dir[2] * i + (diagonal ? dir[0] * i : 0);
            if (placed < width - 1 || rand.nextBoolean())
                world.setBlock(ox, oy, oz, block, 0, 2);
            placed++;
        }
        // Drop the far end back to ground
        while (world.isAirBlock(ox, oy - 1, oz) && oy > 0) {
            oy--;
            world.setBlock(ox, oy, oz, block, 0, 2);
        }
        return true;
    }
}
