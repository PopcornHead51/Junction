package com.example.examplemod.dimension.biome;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.Loader;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.*;

public class BiomeCrystal extends BiomeGenBase {

    public BiomeCrystal(int id) {
        super(id);

        this.setBiomeName("Crystal Cavern");
        this.enableRain = false;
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
    public int getBiomeGrassColor(int x, int y, int z) {
        return 0x4CAF50; // lush green
    }
    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        int baseX = chunkX + 8;
        int baseZ = chunkZ + 8;

        int crystalTypes = 5;
        Block crystal = Blocks.stone;

        if (ExampleMod.Amethyst!=null) {
            crystalTypes++;
        }

//        if (Loader.isModLoaded("BiomesOPlenty")){
//            crystalTypes = crystalTypes + 6;
//        }

        if (ExampleMod.Echo!=null && ExampleMod.Copartz!=null&&ExampleMod.Tsasvorokite!=null&&ExampleMod.Larimar!=null){
            crystalTypes = crystalTypes+4;
        }


        // ==========================
        // 2. Existing spike generation
        // ==========================
        for (int i = 0; i < 100; i++) {
            int x = baseX + rand.nextInt(16);
            int z = baseZ + rand.nextInt(16);
            int y = 10 + rand.nextInt(245);

            switch(rand.nextInt(crystalTypes)) {
                case 0: crystal = ExampleMod.RedLightCrystal; break;
                case 1: crystal = ExampleMod.BlueLightCrystal; break;
                case 2: crystal = ExampleMod.PurpleLightCrystal; break;
                case 3: crystal = ExampleMod.YellowLightCrystal; break;
                case 4: crystal = ExampleMod.GreenLightCrystal; break;
                case 5: crystal = ExampleMod.Amethyst; break;
                case 6: crystal = ExampleMod.Copartz; break;
                case 7: crystal = ExampleMod.Larimar; break;
                case 8: crystal = ExampleMod.Tsasvorokite; break;
                case 9: crystal = ExampleMod.Echo; break;
            }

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
                                        world.setBlock(bx, by, bz, crystal, 0, 2);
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


    @Override
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x66BB6A; // slightly lighter green
    }

    @Override
    public int getSkyColorByTemp(float temperature) {
        return 0x226644; // darker jungle-toned green
    }
}
