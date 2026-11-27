package com.example.examplemod.dimension.biome;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.*;

public class BiomeGenSpirit extends BiomeGenBase {

    public BiomeGenSpirit(int id) {
        super(id);

        this.setBiomeName("Haunted Cave");
        this.enableRain = false;
        this.setTemperatureRainfall(0.8F, 0.0F); // warm and humid
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave

        this.topBlock = Blocks.stone;
        this.fillerBlock = Blocks.stone;

        this.waterColorMultiplier = 0x33cc66;

        this.spawnableCreatureList.clear();
        this.spawnableMonsterList.clear();

        // Add cave-friendly mobs if desired, for now empty
        // You can add bats, cave spiders, or custom mobs here
    }

    @Override
    public int getBiomeGrassColor(int x, int y, int z) {
        return 0x4CAF50; // lush green
    }


    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        int baseX = chunkX + 8;
        int baseZ = chunkZ + 8;

        // ==========================
        // 1. Generate large ice patches
        // ==========================
        int patches = rand.nextInt(2); // number of patches per chunk
        for (int p = 0; p < patches; p++) {
            int centerX = baseX + rand.nextInt(16);
            int centerZ = baseZ + rand.nextInt(16);
            int radius = rand.nextInt(8); // patch size

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius) { // circle shape
                        int worldX = centerX + dx;
                        int worldZ = centerZ + dz;

                        // Scan entire height
                        for (int y = 0; y < 256; y++) {
                            Block current = world.getBlock(worldX, y, worldZ);

                            // Replace topBlock (snow) with ice
                            if (current == this.topBlock&&world.getBlock(worldX,y+1,worldZ)==Blocks.air) {
                                world.setBlock(worldX, y+1, worldZ, ExampleMod.blockEctoplasm, 1 + rand.nextInt(7), 3);
                            }
                        }
                    }
                }
            }
        }
    }


    @Override
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x66BB6A; // slightly lighter green
    }

    @Override
    public int getSkyColorByTemp(float temperature) {
        return 0x226644; // darker jungle-toned green
    }
}
