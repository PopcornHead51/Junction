package com.example.examplemod.dimension.biome;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.EntityRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenDesert;
import net.minecraft.world.biome.BiomeGenMushroomIsland;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenDesertWells;
import net.minecraft.world.gen.feature.WorldGenVines;

import java.util.*;

public class MushroomCave extends BiomeGenBase {

    public MushroomCave(int p_i1977_1_) {
        super(p_i1977_1_);
        this.spawnableCreatureList.clear();
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave
        this.topBlock = Blocks.mycelium;
        this.fillerBlock = Blocks.dirt;
        this.enableRain = false;

        this.setBiomeName("MushroomCave");
        this.theBiomeDecorator.mushroomsPerChunk = 2000;
        this.theBiomeDecorator.clayPerChunk = 30;
        this.spawnableCreatureList.clear();
    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        int baseX = chunkX + 8; // Center of chunk
        int baseZ = chunkZ + 8;

        // Big mushrooms
        for (int i = 0; i < 400; ++i) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = rand.nextInt(240);

            while (y > 5 && !world.isAirBlock(x, y, z)) {
                y--;
            }

            boolean hasRoom = true;
            for (int offset = 0; offset < 6; ++offset) {
                if (!world.isAirBlock(x, y + offset, z)) {
                    hasRoom = false;
                    break;
                }
            }
            if (!hasRoom) continue;

            int type = rand.nextBoolean() ? 0 : 1;
            WorldGenBigMushroom mushroomGen = new WorldGenBigMushroom(type);
            mushroomGen.generate(world, rand, x, y, z);
        }

        // Hanging vine columns (more common now)
        for (int i = 0; i < 4000; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = 50 + rand.nextInt(205); // up to y=255

            if (!world.isAirBlock(x, y, z)) continue;
            Block above = world.getBlock(x, y + 1, z);
            if (above != null && above.getMaterial().isSolid()) {
                int maxLength = 5 + rand.nextInt(5);
                for (int i1 = 0; i1 < maxLength && world.isAirBlock(x, y - i1, z); i1++) {
                    world.setBlock(x, y - i1, z, Blocks.vine, 1, 2);
                }
            }
        }

        for (int i = 0; i < 100; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = 10 + rand.nextInt(245);

            Block above = world.getBlock(x, y + 1, z);

            // Check for solid ceiling above and air at the starting position
            if (above != null && above.getMaterial().isSolid() && world.isAirBlock(x, y, z)) {

                // Random blob radius for more organic shapes
                int radius = 2 + rand.nextInt(2); // 2–3 blocks

                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dy = -radius; dy <= radius; dy++) {
                        for (int dz = -radius; dz <= radius; dz++) {
                            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

                            // Randomize edges for a natural blob shape
                            if (dist <= radius - 0.3 + rand.nextFloat() * 0.6) {
                                int fx = x + dx;
                                int fy = y + dy;
                                int fz = z + dz;

                                // Only place in air so it doesn't overwrite solid blocks
                                if (world.isAirBlock(fx, fy, fz)) {
                                    world.setBlock(fx, fy, fz, ExampleMod.glowingFungus, 0, 2);

                                    // Force light recalculation
                                    world.updateLightByType(EnumSkyBlock.Block, fx, fy, fz);
                                    world.markBlockForUpdate(fx, fy, fz);
                                }
                            }
                        }
                    }
                }
            }
        }


        super.decorate(world, rand, chunkX, chunkZ);
    }




    @Override
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x665577; // dark muted purple, mushroom-like
    }


    @Override
    public int getSkyColorByTemp(float temperature) {
        return 0x221133; // deep violet-black, underground darkness
    }


}
