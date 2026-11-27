package com.example.examplemod.dimension.biome;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import java.util.Random;

public class WorldGenGlowstoneSpike360 {

    public boolean generate(World world, Random rand, int startX, int startY, int startZ) {
        // Ensure starting point is solid
        if (!world.getBlock(startX, startY, startZ).getMaterial().isSolid()) {
            return false;
        }

        // Pick a random growth direction (unit vector)
        double dirX = rand.nextDouble() * 2 - 1;
        double dirY = rand.nextDouble() * 2 - 1;
        double dirZ = rand.nextDouble() * 2 - 1;

        // Normalize direction vector
        double length = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        dirX /= length;
        dirY /= length;
        dirZ /= length;

        // Spike length
        int spikeLength = 5 + rand.nextInt(7); // 5–11 blocks
        int baseRadius = spikeLength / 4 + rand.nextInt(2);

        // Build spike
        for (int i = 0; i < spikeLength; i++) {
            double cx = startX + dirX * i;
            double cy = startY + dirY * i;
            double cz = startZ + dirZ * i;

            // Taper radius toward tip
            float radius = (1.0F - (float) i / (float) spikeLength) * baseRadius;
            int ir = MathHelper.ceiling_float_int(radius);

            for (int dx = -ir; dx <= ir; dx++) {
                for (int dy = -ir; dy <= ir; dy++) {
                    for (int dz = -ir; dz <= ir; dz++) {
                        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (dist <= radius) {
                            int bx = (int) Math.round(cx + dx);
                            int by = (int) Math.round(cy + dy);
                            int bz = (int) Math.round(cz + dz);

                            Block block = world.getBlock(bx, by, bz);
                            if (block.getMaterial().isReplaceable()) {
                                world.setBlock(bx, by, bz, Blocks.glowstone, 0, 2);
                                world.updateLightByType(EnumSkyBlock.Block, bx, by, bz);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}
