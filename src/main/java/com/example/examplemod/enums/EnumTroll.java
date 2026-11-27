package com.example.examplemod.enums;


import com.example.examplemod.item.ItemTrollArmor;
import com.example.examplemod.item.ItemTrollLeather;
import com.example.examplemod.item.ItemTrollWeapon;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.EnumHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public enum EnumTroll {


    FOREST(BiomeDictionary.Type.FOREST, ExampleMod.troll_forest, Weapon.TRUNK, Weapon.COLUMN_FOREST, Weapon.AXE, Weapon.HAMMER),
    FROST(BiomeDictionary.Type.SNOWY, ExampleMod.troll_frost, Weapon.COLUMN_FROST, Weapon.TRUNK_FROST, Weapon.AXE, Weapon.HAMMER),
    MOUNTAIN(BiomeDictionary.Type.MOUNTAIN, ExampleMod.troll_mountain, Weapon.COLUMN, Weapon.AXE, Weapon.HAMMER);

    public ResourceLocation TEXTURE;
    public ResourceLocation TEXTURE_STONE;
    public ResourceLocation TEXTURE_EYES;
    public BiomeDictionary.Type spawnBiome;
    public ItemArmor.ArmorMaterial material;
    @GameRegistry.ObjectHolder(ExampleMod.MODID + ":troll_leather")
    public Item leather;
    @GameRegistry.ObjectHolder(ExampleMod.MODID + ":troll_helmet")
    public Item helmet;
    @GameRegistry.ObjectHolder(ExampleMod.MODID + ":troll_chestplate")
    public Item chestplate;
    @GameRegistry.ObjectHolder(ExampleMod.MODID + ":troll_leggings")
    public Item leggings;
    @GameRegistry.ObjectHolder(ExampleMod.MODID + ":troll_boots")
    public Item boots;
    private Weapon[] weapons;

    EnumTroll(BiomeDictionary.Type biome, ItemArmor.ArmorMaterial material, Weapon... weapons) {
        spawnBiome = biome;
        this.weapons = weapons;
        this.material = material;
        TEXTURE = new ResourceLocation("iceandfire:textures/models/troll/troll_" + this.name().toLowerCase() + ".png");
        TEXTURE_STONE = new ResourceLocation("iceandfire:textures/models/troll/troll_" + this.name().toLowerCase() + "_stone.png");
        TEXTURE_EYES = new ResourceLocation("iceandfire:textures/models/troll/troll_" + this.name().toLowerCase() + "_eyes.png");
        leather = new ItemTrollLeather(this);
        helmet = new ItemTrollArmor(this, material, 0, 0);
        chestplate = new ItemTrollArmor(this, material, 1, 1);
        leggings = new ItemTrollArmor(this, material, 2, 2);
        boots = new ItemTrollArmor(this, material, 3, 3);

    }

    public static EnumTroll getBiomeType(BiomeGenBase biome) {
        List<EnumTroll> types = new ArrayList<>();
        for (EnumTroll type : values()) {
            for (BiomeDictionary.Type typeCheck : BiomeDictionary.getTypesForBiome(biome)) {
                if (typeCheck == type.spawnBiome) {
                    types.add(type);
                    break;
                }
            }
        }
        if (types.isEmpty()) {
            return values()[new Random().nextInt(values().length)];
        } else {
            return types.get(new Random().nextInt(types.size()));
        }
    }


    public static Weapon getWeaponForType(EnumTroll troll) {
        return troll.weapons[new Random().nextInt(troll.weapons.length)];
    }

    public enum Weapon {
        AXE, COLUMN, COLUMN_FOREST, COLUMN_FROST, HAMMER, TRUNK, TRUNK_FROST;
        public ResourceLocation TEXTURE;
        public Item item;

        Weapon() {
            TEXTURE = new ResourceLocation("iceandfire:textures/models/troll/weapon/weapon_" + this.name().toLowerCase() + ".png");
            item = new ItemTrollWeapon(this);
        }

    }
}
