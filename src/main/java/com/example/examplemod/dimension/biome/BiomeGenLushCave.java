package com.example.examplemod.dimension.biome;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenTrees;

import java.util.*;

public class BiomeGenLushCave extends BiomeGenBase {

    public BiomeGenLushCave(int id) {
        super(id);

        this.setBiomeName("LushCave");
        this.enableRain = false;
        this.setTemperatureRainfall(0.8F, 0.0F); // warm and humid
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave

        this.topBlock = Blocks.grass;
        this.fillerBlock = Blocks.dirt;

        this.waterColorMultiplier = 0x33cc66;

        this.spawnableCreatureList.clear();
        this.spawnableMonsterList.clear();

        // Add cave-friendly mobs if desired, for now empty
        // You can add bats, cave spiders, or custom mobs here
    }

    @Override
    public int getBiomeGrassColor(int x, int y, int z) {
        return 0x4CAF50; // lush green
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

            //int type = rand.nextBoolean() ? 0 : 1;
            WorldGenTrees mushroomGen = new WorldGenTrees(false);
            mushroomGen.generate(world, rand, x, y, z);
        }


        for (int i = 0; i < 400; ++i) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = rand.nextInt(240);

            while (y > 5 && !world.isAirBlock(x, y, z)) {
                y--;
            }

            switch (rand.nextInt(3)) {
                case 0: {
                    WorldGenTallGrass tallGrass = new WorldGenTallGrass(Blocks.tallgrass, 1);
                    tallGrass.generate(world, rand, x, y, z); break;}
                case 1: {
                    WorldGenTallGrass tallGrass = new WorldGenTallGrass(Blocks.tallgrass, 2);
                    tallGrass.generate(world, rand, x, y, z); break;}
                case 2 : {
                    Block[] flowers = {Blocks.red_flower, Blocks.yellow_flower};
                    Block flower = flowers[rand.nextInt(flowers.length)];
                    new net.minecraft.world.gen.feature.WorldGenFlowers(flower).generate(world, rand, x, y, z);
                break;}

            }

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

        for (int i = 0; i < 30; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = 10 + rand.nextInt(245);

            // Start only if current pos is air and at least one adjacent block is solid (so it "attaches" to something)
            boolean hasAnchor = false;
            for (int ax = -1; ax <= 1 && !hasAnchor; ax++) {
                for (int ay = -1; ay <= 1 && !hasAnchor; ay++) {
                    for (int az = -1; az <= 1 && !hasAnchor; az++) {
                        if (!(ax == 0 && ay == 0 && az == 0)) {
                            Block adj = world.getBlock(x + ax, y + ay, z + az);
                            if (adj != null && adj.getMaterial().isSolid()) {
                                hasAnchor = true;
                            }
                        }
                    }
                }
            }

            if (hasAnchor && world.isAirBlock(x, y, z)) {
                // Random growth direction (unit vector)
                double dirX = rand.nextDouble() * 2 - 1;
                double dirY = rand.nextDouble() * 2 - 1;
                double dirZ = rand.nextDouble() * 2 - 1;
                double len = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
                dirX /= len;
                dirY /= len;
                dirZ /= len;

                // Spike length
                int spikeLength = 4 + rand.nextInt(6); // 4–9 blocks
                int baseRadius = spikeLength / 4 + rand.nextInt(2);

                // Build spike along the chosen direction
                for (int step = 0; step < spikeLength; step++) {
                    double cx = x + dirX * step;
                    double cy = y + dirY * step;
                    double cz = z + dirZ * step;

                    // Taper radius
                    float radius = (1.0F - (float) step / (float) spikeLength) * baseRadius;
                    int ir = MathHelper.ceiling_float_int(radius);

                    for (int dx = -ir; dx <= ir; dx++) {
                        for (int dy = -ir; dy <= ir; dy++) {
                            for (int dz = -ir; dz <= ir; dz++) {
                                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                                if (dist <= radius) {
                                    int bx = (int) Math.round(cx + dx);
                                    int by = (int) Math.round(cy + dy);
                                    int bz = (int) Math.round(cz + dz);

                                    if (world.isAirBlock(bx, by, bz)) {
                                        world.setBlock(bx, by, bz, ExampleMod.growthCrystal, 0, 2);
                                        world.updateLightByType(EnumSkyBlock.Block, bx, by, bz);
                                        world.markBlockForUpdate(bx, by, bz);
                                    }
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
        return 0x66BB6A; // slightly lighter green
    }

    @Override
    public int getSkyColorByTemp(float temperature) {
        return 0x226644; // darker jungle-toned green
    }
}
