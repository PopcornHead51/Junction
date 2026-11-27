package com.example.examplemod.World;

import com.example.examplemod.entities.EntityIceDragon;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/**
 * 1.7.10 port of I&F WorldGenIceDragonRoosts.
 * Structure is identical to WorldGenFireDragonRoost but:
 *  - Frozen blocks instead of chared blocks
 *  - Silver pile instead of gold pile
 *  - dragon_ice block piles instead of ash piles
 *  - frozenCobblestone for boulders/arches
 */
public class WorldGenIceDragonRoost extends WorldGenerator {

    @Override
    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        boolean isMale = rand.nextBoolean();
        int radius = 12 + rand.nextInt(8);

        // Pass 1: freeze the surface grass in an ellipse
        {
            int j = radius, k = 2, l = radius;
            float f = (j + k + l) * 0.333F + 0.5F;
            for (int bx = posX - j; bx <= posX + j; bx++) {
                for (int by = posY - k; by <= posY + k; by++) {
                    for (int bz = posZ - l; bz <= posZ + l; bz++) {
                        int yAdd = by - posY;
                        if (distSq(bx,by,bz,posX,posY,posZ) <= f*f
                                && yAdd < 2 + rand.nextInt(k)
                                && !world.isAirBlock(bx, by-1, bz)
                                && world.getBlock(bx, by, bz).getMaterial() == Material.grass) {
                            world.setBlock(bx, by, bz, ExampleMod.blockFrozenGrass, 0, 2);
                        }
                    }
                }
            }
            // Bury covered frozen grass as frozen dirt
            for (int bx = posX-j; bx<=posX+j; bx++)
                for (int by = posY-k; by<=posY+k; by++)
                    for (int bz = posZ-l; bz<=posZ+l; bz++)
                        if (world.getBlock(bx,by,bz)==ExampleMod.blockFrozenGrass
                                && !world.isAirBlock(bx,by+1,bz))
                            world.setBlock(bx, by, bz, ExampleMod.blockFrozenDirt, 0, 2);
        }

        // Pass 2: fill interior with frozen gravel/dirt
        {
            int j=radius, k=radius/5, l=radius;
            float f = (j+k+l)*0.333F+0.5F;
            for (int bx=posX-j;bx<=posX+j;bx++)
                for (int by=posY-k;by<=posY;by++)
                    for (int bz=posZ-l;bz<=posZ+l;bz++) {
                        double d = distSq(bx,by,bz,posX,posY,posZ);
                        if (d < f*f)
                            world.setBlock(bx,by,bz, rand.nextBoolean()
                                    ? ExampleMod.blockFrozenGravel : ExampleMod.blockFrozenDirt, 0, 2);
                        else if (d == f*f)
                            world.setBlock(bx,by,bz, ExampleMod.blockFrozenCobblestone, 0, 2);
                    }
        }

        // Pass 3: clear air bowl
        {
            int jr=radius-2, k=2, l=radius-2;
            float f=(jr+k+l)*0.333F+0.5F;
            for (int bx=posX-jr;bx<=posX+jr;bx++)
                for (int by=posY-k+2;by<=posY+k;by++)
                    for (int bz=posZ-l;bz<=posZ+l;bz++)
                        if (distSq(bx,by,bz,posX,posY,posZ) <= f*f)
                            world.setBlock(bx,by,bz, Blocks.air, 0, 2);
        }

        // Pass 4: scatter decorations
        {
            int wr=radius+15, k=wr/5;
            float f=(wr+k+wr)*0.333F+0.5F;
            for (int bx=posX-wr;bx<=posX+wr;bx++) {
                for (int by=posY-k;by<=posY+k;by++) {
                    for (int bz=posZ-wr;bz<=posZ+wr;bz++) {
                        double distSq = distSq(bx,by,bz,posX,posY,posZ);
                        if (distSq > f*f) continue;
                        double dist = distSq / (f*f);

                        if (!world.isAirBlock(posX,posY,posZ) && rand.nextDouble() > dist*0.5)
                            transformBlock(world, bx, by, bz);

                        if (dist > 0.5 && rand.nextInt(1000) == 0) {
                            int sy = world.getTopSolidOrLiquidBlock(bx,bz);
                            new WorldGenRoostBoulder(ExampleMod.blockFrozenCobblestone, rand.nextInt(3), true)
                                    .generate(world, rand, bx, sy, bz);
                        }
                        if (rand.nextInt(1000) == 0) {
                            int sy = world.getTopSolidOrLiquidBlock(bx,bz);
                            new WorldGenRoostPile(ExampleMod.blockDragonIce)
                                    .generate(world, rand, bx, sy, bz);
                        }
                        if (dist < 0.3 && rand.nextInt(isMale ? 250 : 400) == 0) {
                            int sy = degradeSurface(world, bx, bz);
                            new WorldGenRoostGoldPile(ExampleMod.blockSilverPile)
                                    .generate(world, rand, bx, sy, bz);
                        }
                        if (dist < 0.3 && rand.nextInt(isMale ? 500 : 700) == 0) {
                            int sy = degradeSurface(world, bx, bz);
                            if (world.isAirBlock(bx, sy, bz)) {
                                world.setBlock(bx, sy, bz, Blocks.chest, 0, 2);
                                TileEntityChest chest = (TileEntityChest) world.getTileEntity(bx, sy, bz);
                                if (chest != null) fillRoostChest(chest, rand);
                            }
                        }
                        if (rand.nextInt(5000) == 0) {
                            int sy = world.getTopSolidOrLiquidBlock(bx,bz);
                            new WorldGenRoostArch(ExampleMod.blockFrozenCobblestone)
                                    .generate(world, rand, bx, sy, bz);
                        }
                    }
                }
            }
        }

