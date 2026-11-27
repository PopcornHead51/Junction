package com.example.examplemod.World;

import com.example.examplemod.entities.EntityFireDragon;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/**
 * 1.7.10 port of I&F WorldGenFireDragonRoosts.
 *
 * API differences:
 *   BlockPos → x/y/z ints
 *   BlockPos.getAllInBox → manual triple loops
 *   IBlockState → block + metadata
 *   world.setBlockState → world.setBlock
 *   world.isAirBlock(BlockPos) → world.isAirBlock(x,y,z)
 *   world.getHeight(BlockPos) → world.getTopSolidOrLiquidBlock(x,z) + 1
 */
public class WorldGenFireDragonRoost extends WorldGenerator {

    @Override
    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        boolean isMale = rand.nextBoolean();
        int radius = 12 + rand.nextInt(8);

        // ── Pass 1: char the surface grass in an ellipse ────────────────────
        {
            int j = radius, k = 2, l = radius;
            float f = (j + k + l) * 0.333F + 0.5F;
            for (int bx = posX - j; bx <= posX + j; bx++) {
                for (int by = posY - k; by <= posY + k; by++) {
                    for (int bz = posZ - l; bz <= posZ + l; bz++) {
                        int yAdd = by - posY;
                        double distSq = distSq(bx, by, bz, posX, posY, posZ);
                        if (distSq <= f * f && yAdd < 2 + rand.nextInt(k)
                                && !world.isAirBlock(bx, by - 1, bz)) {
                            if (world.getBlock(bx, by, bz).getMaterial() == Material.grass) {
                                world.setBlock(bx, by, bz, ExampleMod.blockCharedGrass, 0, 2);
                            }
                        }
                    }
                }
            }
            // Bury grass under char dirt if not exposed
            for (int bx = posX - j; bx <= posX + j; bx++) {
                for (int by = posY - k; by <= posY + k; by++) {
                    for (int bz = posZ - l; bz <= posZ + l; bz++) {
                        if (world.getBlock(bx, by, bz) == ExampleMod.blockCharedGrass
                                && !world.isAirBlock(bx, by + 1, bz)) {
                            world.setBlock(bx, by, bz, ExampleMod.blockCharedDirt, 0, 2);
                        }
                    }
                }
            }
        }

        // ── Pass 2: fill interior with char gravel/dirt ─────────────────────
        {
            int j = radius, k = radius / 5, l = radius;
            float f = (j + k + l) * 0.333F + 0.5F;
            for (int bx = posX - j; bx <= posX + j; bx++) {
                for (int by = posY - k; by <= posY; by++) {
                    for (int bz = posZ - l; bz <= posZ + l; bz++) {
                        double distSq = distSq(bx, by, bz, posX, posY, posZ);
                        if (distSq < f * f) {
                            world.setBlock(bx, by, bz,
                                    rand.nextBoolean() ? ExampleMod.blockCharedGravel : ExampleMod.blockCharedDirt,
                                    0, 2);
                        } else if (distSq == f * f) {
                            world.setBlock(bx, by, bz, ExampleMod.blockCharedCobblestone, 0, 2);
                        }
                    }
                }
            }
        }

        // ── Pass 3: clear air in the centre bowl ────────────────────────────
        {
            int jr = radius - 2, k = 2, l = radius - 2;
            float f = (jr + k + l) * 0.333F + 0.5F;
            for (int bx = posX - jr; bx <= posX + jr; bx++) {
                for (int by = posY - k + 2; by <= posY + k; by++) {
                    for (int bz = posZ - l; bz <= posZ + l; bz++) {
                        if (distSq(bx, by, bz, posX, posY, posZ) <= f * f) {
                            world.setBlock(bx, by, bz, Blocks.air, 0, 2);
                        }
                    }
                }
            }
        }

        // ── Pass 4: scatter decorations over a wider area ───────────────────
        {
            int wr = radius + 15, k = (wr / 5);
            float f = (wr + k + wr) * 0.333F + 0.5F;
            for (int bx = posX - wr; bx <= posX + wr; bx++) {
                for (int by = posY - k; by <= posY + k; by++) {
                    for (int bz = posZ - wr; bz <= posZ + wr; bz++) {
                        double distSq = distSq(bx, by, bz, posX, posY, posZ);
                        if (distSq <= f * f) {
                            double dist = distSq / (f * f);

                            if (!world.isAirBlock(posX, posY, posZ) && rand.nextDouble() > dist * 0.5) {
                                transformBlock(world, bx, by, bz);
                            }

                            // Boulders
                            if (dist > 0.5 && rand.nextInt(1000) == 0) {
                                int sy = world.getTopSolidOrLiquidBlock(bx, bz);
                                new WorldGenRoostBoulder(ExampleMod.blockCharedCobblestone, rand.nextInt(3), true)
                                        .generate(world, rand, bx, sy, bz);
                            }

                            // Ash piles
                            if (rand.nextInt(1000) == 0) {
                                int sy = world.getTopSolidOrLiquidBlock(bx, bz);
                                new WorldGenRoostPile(ExampleMod.blockAsh)
                                        .generate(world, rand, bx, sy, bz);
                            }

                            // Gold piles (closer to centre, more for female)
                            if (dist < 0.3 && rand.nextInt(isMale ? 250 : 400) == 0) {
                                int sy = degradeSurface(world, bx, bz);
                                new WorldGenRoostGoldPile(ExampleMod.blockGoldPile)
                                        .generate(world, rand, bx, sy, bz);
                            }

                            // Loot chests
                            if (dist < 0.3 && rand.nextInt(isMale ? 500 : 700) == 0) {
                                int sy = degradeSurface(world, bx, bz);
                                if (world.isAirBlock(bx, sy, bz)) {
                                    world.setBlock(bx, sy, bz, Blocks.chest, 0, 2);
                                    TileEntityChest chest = (TileEntityChest) world.getTileEntity(bx, sy, bz);
                                    if (chest != null) {
                                        fillRoostChest(chest, rand);
                                    }
                                }
                            }

                            // Stone arches
                            if (rand.nextInt(5000) == 0) {
                                int sy = world.getTopSolidOrLiquidBlock(bx, bz);
                                new WorldGenRoostArch(ExampleMod.blockCharedCobblestone)
                                        .generate(world, rand, bx, sy, bz);
                            }
                        }
                    }
                }
            }
        }

