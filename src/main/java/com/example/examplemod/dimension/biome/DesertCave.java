package com.example.examplemod.dimension.biome;

import astrotibs.villagenames.utility.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenDesert;
import net.minecraft.world.gen.feature.WorldGenDesertWells;

import java.util.*;

public class DesertCave extends BiomeGenBase {

    public DesertCave(int p_i1977_1_) {
        super(p_i1977_1_);
        this.spawnableCreatureList.clear();
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave
        this.topBlock = Blocks.sand;
        this.fillerBlock = Blocks.sandstone;
        this.setBiomeName("DesertCave");
        this.enableRain = false;
        this.theBiomeDecorator.treesPerChunk = -999;
        this.theBiomeDecorator.deadBushPerChunk = 2;
        this.theBiomeDecorator.reedsPerChunk = 50;
        this.theBiomeDecorator.cactiPerChunk = 10;
        this.spawnableCreatureList.clear();
    }

    public void decorate(World p_76728_1_, Random p_76728_2_, int p_76728_3_, int p_76728_4_) {
        super.decorate(p_76728_1_, p_76728_2_, p_76728_3_, p_76728_4_);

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
