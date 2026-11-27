package com.example.examplemod.dimension;

import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.WorldTypeEvent;

public abstract class GenLayerInfernoBiomeSelector extends GenLayer {
    protected GenLayer parent;

    public static GenLayer[] initializeAllBiomeGenerators(long seed, WorldType worldType, BiomeGenBase[] biomes) {
        byte biomeSize = getModdedBiomeSize(worldType, (byte)(worldType == WorldType.LARGE_BIOMES ? 5 : 4));
        GenLayer genLayer = new GenLayerIsland(1L);
        GenLayer var5 = new GenLayerFuzzyZoom(2000L, genLayer);
        GenLayer var6 = new GenLayerInfernoBiomes(100L, var5, biomes);
        GenLayer var7 = GenLayerZoom.magnify(2000L, var6, 1);
        GenLayer var9 = GenLayerZoom.magnify(2100L, var7, biomeSize);
        var9 = new GenLayerVoronoiZoom(10L, var9);
        var9.initWorldGenSeed(seed);
        return new GenLayer[]{null, var9, null};
    }

    public GenLayerInfernoBiomeSelector(long seed) {
        super(seed);
    }

    public abstract int[] getInts(int var1, int var2, int var3, int var4);

    public static byte getModdedBiomeSize(WorldType worldType, byte original) {
        WorldTypeEvent.BiomeSize event = new WorldTypeEvent.BiomeSize(worldType, original);
        MinecraftForge.TERRAIN_GEN_BUS.post(event);
        return event.newSize;
    }
}
