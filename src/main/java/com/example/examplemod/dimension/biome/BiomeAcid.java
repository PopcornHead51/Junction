package com.example.examplemod.dimension.biome;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.example.examplemod.block.BlockCrumblingBedrock;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class BiomeAcid extends BiomeGenBase implements FillerBiome {


    public BiomeAcid(int id) {
        super(id);
        setBiomeName("Acid Caves");
        this.enableRain = false;

        topBlock = Blocks.obsidian;
        fillerBlock = Blocks.obsidian;
        theBiomeDecorator.treesPerChunk = -999;
        this.setTemperatureRainfall(2.0F, 0.0F);
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave

    }

    @Override
    public Block getFillerBlock(){
        return Blocks.obsidian;
    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        super.decorate(world, rand, chunkX, chunkZ);

        Chunk chunk = world.getChunkFromBlockCoords(chunkX, chunkZ);
        int baseX = chunkX + 8; // Center of chunk
        int baseZ = chunkZ + 8;
        for (int i = 0; i < 200; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = 50 + rand.nextInt(205); // up to y=255

            if (!world.isAirBlock(x, y, z)) continue;
            Block above = world.getBlock(x, y + 1, z);
            if (above != null && above.getMaterial().isSolid()) {
                for (int i1 = 0; world.isAirBlock(x, y - i1, z); i1++) {
                    world.setBlock(x, y - i1, z, ExampleMod.acidBlock, 0, 2);
                }
            }
        }

        for (int i = 0; i < 50; i++) {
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
                                        world.setBlock(bx, by, bz, ExampleMod.GreenLightCrystal, 0, 2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }



        chunk.setChunkModified();
    }

}
