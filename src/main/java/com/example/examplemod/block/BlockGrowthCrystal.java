package com.example.examplemod.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

public class BlockGrowthCrystal extends Block {
    private static final int RADIUS = 3;

    public BlockGrowthCrystal() {
        super(Material.glass);
        this.setBlockName("growth_crystal");
        this.setBlockTextureName("examplemod:growthcrystal");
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

    // --- Greening logic ---

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (world.isRemote) return;

        // Occasionally run to avoid doing too much per tick
        if (rand.nextInt(3) != 0) return; // 1/3 chance each random tick

        int x0 = x - RADIUS;
        int y0 = Math.max(0, y - RADIUS);
        int z0 = z - RADIUS;
        int x1 = x + RADIUS;
        int y1 = Math.min(255, y + RADIUS);
        int z1 = z + RADIUS;

        for (int xi = x0; xi <= x1; xi++) {
            for (int yi = y0; yi <= y1; yi++) {
                for (int zi = z0; zi <= z1; zi++) {
                    Block b = world.getBlock(xi, yi, zi);
                    if (b == Blocks.dirt) {
                        int meta = world.getBlockMetadata(xi, yi, zi);
                        // Only convert normal dirt (meta 0). Skip coarse dirt (1) & podzol (2).
                        if (meta == 0) {
                            world.setBlock(xi, yi, zi, Blocks.grass, 0, 3); // 3 = update + notify neighbors
                        }
                    }
                }
            }
        }
    }
}
