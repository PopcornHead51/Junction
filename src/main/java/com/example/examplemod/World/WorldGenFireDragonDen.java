package com.example.examplemod.World;

import com.example.examplemod.entities.EntityFireDragon;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 1.7.10 port of I&F WorldGenFireDragonCave.
 *
 * Generates a buried multi-chamber cave lined with chared stone,
 * filled with gold piles and loot chests, with a sleeping fire dragon inside.
 *
 * Spawns underground (y=20-40), only where sky is not visible.
 */
public class WorldGenFireDragonDen extends WorldGenerator {

    private static boolean isMale;

    @Override
    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        isMale = rand.nextBoolean();
        int dragonAge = 75 + rand.nextInt(50);
        int radius = (int)(dragonAge * 0.2F) + rand.nextInt(8);

        List<int[]> spheres = new ArrayList<>();

        // Main chamber
        createShell(world, rand, posX, posY, posZ, radius, spheres);

        // 3-4 side chambers
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int i = 0; i < 3 + rand.nextInt(2); i++) {
            int[] dir = dirs[rand.nextInt(dirs.length)];
            int sideR = 2 * (radius / 3) + rand.nextInt(8);
            createShell(world, rand,
                    posX + dir[0] * (radius - 2),
                    posY,
                    posZ + dir[1] * (radius - 2),
                    sideR, spheres);
        }

        // Hollow out and decorate each chamber
        for (int[] sphere : spheres) {
            hollowOut(world, rand, sphere[0], sphere[1], sphere[2], sphere[3] - 2);
            decorateCave(world, rand, sphere[0], sphere[1], sphere[2], sphere[3] + 2);
        }

        // Spawn dragon at centre, sleeping
        EntityFireDragon dragon = new EntityFireDragon(world);
        dragon.setGender(isMale);
        dragon.growDragon(dragonAge);
        dragon.setAgingDisabled(true);
        dragon.setHealth(dragon.getMaxHealth());
        dragon.setVariant(rand.nextInt(4));
        dragon.setPositionAndRotation(posX + 0.5, posY + 0.5, posZ + 0.5,
                rand.nextFloat() * 360F, 0F);
        dragon.setSleeping(true);
        dragon.homePos = new int[]{posX, posY, posZ};
        dragon.hasHomePosition = true;
        dragon.setHunger(50);
        if (!world.isRemote) world.spawnEntityInWorld(dragon);

        return true;
    }

    /** Fill a sphere with chared stone/cobblestone, occasionally ores. */
    private void createShell(World world, Random rand, int cx, int cy, int cz,
                             int radius, List<int[]> spheres) {
        int j = radius, k = radius / 2, l = radius;
        float f = (j + k + l) * 0.333F + 0.5F;
        for (int bx = cx - j; bx <= cx + j; bx++) {
            for (int by = cy - k; by <= cy + k; by++) {
                for (int bz = cz - l; bz <= cz + l; bz++) {
                    double d = distSq(bx, by, bz, cx, cy, cz);
                    if (d <= f * f) {
                        Block here = world.getBlock(bx, by, bz);
                        if (here instanceof BlockContainer) continue;
                        if (here.getBlockHardness(world, bx, by, bz) < 0) continue;

                        if (rand.nextInt(15) == 0) {
                            // Scatter ore veins
                            int r = rand.nextInt(200);
                            if      (r < 30)  world.setBlock(bx, by, bz, Blocks.iron_ore,     0, 2);
                            else if (r < 40)  world.setBlock(bx, by, bz, Blocks.gold_ore,     0, 2);
                            else if (r < 50)  world.setBlock(bx, by, bz, Blocks.coal_ore,     0, 2);
                            else if (r < 60)  world.setBlock(bx, by, bz, Blocks.redstone_ore, 0, 2);
                            else if (r < 70)  world.setBlock(bx, by, bz, Blocks.lapis_ore,    0, 2);
                            else if (r < 80)  world.setBlock(bx, by, bz, Blocks.diamond_ore,  0, 2);
                            else if (r < 90)  world.setBlock(bx, by, bz, Blocks.emerald_ore,  0, 2);
                            else              world.setBlock(bx, by, bz, ExampleMod.blockCharedStone, 0, 2);
                        } else {
                            world.setBlock(bx, by, bz,
                                    rand.nextBoolean() ? ExampleMod.blockCharedCobblestone
                                            : ExampleMod.blockCharedStone, 0, 2);
                        }
                    }
                }
            }
        }
        spheres.add(new int[]{cx, cy, cz, radius});
    }

    /** Carve air into the sphere interior. */
    private void hollowOut(World world, Random rand, int cx, int cy, int cz, int radius) {
        int j = radius, k = radius / 2, l = radius;
        float f = (j + k + l) * 0.333F + 0.5F;
        for (int bx = cx - j; bx <= cx + j; bx++) {
            for (int by = cy - k; by <= cy + k; by++) {
                for (int bz = cz - l; bz <= cz + l; bz++) {
                    double d = distSq(bx, by, bz, cx, cy, cz);
                    float fuzz = MathHelper.clamp_float(rand.nextFloat(), 0.75F, 1.0F);
                    if (d <= f * f * fuzz) {
                        if (!(world.getBlock(cx, cy, cz) instanceof BlockContainer)) {
                            world.setBlock(bx, by, bz, Blocks.air, 0, 2);
                        }
                    }
                }
            }
        }
    }

    /** Add stalactites on ceiling and scatter gold/chests on floor. */
    private void decorateCave(World world, Random rand, int cx, int cy, int cz, int radius) {
        // Ceiling stalactites
        WorldGenCaveStalactites ceilDeco = new WorldGenCaveStalactites(ExampleMod.blockCharedStone);
        for (int i = 0; i < 15 + rand.nextInt(10); i++) {
            int ox = cx + rand.nextInt(radius) - radius / 2;
            int oz = cz + rand.nextInt(radius) - radius / 2;
            int oy = cy + radius / 2 - 1;
            ceilDeco.generate(world, rand, ox, oy, oz);
        }

        // Floor decorations
        int j = radius, k = radius / 2, l = radius;
        float f = (j + k + l) * 0.333F + 0.5F;
        for (int bx = cx - j; bx <= cx + j; bx++) {
            for (int by = cy - k; by <= cy + k / 2; by++) {
                for (int bz = cz - l; bz <= cz + l; bz++) {
                    double d = distSq(bx, by, bz, cx, cy, cz);
                    if (d <= f * f) {
                        Block below = world.getBlock(bx, by - 1, bz);
                        Block here  = world.getBlock(bx, by, bz);
                        boolean onRock = below.getMaterial() == Material.rock;
                        boolean airHere = here == Blocks.air;
                        if (onRock && airHere) {
                            setGoldPile(world, rand, bx, by, bz);
                        }
                    }
                }
            }
        }
    }

    private void setGoldPile(World world, Random rand, int x, int y, int z) {
        if (world.getBlock(x, y, z) instanceof BlockContainer) return;
        int chance = rand.nextInt(99) + 1;
        int goldRand = Math.max(1, 10) * (isMale ? 1 : 2);
        if (chance < 60) {
            if (rand.nextInt(goldRand) == 0) {
                // Gold pile (meta = layers-1, 0-7)
                world.setBlock(x, y, z, ExampleMod.blockGoldPile, rand.nextInt(7), 3);
            }
            // else leave as air
        } else if (chance == 61) {
            world.setBlock(x, y, z, Blocks.chest, 0, 2);
            TileEntityChest chest = (TileEntityChest) world.getTileEntity(x, y, z);
            if (chest != null) fillDenChest(chest, rand);
        }
    }

    private void fillDenChest(TileEntityChest chest, Random rand) {
        setSlot(chest, rand, 0, 4,  new ItemStack(ExampleMod.firedragonScales,  2 + rand.nextInt(8)));
        setSlot(chest, rand, 1, 5,  new ItemStack(ExampleMod.firedragonFlesh,   1 + rand.nextInt(3)));
        setSlot(chest, rand, 2, 6,  new ItemStack(Items.gold_nugget,            4 + rand.nextInt(12)));
        setSlot(chest, rand, 3, 8,  new ItemStack(Items.gold_ingot,             1 + rand.nextInt(6)));
        setSlot(chest, rand, 4, 10, new ItemStack(Items.diamond,                1 + rand.nextInt(3)));
        setSlot(chest, rand, 5, 6,  new ItemStack(Items.fire_charge,            1 + rand.nextInt(4)));
        setSlot(chest, rand, 6, 8,  new ItemStack(ExampleMod.dragonBone,        1 + rand.nextInt(4)));
        setSlot(chest, rand, 7, 12, new ItemStack(Items.coal,                   3 + rand.nextInt(6)));
        setSlot(chest, rand, 8, 15, new ItemStack(Items.flint,                  2 + rand.nextInt(4)));
    }

    private void setSlot(TileEntityChest chest, Random rand, int slot, int chance, ItemStack stack) {
        if (rand.nextInt(chance) == 0) chest.setInventorySlotContents(slot, stack);
    }

    private static double distSq(int x, int y, int z, int cx, int cy, int cz) {
        double dx=x-cx, dy=y-cy, dz=z-cz;
        return dx*dx+dy*dy+dz*dz;
    }
}