package com.example.examplemod.dimension.biome;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.example.examplemod.block.BlockCrumblingBedrock;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class BiomeGenLavaCaves extends BiomeGenBase {

    private static final int[][] DIRS = {
            { 1, 0, 0}, {-1, 0, 0},
            { 0, 1, 0}, { 0,-1, 0},
            { 0, 0, 1}, { 0, 0,-1}
    };

    public BiomeGenLavaCaves(int id) {
        super(id);
        setBiomeName("Lava Caves");
        topBlock = Blocks.stone;
        this.enableRain = false;

        fillerBlock = Blocks.stone;
        theBiomeDecorator.treesPerChunk = -999;
        this.setTemperatureRainfall(2.0F, 0.0F);
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave

    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        super.decorate(world, rand, chunkX, chunkZ);

        Chunk chunk = world.getChunkFromBlockCoords(chunkX, chunkZ);
        int baseX = chunkX + 8; // Center of chunk
        int baseZ = chunkZ + 8;
        for (int i = 0; i < 1000; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = 50 + rand.nextInt(205); // up to y=255

            if (!world.isAirBlock(x, y, z)) continue;
            Block above = world.getBlock(x, y + 1, z);
            if (above != null && above.getMaterial().isSolid()) {
                for (int i1 = 0; world.isAirBlock(x, y - i1, z); i1++) {
                    world.setBlock(x, y - i1, z, Blocks.lava, 0, 2);
                }
            }
        }

        // ==========================
        // 1. Generate large patches
        // ==========================
        int patches = 4 + rand.nextInt(2); // number of patches per chunk
        Block block = Blocks.stone;
        short num=2;
        if (ExampleMod.magmaBlock != null) num++;
        switch (rand.nextInt(num)) {
            case 0: block = ExampleMod.smokeVent; break;
            case 1: block = Blocks.obsidian; break;
            case 2: block = ExampleMod.magmaBlock; break;
        }
        for (int p = 0; p < patches; p++) {
            int centerX = baseX + rand.nextInt(16);
            int centerZ = baseZ + rand.nextInt(16);
            int radius = 6 + rand.nextInt(8); // patch size

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius) { // circle shape
                        int worldX = centerX + dx;
                        int worldZ = centerZ + dz;

                        // Scan entire height
                        for (int y = 0; y < 250; y++) {
                            Block current = world.getBlock(worldX, y, worldZ);
                            Block above = world.getBlock(worldX, y+1, worldZ);

                            if (above == Blocks.air&&current.getMaterial().isSolid() && current!= Blocks.bedrock && !(current instanceof BlockCrumblingBedrock) && rand.nextInt(2) == 0) {
                                world.setBlock(worldX, y, worldZ, block, 0, 2);
                                if (block == ExampleMod.magmaBlock && rand.nextInt(3) ==0) world.setBlock(worldX, y+1, worldZ, Blocks.fire, 0, 2);
                            }
                        }
                    }
                }
            }
        }



        chunk.setChunkModified();
    }

}
