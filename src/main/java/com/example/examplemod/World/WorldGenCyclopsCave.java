package com.example.examplemod.World;

import com.example.examplemod.entities.EntityCyclops;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.ArrayList;
import java.util.Random;

public class WorldGenCyclopsCave extends WorldGenerator {

    // =============================================================
    // Simple weighted loot table simulation.
    // =============================================================
    private static class LootEntry {
        public final ItemStack item;
        public final int weight;
        public final int minCount;
        public final int maxCount;

        public LootEntry(ItemStack item, int weight, int minCount, int maxCount) {
            this.item = item;
            this.weight = weight;
            this.minCount = minCount;
            this.maxCount = maxCount;
        }
    }

    private static final LootEntry[] LOOT_TABLE;

    static {
        ArrayList<LootEntry> list = new ArrayList<LootEntry>();
        // Wool: "minecraft:wool" (using white wool, meta 0)
        list.add(new LootEntry(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 0), 30, 1, 10));
        // Manuscript from your mod: "iceandfire:manuscript"
       // list.add(new LootEntry(new ItemStack(ExampleMod.manuscript, 1), 20, 1, 6));
        // Shears: "minecraft:shears" (non-stackable, so count is forced to 1)
        list.add(new LootEntry(new ItemStack(Items.shears), 10, 1, 1));

        // Only add these entries if "etfuturum" is loaded.
        if (Loader.isModLoaded("etfuturum" )) {
            // Mutton: "minecraft:mutton" using ExampleMod.itemMutton
            if (ExampleMod.itemMutton!=null) list.add(new LootEntry(new ItemStack(ExampleMod.itemMutton), 20, 1, 16));
            // Cooked Mutton: "minecraft:cooked_mutton" using ExampleMod.itemCookedMutton
           if (ExampleMod.itemCookedMutton!=null) list.add(new LootEntry(new ItemStack(ExampleMod.itemCookedMutton), 10, 1, 1));

        }

