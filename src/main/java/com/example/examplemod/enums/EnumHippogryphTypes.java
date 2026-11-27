package com.example.examplemod.enums;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public enum EnumHippogryphTypes {
    BLACK(false, BiomeDictionary.Type.DRY, BiomeDictionary.Type.HOT, BiomeDictionary.Type.SANDY),
    BROWN(false, BiomeDictionary.Type.MOUNTAIN),
    GRAY(false, BiomeDictionary.Type.SPOOKY, BiomeDictionary.Type.DENSE, BiomeDictionary.Type.FOREST),
    CHESTNUT(false, BiomeDictionary.Type.FOREST),
    CREAMY(false, BiomeDictionary.Type.SAVANNA),
    DARK_BROWN(false, BiomeDictionary.Type.CONIFEROUS),
    WHITE(false, BiomeDictionary.Type.SNOWY),
    RAPTOR(true),
    ALEX(true),
    DODO(true);

    public boolean developer;
    public BiomeDictionary.Type[] spawnBiomes;
    public ResourceLocation TEXTURE;
    public ResourceLocation TEXTURE_BLINK;

    EnumHippogryphTypes(boolean developer, BiomeDictionary.Type... biomes) {
        this.spawnBiomes = biomes;
        this.developer = developer;
        this.TEXTURE = new ResourceLocation("iceandfire:textures/models/hippogryph/" + name().toLowerCase() + ".png");
        this.TEXTURE_BLINK = new ResourceLocation("iceandfire:textures/models/hippogryph/" + name().toLowerCase() + "_blink.png");
    }

    public static EnumHippogryphTypes[] getWildTypes() {
        return new EnumHippogryphTypes[]{BLACK, BROWN, GRAY, CHESTNUT, CREAMY, DARK_BROWN, WHITE};
    }

    public static EnumHippogryphTypes getRandomType() {
        return getWildTypes()[new Random().nextInt(getWildTypes().length - 1)];
    }

    public static EnumHippogryphTypes getBiomeType(BiomeGenBase biome) {
        List<EnumHippogryphTypes> types = new ArrayList<EnumHippogryphTypes>();
        for (EnumHippogryphTypes type : getWildTypes()) {
            for (BiomeDictionary.Type biomeType : type.spawnBiomes) {
                if (BiomeDictionary.isBiomeOfType(biome, biomeType)) {
                    types.add(type);
                }
            }
        }
        if (types.isEmpty()) {
            return getRandomType();
        } else {
            if (types.contains(GRAY) && types.contains(CHESTNUT)) {
                return GRAY;
            }
            return types.get(new Random().nextInt(types.size()));
        }
    }
}
