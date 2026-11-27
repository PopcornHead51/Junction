//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.examplemod.dimension;

import com.example.examplemod.packed.ExampleMod;

import erebus.world.loot.WeightedList;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.WorldTypeEvent;

import java.util.ArrayList;
import java.util.Arrays;

public class GenLayerDepthsBiomes extends GenLayer {

    static BiomeGenBase[] biomes ;

    public GenLayerDepthsBiomes(long seed, GenLayer parentGenLayer, BiomeGenBase[] biomes) {
        super(seed);
        GenLayerDepthsBiomes.biomes = biomes ;
        this.parent = parentGenLayer;
    }

    public int[] getInts(int x, int z, int sizeX, int sizeZ) {
        this.parent.getInts(x, z, sizeX, sizeZ);
        int[] ints = IntCache.getIntCache(sizeX * sizeZ);

        for(int zz = 0; zz < sizeZ; ++zz) {
            for(int xx = 0; xx < sizeX; ++xx) {
                this.initChunkSeed((long)(xx + x), (long)(zz + z));
                ints[xx + zz * sizeX] = GenLayerDepthsBiomes.biomes[nextInt(GenLayerDepthsBiomes.biomes.length)].biomeID ;
            }
        }

        return ints;
    }
}
