package com.example.examplemod.World;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import com.example.examplemod.entities.EntitySiren;

import java.util.Random;

public class WorldGenSirenIsland extends WorldGenerator {

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        // pick how high above the given (x,y,z) we start sculpting
        int up = rand.nextInt(4) + 1;
        int cx = x;
        int cy = y + up;
        int cz = z;

        int layer = 0;
        int sirens = 0;
        int sirensMax = 1 + rand.nextInt(3);

        // dig down until we hit solid ground
        while (cy >= 0 && !world.getBlock(cx, cy, cz).isOpaqueCube()) {
            layer++;
            float radius = getRadius(layer, up);
            // carve a ring of stone at this Y-level
            for (float i = 0; i < radius; i += 0.5F) {
                // go around the circle
                for (float theta = 0; theta < 2 * Math.PI * i + rand.nextInt(2); theta += 0.5F) {
                    int sx = (int) Math.floor(cx + Math.sin(theta) * i + rand.nextInt(2));
                    int sy = cy;
                    int sz = (int) Math.floor(cz + Math.cos(theta) * i + rand.nextInt(2));

                    // place stone/gravel/cobble/etc
                    BlockMeta stone = getRandomStone(rand);
                    world.setBlock(sx, sy, sz, stone.block, stone.meta, 3);

                    // try to spawn a siren on top
                    if (sirens < sirensMax && rand.nextInt(3) == 0) {
                        int ux = sx;
                        int uy = sy + 1;
                        int uz = sz;
                        // check a 2×2 flat area (this and +x, +z, +x+z)
                        if (world.isAirBlock(ux, uy,z) &&
                                world.isAirBlock(ux + 1, uy,z) &&
                                world.isAirBlock(ux, uy + 1,z) &&  // note: original checked north/east; adjust as desired
                                world.isAirBlock(ux + 1, uy + 1,z))
                        {
                            sirens++;
                            spawnSiren(world, rand, ux, uy, uz);
                        }
                    }
                }
            }
            cy--;
        }

        // final “cap” of stone filling down
        layer++;
        float finalRadius = getRadius(layer, up);
        for (float i = 0; i < finalRadius; i += 0.5F) {
            for (float theta = 0; theta < 2 * Math.PI * i + rand.nextInt(2); theta += 0.5F) {
                int sx = (int) Math.floor(cx + Math.sin(theta) * i + rand.nextInt(2));
                int sy = cy;
                int sz = (int) Math.floor(cz + Math.cos(theta) * i + rand.nextInt(2));
                // fill downward until we hit solid
                while (sy >= 0 && !world.getBlock(sx, sy, sz).isOpaqueCube()) {
                    BlockMeta stone = getRandomStone(rand);
                    world.setBlock(sx, sy, sz, stone.block, stone.meta, 3);
                    sy--;
                }
            }
        }

        return true;
    }

    /** replicates your radius logic */
    private int getRadius(int layer, int up) {
        return layer > up ? (layer / 4) + up : layer;
    }

    /** helper to pick a Block+meta tuple */
    private static class BlockMeta {
        final Block block;
        final int meta;
        BlockMeta(Block b, int m) { block = b; meta = m; }
    }

    /** pick stone/gravel/cobble/etc, returns block+meta */
    private BlockMeta getRandomStone(Random rand) {
        int chance = rand.nextInt(100);
        if (chance > 90) {
            return new BlockMeta(Blocks.mossy_cobblestone, 0);
        } else if (chance > 70) {
            return new BlockMeta(Blocks.gravel, 0);
        } else if (chance > 45) {
            return new BlockMeta(Blocks.cobblestone, 0);
        } else {
            return new BlockMeta(Blocks.stone, 0);
        }
    }

    /** spawn exactly as before, but on 1.7.10 API */
    private void spawnSiren(World world, Random rand, int x, int y, int z) {
        EntitySiren siren = new EntitySiren(world);
        siren.setSinging(true);
        siren.setHairColor(rand.nextInt(2));
        siren.setSingingPose(rand.nextInt(2));
        siren.setPositionAndRotation(
                x + 0.5D, y + 1.0D, z + 0.5D,
                rand.nextFloat() * 360F,
                0F
        );
        if (!world.isRemote) {
            world.spawnEntityInWorld(siren);
        }
    }
}