        // Continue with the rest of the entries.
        // Web: "minecraft:web" (using Blocks.web)
        list.add(new LootEntry(new ItemStack(Item.getItemFromBlock(Blocks.web)), 15, 1, 6));
        list.add(new LootEntry(new ItemStack(Items.wheat), 5, 1, 1));
        list.add(new LootEntry(new ItemStack(Items.apple), 5, 1, 1));
        list.add(new LootEntry(new ItemStack(Items.experience_bottle), 5, 1, 5));
        LOOT_TABLE = list.toArray(new LootEntry[list.size()]);
    }
    // =============================================================
    // End loot table simulation.
    // =============================================================

    // Define our simple custom Axis enum (Forge 1.7.10 does not have EnumFacing.Axis)
    public static enum Axis {
        X, Y, Z;
    }

    @Override
    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        int i1 = 16;
        int i2 = i1 - 2;
        int sheepPenCount = 0;
        int dist = 6;

        // Check that four base positions are not air.
        if (world.isAirBlock(posX + i1 - dist, posY - 3, posZ - i1 + dist) ||
                world.isAirBlock(posX + i1 - dist, posY - 3, posZ + i1 - dist) ||
                world.isAirBlock(posX - i1 + dist, posY - 3, posZ - i1 + dist) ||
                world.isAirBlock(posX - i1 + dist, posY - 3, posZ + i1 - dist)) {
            return false;
        }

        // First pass: generate cave walls and floor.
        {
            int ySize = rand.nextInt(2);
            int j = i1 + rand.nextInt(2);
            int k = 12 + ySize;
            int l = i1 + rand.nextInt(2);
            float f = (j + k + l) * 0.333F + 0.5F;
            float fSq = f * f;
            for (int x = posX - j; x <= posX + j; x++) {
                for (int y = posY - k; y <= posY + k; y++) {
                    for (int z = posZ - l; z <= posZ + l; z++) {
                        float dx = x - posX;
                        float dy = y - posY;
                        float dz = z - posZ;
                        float distanceSq = dx * dx + dy * dy + dz * dz;
                        boolean doorwayX = (x >= posX - 2 + rand.nextInt(2)) && (x <= posX + 2 + rand.nextInt(2));
                        boolean doorwayZ = (z >= posZ - 2 + rand.nextInt(2)) && (z <= posZ + 2 + rand.nextInt(2));
                        boolean isNotInDoorway = (!doorwayX && !doorwayZ && (y > posY))
                                || (y > posY + k - (3 + rand.nextInt(2)));
                        if (distanceSq <= fSq) {
                            if (!(world.getBlock(x, y, z) instanceof BlockChest)
                                    && world.getBlock(x, y, z).getBlockHardness(world, x, y, z) >= 0
                                    && isNotInDoorway) {
                                world.setBlock(x, y, z, Blocks.stone, 0, 3);
                            }
                            if (y == posY) {
                                world.setBlock(x, y, z, Blocks.mossy_cobblestone, 0, 3);
                            }
                            if (y <= posY - 1 && !world.getBlock(x, y, z).isOpaqueCube()) {
                                world.setBlock(x, y, z, Blocks.cobblestone, 0, 3);
                            }
                        }
                    }
                }
            }
        }

        // Second pass: clear interior and add features.
        {
            int ySize = rand.nextInt(2);
            int j = i2 + rand.nextInt(2);
            int k = 10 + ySize;
            int l = i2 + rand.nextInt(2);
            float f = (j + k + l) * 0.333F + 0.5F;
            float fSq = f * f;
            for (int x = posX - j; x <= posX + j; x++) {
                for (int y = posY - k; y <= posY + k; y++) {
                    for (int z = posZ - l; z <= posZ + l; z++) {
                        float dx = x - posX;
                        float dy = y - posY;
                        float dz = z - posZ;
                        if ((dx * dx + dy * dy + dz * dz) <= fSq && y > posY) {
                            if (!(world.getBlock(x, y, z) instanceof BlockChest)) {
                                world.setBlock(x, y, z, Blocks.air, 0, 3);
                            }
                        }
                    }
                }
            }
            for (int x = posX - j; x <= posX + j; x++) {
                for (int y = posY - k; y <= posY + k; y++) {
                    for (int z = posZ - l; z <= posZ + l; z++) {
                        float dx = x - posX;
                        float dy = y - posY;
                        float dz = z - posZ;
                        if ((dx * dx + dy * dy + dz * dz) <= fSq && y == posY) {
                            if (rand.nextInt(130) == 0 && isTouchingAir(world, x, y + 1, z)) {
                                genSkeleton(world, x, y + 1, z, rand, posX, posY, posZ, f);
                            }
                            if (rand.nextInt(130) == 0 && (dx * dx + dz * dz) <= fSq * 0.8F && sheepPenCount < 2) {
                                genSheep(world, x, y + 1, z, rand, posX, posY, posZ, f);
                                sheepPenCount++;
                            }
                            if (rand.nextInt(80) == 0 && isTouchingAir(world, x, y + 1, z)) {
                                // Place gold piles.
                                world.setBlock(x, y + 1, z, ExampleMod.blockGoldPile, 7, 3);
                                world.setBlock(x, y + 1, z - 1, ExampleMod.blockGoldPile, 1 + rand.nextInt(7), 3);
                                world.setBlock(x, y + 1, z + 1, ExampleMod.blockGoldPile, 1 + rand.nextInt(7), 3);
                                world.setBlock(x - 1, y + 1, z, ExampleMod.blockGoldPile, 1 + rand.nextInt(7), 3);
                                world.setBlock(x + 1, y + 1, z, ExampleMod.blockGoldPile, 1 + rand.nextInt(7), 3);

                                // Place a chest above the gold piles.
                                int chestMeta = 2 + rand.nextInt(4);
                                world.setBlock(x, y + 2, z, Blocks.chest, chestMeta, 2);
                                TileEntity te = world.getTileEntity(x, y + 2, z);
                                if (te instanceof TileEntityChest) {
                                    TileEntityChest chest = (TileEntityChest) te;
                                    // Roll between 1 and 4 loot entries.
                                    int rolls = rand.nextInt(4) + 1;
                                    for (int r = 0; r < rolls; r++) {
                                        int totalWeight = 0;
                                        for (LootEntry entry : LOOT_TABLE) {
                                            totalWeight += entry.weight;
                                        }
                                        int randomWeight = rand.nextInt(totalWeight);
                                        LootEntry chosen = null;
                                        for (LootEntry entry : LOOT_TABLE) {
                                            randomWeight -= entry.weight;
                                            if (randomWeight < 0) {
                                                chosen = entry;
                                                break;
                                            }
                                        }
                                        if (chosen != null) {
                                            int count = (chosen.item.getMaxStackSize() > 1)
                                                    ? (chosen.minCount + rand.nextInt(chosen.maxCount - chosen.minCount + 1))
                                                    : 1;
                                            ItemStack lootStack = chosen.item.copy();
                                            lootStack.stackSize = count;
                                            int slot = rand.nextInt(chest.getSizeInventory());
                                            if (chest.getStackInSlot(slot) == null) {
                                                chest.setInventorySlotContents(slot, lootStack);
                                            }
                                        }
                                    }
                                }
                            }
                            if (rand.nextInt(50) == 0 && isTouchingAir(world, x, y + 1, z)) {
                                int torchHeight = rand.nextInt(2) + 1;
                                for (int i = 0; i < torchHeight; i++) {
                                    world.setBlock(x, y + 1 + i, z, Blocks.fence, 0, 3);
                                }
                                world.setBlock(x, y + 1 + torchHeight, z, Blocks.torch, 0, 3);
                            }
                        }
                    }
                }
            }
        }

        // Spawn the cyclops entity.
        EntityCyclops cyclops = new EntityCyclops(world, posX + 0.5, posY + 1.5F, posZ + 0.5);
        cyclops.setPosition(posX + 0.5, posY + 1.5, posZ + 0.5);
        cyclops.rotationYaw = rand.nextFloat() * 360F;
        world.spawnEntityInWorld(cyclops);
        return true;
    }

    private void genSheep(World world, int x, int y, int z, Random rand, int originX, int originY, int originZ, float radius) {
        int width = 5 + rand.nextInt(3);
        int sheepCount = 2 + rand.nextInt(3);
        int sheepSpawned = 0;
        int startX = x;
        int startZ = z;
        int[][] dirOffsets = {
                {0, -1},
                {1, 0},
                {0, 1},
                {-1, 0}
        };

        for (int side = 0; side < 4; side++) {
            int dx = dirOffsets[side][0];
            int dz = dirOffsets[side][1];
            for (int i = 0; i < width; i++) {
                int curX = startX + dx * i;
                int curZ = startZ + dz * i;
                if (squareDist(curX, curZ, originX, originZ) <= radius * radius) {
                    int spawnX = curX + dz;
                    int spawnZ = curZ - dx;
                    if (world.isAirBlock(spawnX, y, spawnZ) && sheepSpawned < sheepCount) {
                        EntitySheep sheep = new EntitySheep(world);
                        sheep.setPosition(spawnX + 0.5F, y + 0.5F, spawnZ + 0.5F);
                        sheep.setFleeceColor(rand.nextInt(4) == 0 ? 4 : 0);
                        if (!world.isRemote) {
                            world.spawnEntityInWorld(sheep);
                        }
                        sheepSpawned++;
                    }
                }
            }
            startX += dx * width;
            startZ += dz * width;
        }
    }

    /**
     * Replaces bone blocks with quartz pillars.
     * If the mod "etfuturum" is loaded, uses ExampleMod.boneBlock; otherwise, does nothing.
     */
    private void genSkeleton(World world, int x, int y, int z, Random rand,
                             int originX, int originY, int originZ, float radius) {
        if (!Loader.isModLoaded("etfuturum")) {
            return;
        }
        int dir = rand.nextInt(4);
        int[][] dirOffsets = { {0, -1}, {1, 0}, {0, 1}, {-1, 0} };
        int dx = dirOffsets[dir][0];
        int dz = dirOffsets[dir][1];
        int metaForMain = getMetaForAxis(getAxisFromOffset(dx, dz)); // 1 for X, 2 for Z
        int pillarMetaMain = 2 + metaForMain; // Vertical = 2, Horizontal X = 3, Horizontal Z = 4.
        int metaForOpposite = (metaForMain == 1) ? 2 : 1;
        int pillarMetaOpp = 2 + metaForOpposite;
        int length = 5 + rand.nextInt(2) * 2;
        int maxRibHeight = rand.nextInt(2);

        for (int i = 0; i < length; i++) {
            int curX = x + dx * i;
            int curY = y;
            int curZ = z + dz * i;
            if (squareDist3D(curX, curY, curZ, originX, originY, originZ) <= radius * radius) {
                world.setBlock(curX, curY, curZ, ExampleMod.boneBlock, pillarMetaMain, 3);
            }
            if (i % 2 != 0) {
                int leftX = curX - dz;
                int leftZ = curZ + dx;
                int rightX = curX + dz;
                int rightZ = curZ - dx;
                if (squareDist3D(leftX, curY, leftZ, originX, originY, originZ) <= radius * radius) {
                    world.setBlock(leftX, curY, leftZ, ExampleMod.boneBlock, pillarMetaOpp, 3);
                }
                if (squareDist3D(rightX, curY, rightZ, originX, originY, originZ) <= radius * radius) {
                    world.setBlock(rightX, curY, rightZ, ExampleMod.boneBlock, pillarMetaOpp, 3);
                }
                for (int ribHeight = 1; ribHeight < maxRibHeight + 2; ribHeight++) {
                    if (squareDist3D(leftX, curY + ribHeight, leftZ, originX, originY, originZ) <= radius * radius) {
                        world.setBlock(leftX, curY + ribHeight, leftZ, ExampleMod.boneBlock, 2, 3);
                    }
                    if (squareDist3D(rightX, curY + ribHeight, rightZ, originX, originY, originZ) <= radius * radius) {
                        world.setBlock(rightX, curY + ribHeight, rightZ, ExampleMod.boneBlock, 2, 3);
                    }
                }
                if (squareDist3D(leftX, curY + maxRibHeight + 2, leftZ, originX, originY, originZ) <= radius * radius) {
                    world.setBlock(leftX, curY + maxRibHeight + 2, leftZ, ExampleMod.boneBlock, pillarMetaOpp, 3);
                }
                if (squareDist3D(rightX, curY + maxRibHeight + 2, rightZ, originX, originY, originZ) <= radius * radius) {
                    world.setBlock(rightX, curY + maxRibHeight + 2, rightZ, ExampleMod.boneBlock, pillarMetaOpp, 3);
                }
            }
        }
    }

    private float squareDist(int x1, int z1, int x2, int z2) {
        int dx = x1 - x2;
        int dz = z1 - z2;
        return dx * dx + dz * dz;
    }

    private float squareDist3D(int x1, int y1, int z1, int x2, int y2, int z2) {
        int dx = x1 - x2;
        int dy = y1 - y2;
        int dz = z1 - z2;
        return dx * dx + dy * dy + dz * dz;
    }

    private boolean isTouchingAir(World world, int x, int y, int z) {
        return world.isAirBlock(x + 1, y, z)
                && world.isAirBlock(x - 1, y, z)
                && world.isAirBlock(x, y, z + 1)
                && world.isAirBlock(x, y, z - 1);
    }

    // Use our custom Axis enum.
    private Axis getAxisFromOffset(int dx, int dz) {
        return (dx != 0) ? Axis.X : Axis.Z;
    }

    /**
     * Given our custom Axis, return a base meta value for horizontal orientation.
     * For quartz pillars: Y (vertical) = 0, X = 1, Z = 2.
     */
    private int getMetaForAxis(Axis axis) {
        if (axis == Axis.X) {
            return 1;
        } else if (axis == Axis.Z) {
            return 2;
        } else {
            return 0;
        }
    }
}
