package com.example.examplemod.dimension.biome;

import net.minecraft.block.Block;

public interface FillerBiome {
    public default Block getFillerBlock(){
        return null;
    }
}