        // ── Spawn the dragon ─────────────────────────────────────────────────
        {
            EntityFireDragon dragon = new EntityFireDragon(world);
            dragon.setGender(isMale);
            dragon.growDragon(40 + radius);
            dragon.setAgingDisabled(true);
            dragon.setHealth(dragon.getMaxHealth());
            dragon.setVariant(rand.nextInt(4));
            dragon.setPositionAndRotation(posX + 0.5,
                    world.getTopSolidOrLiquidBlock(posX, posZ) + 1.5,
                    posZ + 0.5, rand.nextFloat() * 360F, 0F);
            dragon.homePos = new int[]{posX, posY, posZ};
            dragon.hasHomePosition = true;
            dragon.setHunger(50);
            if (!world.isRemote) world.spawnEntityInWorld(dragon);
        }

        return true;
    }

    /** Replace natural blocks with their charred equivalents. */
    private void transformBlock(World world, int x, int y, int z) {
        Block b = world.getBlock(x, y, z);
        float hardness = b.getBlockHardness(world, x, y, z);
        if (hardness == -1F) return; // unbreakable
        if (b instanceof net.minecraft.block.BlockContainer) return;

        Material mat = b.getMaterial();
        if (mat == Material.grass) {
            world.setBlock(x, y, z, ExampleMod.blockCharedGrass, 0, 2);
        } else if (mat == Material.ground && b == Blocks.dirt) {
            world.setBlock(x, y, z, ExampleMod.blockCharedDirt, 0, 2);
        } else if (mat == Material.ground && b == Blocks.gravel) {
            world.setBlock(x, y, z, ExampleMod.blockCharedGravel, 0, 2);
        } else if (mat == Material.rock && (b == Blocks.cobblestone || b == Blocks.mossy_cobblestone)) {
            world.setBlock(x, y, z, ExampleMod.blockCharedCobblestone, 0, 2);
        } else if (mat == Material.rock && b != ExampleMod.blockCharedCobblestone) {
            world.setBlock(x, y, z, ExampleMod.blockCharedStone, 0, 2);
        } else if (mat == Material.wood) {
            world.setBlock(x, y, z, ExampleMod.blockAsh, 0, 2);
        } else if (mat == Material.leaves || mat == Material.plants || mat == Material.vine) {
            world.setBlock(x, y, z, Blocks.air, 0, 2);
        }
    }

    /** Walk down to the first solid block. */
    private int degradeSurface(World world, int x, int z) {
        int y = world.getTopSolidOrLiquidBlock(x, z);
        while (y > 1 && (world.isAirBlock(x, y, z) || !world.getBlock(x, y, z).getMaterial().blocksMovement())) {
            y--;
        }
        return y + 1;
    }

    /** Fill a roost chest with dragon-themed loot. */
    private void fillRoostChest(TileEntityChest chest, Random rand) {
        // Dragon scales
        setChestSlot(chest, rand, 0, 9,  new ItemStack(ExampleMod.firedragonScales,  1 + rand.nextInt(6)));
        setChestSlot(chest, rand, 2, 5,  new ItemStack(ExampleMod.firedragonFlesh, 1 + rand.nextInt(3)));
        setChestSlot(chest, rand, 1, 7,  new ItemStack(Items.gold_nugget,             3 + rand.nextInt(8)));
        setChestSlot(chest, rand, 3, 6,  new ItemStack(Items.gold_ingot,              1 + rand.nextInt(4)));
        setChestSlot(chest, rand, 5, 8,  new ItemStack(Items.fire_charge,             1 + rand.nextInt(3)));
        setChestSlot(chest, rand, 8, 15, new ItemStack(ExampleMod.dragonBone,     1 + rand.nextInt(4)));
        setChestSlot(chest, rand, 10, 20, new ItemStack(Items.coal,                   2 + rand.nextInt(5)));
        setChestSlot(chest, rand, 12, 25, new ItemStack(Items.flint,                  1 + rand.nextInt(4)));
    }

    private void setChestSlot(TileEntityChest chest, Random rand, int slot, int chance, ItemStack stack) {
        if (rand.nextInt(chance) == 0) {
            chest.setInventorySlotContents(slot, stack);
        }
    }

    private static double distSq(int x, int y, int z, int cx, int cy, int cz) {
        double dx = x - cx, dy = y - cy, dz = z - cz;
        return dx*dx + dy*dy + dz*dz;
    }
}