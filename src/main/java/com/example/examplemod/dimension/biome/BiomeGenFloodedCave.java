package com.example.examplemod.dimension.biome;

import java.util.Random;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenFloodedCave extends BiomeGenBase {

    public BiomeGenFloodedCave(int id) {
        super(id);
        this.setBiomeName("Flooded Cave");
        this.enableRain = false;
        this.setTemperatureRainfall(0.8F, 0.0f); // warm and humid
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave

        this.topBlock = Blocks.stone;
        this.fillerBlock = Blocks.stone;

        this.waterColorMultiplier = 0x33cc66;

        this.spawnableCreatureList.clear();
        this.spawnableMonsterList.clear();

        // Add cave-friendly mobs if desired, for now empty
        // You can add bats, cave spiders, or custom mobs here
    }

    @Override
    public void decorate(World world, Random rand, int blockX, int blockZ) {
        super.decorate(world, rand, blockX, blockZ);

        final int baseX = blockX;
        final int baseZ = blockZ;
        for (int i = 0; i < 50; i++) {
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
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = baseX + dx;
                int z = baseZ + dz;

                for (int y = 1; y < 240; y++) {
                    // Only touch air blocks
                    if (world.getBlock(x, y, z) == net.minecraft.init.Blocks.air) {

                        // Check biome
                        net.minecraft.world.biome.BiomeGenBase here = world.getBiomeGenForCoords(x, z);

                        if (here == this) {
                            // Are we at a biome border?
                            boolean border = false;
                            for (int ox = -1; ox <= 1 && !border; ox++) {
                                for (int oz = -1; oz <= 1 && !border; oz++) {
                                    if (ox == 0 && oz == 0) continue;
                                    net.minecraft.world.biome.BiomeGenBase neighbor =
                                            world.getBiomeGenForCoords(x + ox, z + oz);
                                    if (neighbor != this) {
                                        border = true;
                                    }
                                }
                            }

                            if (border) {
                                world.setBlock(x, y, z, Blocks.hardened_clay, 0, 2);
                            } else {
                                world.setBlock(x, y, z, net.minecraft.init.Blocks.water, 0, 2);
                            }
                        }
                    }
                }
            }

        }

        int patches =  rand.nextInt(2); // number of patches per chunk
        for (int p = 0; p < patches; p++) {
            int centerX = baseX + rand.nextInt(16);
            int centerZ = baseZ + rand.nextInt(16);
            int radius = 5 + rand.nextInt(8); // patch size

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius) { // circle shape
                        int worldX = centerX + dx;
                        int worldZ = centerZ + dz;

                        // Scan entire height
                        for (int y = 0; y < 200; y++) {
                            Block current = world.getBlock(worldX, y, worldZ);

                            if (current == this.topBlock && world.getBlock(worldX,y+1,worldZ)==Blocks.water) {
                                if (ExampleMod.magmaBlock!=null)world.setBlock(worldX, y, worldZ, ExampleMod.magmaBlock, 0, 2);
                            }
                        }
                    }
                }
            }
        }



        }}


