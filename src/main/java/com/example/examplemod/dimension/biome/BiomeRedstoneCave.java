package com.example.examplemod.dimension.biome;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.Loader;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenTallGrass;

import java.util.*;

public class BiomeRedstoneCave extends BiomeGenBase {

    public BiomeRedstoneCave(int id) {
        super(id);

        this.setBiomeName("Redstone Cavern");
        this.enableRain = false;
        this.setHeight(new Height(4.0F, 0.0F));  // tall cave

        this.topBlock = Blocks.stone;
        this.fillerBlock = Blocks.stone;

        this.waterColorMultiplier = 0x33cc66;
        this.spawnableCreatureList.clear();
        this.spawnableMonsterList.clear();

    }

    @Override
    public int getBiomeGrassColor(int x, int y, int z) {
        return 0x4CAF50; // lush green
    }
    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        int baseX = chunkX+8;
        int baseZ=chunkZ+8;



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
                                            world.setBlock(bx, by, bz, Blocks.redstone_block, 0, 2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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
