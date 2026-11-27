package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import java.util.Random;

public class shroomlight extends Block {
    public shroomlight() {
        super(Material.gourd);
        this.setBlockName("glowing_fungus");
        this.setBlockTextureName("examplemod:purpleshroomlight_animated");
        this.setHardness(0.1F);
        this.setResistance(0.1F);
        this.setLightLevel(1.0F);
        this.setStepSound(soundTypeSnow);    }

    @Override
    public Item getItemDropped(int metadata, Random rand, int fortune) {
        return ExampleMod.glowingFungalChunk; // Make sure this is public static
    }

    // Drop 0–3 items
    @Override
    public int quantityDropped(Random rand) {
        return rand.nextInt(4); // 0, 1, 2, or 3
    }

    // Optional: make fortune increase quantity (like normal crops)
    @Override
    public int quantityDroppedWithBonus(int fortune, Random rand) {
        int base = this.quantityDropped(rand);
        if (fortune > 0) {
            base += rand.nextInt(fortune + 1);
        }
        return base;
    }


}
