package com.example.examplemod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import java.util.Random;

public class BlockSmokeVent extends Block {

    public BlockSmokeVent() {
        super(Material.rock);
        this.setHardness(1.5F);
        this.setResistance(10.0F);
        this.setBlockName("smokeVent");
        this.setBlockTextureName("examplemod:glowing_stone");
        this.setTickRandomly(true);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        // Spawn smoke particles
        for (int i = 0; i < 4; i++) {
            if (rand.nextFloat() < 0.01) {
            double px = x + 0.5 + (rand.nextDouble() - 0.5) * 0.3;
            double py = y + 1.0 + rand.nextDouble() * 0.2;
            double pz = z + 0.5 + (rand.nextDouble() - 0.5) * 0.3;
            if (rand.nextFloat() < 0.5) {
                world.spawnParticle("smoke", px, py, pz, 0.0, 0.05, 0.0);
            } else {
                world.spawnParticle("largesmoke", px, py, pz, 0.0, 0.05, 0.0);
            }
            }
        }
    }
}
