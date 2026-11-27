package com.example.examplemod.item;

import com.example.examplemod.World.StructureBedrockVent;
import com.example.examplemod.World.StructureBedrockVentUpsideDown;
import com.example.examplemod.World.WorldGenCyclopsCave;
import com.example.examplemod.World.WorldGenSirenIsland;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

public class ItemStructureSpawner extends Item {

    public ItemStructureSpawner() {
        // Set the maximum stack size to 1 and assign unlocalized name and texture.
        this.setMaxStackSize(1);
        this.setUnlocalizedName("structureSpawner");
        this.setTextureName("minecraft:stick"); // Adjust your modid and texture path accordingly.
        this.setCreativeTab(ExampleMod.tabExampleMod);
    }

    /**
     * Called when the player right clicks with this item in hand.
     * Spawns the cyclops cave structure about 10 blocks ahead of where the player is looking.
     */
    @Override
    public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
        // Only run on the server side.
        if (!worldIn.isRemote) {
            Random rand = new Random();
            // Get the player's look vector to determine direction.
            Vec3 look = player.getLookVec();
            // Calculate a spawn point approximately 10 blocks in front of the player.
            int spawnX = MathHelper.floor_double(player.posX + look.xCoord * 10);
            int spawnY = MathHelper.floor_double(player.posY);
            int spawnZ = MathHelper.floor_double(player.posZ + look.zCoord * 10);

            // Create an instance of your structure generator and attempt to generate it.
            //StructureBedrockVentUpsideDown generator = new StructureBedrockVentUpsideDown();
            //generator.generate(worldIn, rand, spawnX, spawnY, spawnZ, ExampleMod.TeleporterOverworld);
            generateLandingTower(worldIn,spawnX,spawnY);
            // Optionally inform the player if the structure was successfully generated.

        }
        return itemStackIn;
    }

    public void generateLandingTower(World world, int x, int z) {
        Random rand = new Random(x * 341873128712L + z * 132897987541L); // seed for consistency

        int topY = world.getActualHeight() - 2;
        int y = world.getTopSolidOrLiquidBlock(x, z);

        if (y < 5) {
            y = 5; // ensure we don't get caves
        }

        int poolY = topY;
        int towerHeight = poolY - y;

        // Build the tower core
        for (int dy = 0; dy <= towerHeight; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Block block = Blocks.stonebrick;
                    int meta = 0;

                    if (rand.nextFloat() < 0.1f) {
                        block = Blocks.cobblestone;
                    } else if (rand.nextFloat() < 0.1f) {
                        block = Blocks.stonebrick;
                        meta = 2; // cracked variant
                    } else if (rand.nextFloat() < 0.05f) {
                        continue; // missing block
                    }

                    world.setBlock(x + dx, y + dy, z + dz, block, meta, 2);
                }
            }
        }

        // Create water pool at the top
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                world.setBlock(x + dx, poolY + 1, z + dz, Blocks.water);
            }
        }

        // Add spiral staircase around the tower
        for (int dy = 0; dy <= towerHeight; dy++) {
            int stairX = x + ((dy / 4) % 4 == 0 ? 2 : ((dy / 4) % 4 == 1 ? 0 : -2));
            int stairZ = z + ((dy / 4) % 4 == 0 ? 0 : ((dy / 4) % 4 == 1 ? 2 : -2));

            Block stairBlock = Blocks.stone_brick_stairs;
            int stairMeta = (dy / 4) % 4; // rotate stairs to spiral

            if (rand.nextFloat() < 0.15f) {
                continue; // missing stair for decay
            }

            world.setBlock(stairX, y + dy, stairZ, stairBlock, stairMeta, 2);
        }
    }

}
