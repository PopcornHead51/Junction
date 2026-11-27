package com.example.examplemod.dimension.biome;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.Random;

public class Permafrost extends BiomeGenBase {
    public Permafrost(int p_i1977_1_) {
        super(p_i1977_1_);
        this.setTemperatureRainfall(0.0F, 0.0F);
        this.spawnableCreatureList.clear();
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave
        this.topBlock = Blocks.snow;
        this.fillerBlock = Blocks.packed_ice;
        this.enableRain = false;
        this.setBiomeName("Permafrost");
        this.spawnableCreatureList.clear();
    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        int baseX = chunkX + 8;
        int baseZ = chunkZ + 8;

        // ==========================
        // 1. Generate large ice patches
        // ==========================
        int patches = 2 + rand.nextInt(2); // number of patches per chunk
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
                        for (int y = 0; y < 256; y++) {
                            Block current = world.getBlock(worldX, y, worldZ);

                            // Replace topBlock (snow) with ice
                            if (current == this.topBlock) {
                                world.setBlock(worldX, y, worldZ, Blocks.ice, 0, 2);
                            }
                        }
                    }
                }
            }
        }

        // ==========================
        // 2. Existing spike generation
        // ==========================
        for (int i = 0; i < 100; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = 10 + rand.nextInt(245);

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
                double dirX = rand.nextDouble() * 2 - 1;
                double dirY = rand.nextDouble() * 2 - 1;
                double dirZ = rand.nextDouble() * 2 - 1;
                double len = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
                dirX /= len;
                dirY /= len;
                dirZ /= len;

                int spikeLength = 6 + rand.nextInt(12);
                int baseRadius = spikeLength / 4 + rand.nextInt(3);

                for (int step = 0; step < spikeLength; step++) {
                    double cx = x + dirX * step;
                    double cy = y + dirY * step;
                    double cz = z + dirZ * step;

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
                                        if (rand.nextInt(2) == 0) {
                                            world.setBlock(bx, by, bz, Blocks.ice, 0, 2);
                                        } else {
                                            world.setBlock(bx, by, bz, Blocks.packed_ice, 0, 2);
                                        }
                                        world.markBlockForUpdate(bx, by, bz);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

}
