package com.example.examplemod.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

public class BlockLightCrystal extends Block {
    private static final int RADIUS = 3;

    public BlockLightCrystal(String blockName) {
        super(Material.glass);
        this.setBlockName(blockName);
        this.setBlockTextureName("examplemod:" + blockName);
        this.setHardness(0.1F);
        this.setResistance(0.1F);
        this.setLightLevel(1.0F);
        this.setStepSound(soundTypeGlass);
        setLightOpacity(0);       // Let light pass through
        setTickRandomly(true);    // So updateTick() runs
    }

    @Override
    public int getRenderBlockPass() {
        return 1; // 0 = solid, 1 = translucent
    }

    // Don’t render faces between adjacent blocks of the same type (like glass)
    @Override
    public boolean shouldSideBeRendered(net.minecraft.world.IBlockAccess world, int x, int y, int z, int side) {
        Block neighbor = world.getBlock(x, y, z);
        return neighbor != this && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public boolean isOpaqueCube() {
        return false; // important for transparency
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false; // use translucent pass (like glass)
    }


}
