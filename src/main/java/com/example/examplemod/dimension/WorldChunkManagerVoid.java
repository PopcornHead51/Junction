package com.example.examplemod.dimension;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.layer.GenLayer;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class WorldChunkManagerVoid extends WorldChunkManager {

    private GenLayer genBiomesCustom;
    private GenLayer biomeIndexLayerCustom;

    public WorldChunkManagerVoid(long seed) {
        super();
       // GenLayer[] layers = GenLayerVoidBiomes.makeWorld(seed);
      //  this.genBiomesCustom = layers[0];
      //  this.biomeIndexLayerCustom = layers[1];
    }

    @Override
    public BiomeGenBase getBiomeGenAt(int x, int z) {
        return this.genBiomesCustom.getInts(x, z, 1, 1)[0] >= 0 ?
                BiomeGenBase.getBiome(this.genBiomesCustom.getInts(x, z, 1, 1)[0]) :
                BiomeGenBase.plains; // Fallback
    }

    @Override
    public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] biomes, int x, int z, int width, int depth) {
        int[] biomeInts = this.genBiomesCustom.getInts(x, z, width, depth);

        if (biomes == null || biomes.length < width * depth) {
            biomes = new BiomeGenBase[width * depth];
        }

        for (int i = 0; i < width * depth; i++) {
            biomes[i] = BiomeGenBase.getBiome(biomeInts[i]);
        }

        return biomes;
    }

    @Override
    public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] biomes, int x, int z, int width, int depth) {
        int[] biomeInts = this.biomeIndexLayerCustom.getInts(x, z, width, depth);

        if (biomes == null || biomes.length < width * depth) {
            biomes = new BiomeGenBase[width * depth];
        }

        for (int i = 0; i < width * depth; i++) {
            biomes[i] = BiomeGenBase.getBiome(biomeInts[i]);
        }

        return biomes;
    }

    @Override
    public boolean areBiomesViable(int x, int z, int radius, List list) {
        // optional: support structure generation looking for valid biomes
        return true;
    }

    @Override
    public ChunkPosition findBiomePosition(int x, int z, int range, List biomes, Random rand) {
        // optional: support structure placement
        return new ChunkPosition(x, 64, z);
    }
}
