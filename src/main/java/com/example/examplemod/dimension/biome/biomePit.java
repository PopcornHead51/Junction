package com.example.examplemod.dimension.biome;

import astrotibs.villagenames.utility.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.*;

public class biomePit extends BiomeGenBase {

    public biomePit(int id) {
        super(id);

        this.setBiomeName("Forgotten Chasm");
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
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x66BB6A; // slightly lighter green
    }

    @Override
    public int getSkyColorByTemp(float temperature) {
        return 0x226644; // darker jungle-toned green
    }
}