        // Spawn ice dragon
        EntityIceDragon dragon = new EntityIceDragon(world);
        dragon.setGender(isMale);
        dragon.growDragon(40 + radius);
        dragon.setAgingDisabled(true);
        dragon.setHealth(dragon.getMaxHealth());
        dragon.setVariant(rand.nextInt(4));
        dragon.setPositionAndRotation(posX+0.5,
                world.getTopSolidOrLiquidBlock(posX,posZ)+1.5,
                posZ+0.5, rand.nextFloat()*360F, 0F);
        dragon.homePos = new int[]{posX, posY, posZ};
        dragon.hasHomePosition = true;
        dragon.setHunger(50);
        if (!world.isRemote) world.spawnEntityInWorld(dragon);

        return true;
    }

    private void transformBlock(World world, int x, int y, int z) {
        Block b = world.getBlock(x, y, z);
        if (b.getBlockHardness(world, x, y, z) < 0) return;
        if (b instanceof BlockContainer) return;
        Material mat = b.getMaterial();
        if (mat == Material.grass)
            world.setBlock(x, y, z, ExampleMod.blockFrozenGrass, 0, 2);
        else if (mat == Material.ground && b == Blocks.dirt)
            world.setBlock(x, y, z, ExampleMod.blockFrozenDirt, 0, 2);
        else if (mat == Material.ground && b == Blocks.gravel)
            world.setBlock(x, y, z, ExampleMod.blockFrozenGravel, 0, 2);
        else if (mat == Material.rock && (b == Blocks.cobblestone || b == Blocks.mossy_cobblestone))
            world.setBlock(x, y, z, ExampleMod.blockFrozenCobblestone, 0, 2);
        else if (mat == Material.rock && b != ExampleMod.blockFrozenCobblestone)
            world.setBlock(x, y, z, ExampleMod.blockFrozenStone, 0, 2);
        else if (mat == Material.wood)
            world.setBlock(x, y, z, ExampleMod.blockFrozenSplinters, 0, 2);
        else if (mat == Material.leaves || mat == Material.plants || mat == Material.vine)
            world.setBlock(x, y, z, Blocks.air, 0, 2);
    }

    private int degradeSurface(World world, int x, int z) {
        int y = world.getTopSolidOrLiquidBlock(x, z);
        while (y > 1 && (world.isAirBlock(x,y,z) || !world.getBlock(x,y,z).getMaterial().blocksMovement())) y--;
        return y + 1;
    }

    private void fillRoostChest(TileEntityChest chest, Random rand) {
        setSlot(chest, rand, 0, 9,  new ItemStack(ExampleMod.icedragonScales,      1+rand.nextInt(6)));
        setSlot(chest, rand, 1, 5,  new ItemStack(ExampleMod.icedragonFlesh,        1+rand.nextInt(3)));
        setSlot(chest, rand, 2, 7,  new ItemStack(Items.iron_ingot,                 3+rand.nextInt(8)));
        setSlot(chest, rand, 3, 8,  new ItemStack(Items.snowball,                   4+rand.nextInt(8)));
        setSlot(chest, rand, 4, 10, new ItemStack(ExampleMod.dragonBone,            1+rand.nextInt(4)));
        setSlot(chest, rand, 5, 15, new ItemStack(Items.coal,                       2+rand.nextInt(5)));
        setSlot(chest, rand, 6, 20, new ItemStack(Items.flint,                      1+rand.nextInt(4)));
    }

    private void setSlot(TileEntityChest c, Random r, int slot, int chance, ItemStack stack) {
        if (r.nextInt(chance) == 0) c.setInventorySlotContents(slot, stack);
    }

    private static double distSq(int x,int y,int z,int cx,int cy,int cz) {
        double dx=x-cx,dy=y-cy,dz=z-cz; return dx*dx+dy*dy+dz*dz;
    }
}