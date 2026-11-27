package com.example.examplemod.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockGlowingLichen extends Block {

    // Bit flags for faces: 0=north,1=south,2=west,3=east,4=top,5=bottom
    public static final int NORTH  = 1 << 0; // 1
    public static final int SOUTH  = 1 << 1; // 2
    public static final int WEST   = 1 << 2; // 4
    public static final int EAST   = 1 << 3; // 8
    public static final int TOP    = 1 << 4; // 16
    public static final int BOTTOM = 1 << 5; // 32

    public BlockGlowingLichen() {
        super(Material.plants);
        this.setBlockName("glowingLichen");
        this.setBlockTextureName("examplemod:dimension_portal");
        this.setHardness(0.2F);
        this.setResistance(0.2F);
        this.setLightLevel(0.8F); // emits light
        this.setStepSound(soundTypeGrass);
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public boolean isOpaqueCube() { return false; }

    @Override
    public boolean renderAsNormalBlock() { return false; }

    @Override
    public int getRenderType() { return 20; } // vine renderer

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null; // non-solid
    }

    // Determine which faces can attach
    private int getAttachableFaces(World world, int x, int y, int z) {
        int faces = 0;

        if (world.getBlock(x, y, z - 1).getMaterial().isSolid()) faces |= NORTH;
        if (world.getBlock(x, y, z + 1).getMaterial().isSolid()) faces |= SOUTH;
        if (world.getBlock(x - 1, y, z).getMaterial().isSolid()) faces |= WEST;
        if (world.getBlock(x + 1, y, z).getMaterial().isSolid()) faces |= EAST;
        if (world.getBlock(x, y + 1, z).getMaterial().isSolid()) faces |= TOP;
        if (world.getBlock(x, y - 1, z).getMaterial().isSolid()) faces |= BOTTOM;

        return faces;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return getAttachableFaces(world, x, y, z) != 0;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        int dx = x, dy = y, dz = z;
        switch (side) {
            case 0: dy--; break; // bottom
            case 1: dy++; break; // top
            case 2: dz--; break; // north
            case 3: dz++; break; // south
            case 4: dx--; break; // west
            case 5: dx++; break; // east
        }
        return world.getBlock(dx, dy, dz).getMaterial().isSolid();
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        int faces = getAttachableFaces(world, x, y, z);

        if (faces == 0) {
            // drop self if nothing to attach to
            this.dropBlockAsItem(world, x, y, z, 0, 0);
            world.setBlockToAir(x, y, z);
        } else {
            // store attached faces in metadata
            world.setBlockMetadataWithNotify(x, y, z, faces, 2);
        }
    }

    // Optional: add spores/particles
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if (world.isRemote && rand.nextInt(5) == 0) {
            double px = x + rand.nextDouble();
            double py = y + rand.nextDouble();
            double pz = z + rand.nextDouble();
            double motionX = (rand.nextDouble() - 0.5) * 0.01;
            double motionY = (rand.nextDouble() - 0.5) * 0.01;
            double motionZ = (rand.nextDouble() - 0.5) * 0.01;

            world.spawnParticle("depthsuspend", px, py, pz, motionX, motionY, motionZ);
        }
    }
}
