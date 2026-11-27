// StructurePitTower.java
package com.example.examplemod.World;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StructurePitTower {

    private static final int BUILD_LIMIT  = 255;
    private static final int SURFACE_Y    = 64;
    private static final int TOWER_HALF   = 4;
    private static final int STAIR_DIST   = TOWER_HALF + 1;
    private static final int META_NORMAL  = 0;
    private static final int META_CRACKED = 2;

    // Footprint is +-STAIR_DIST (5) around cx/cz, and cx/cz are the +8 centre of
    // the anchor chunk, so local coordinates run 3..13 -- the whole structure
    // lives in a single chunk. That is what makes the direct-storage path below
    // safe, and it also means no cascading worldgen. If TOWER_HALF is ever
    // raised past 7 the writer falls back to world.setBlock automatically, but
    // past that point the cascade problem returns.

    public void build(World world, Random rand, int cx, int cz) {
        int towerTop     = BUILD_LIMIT - 2;
        int staircaseTop = towerTop + 1;

        // Resolve the target chunk once. During population this chunk is already
        // loaded, so this does not trigger generation.
        Chunk chunk = world.getChunkFromBlockCoords(cx, cz);

        // ── 1. Solid weathered tower body ─────────────────────────────────────
        for (int y = SURFACE_Y; y <= towerTop; y++) {
            for (int dx = -TOWER_HALF; dx <= TOWER_HALF; dx++) {
                for (int dz = -TOWER_HALF; dz <= TOWER_HALF; dz++) {
                    setWeatheredBlock(world, chunk, cx + dx, y, cz + dz, rand);
                }
            }
        }

        // ── 2. Interior weathering: scattered upside-down stair blocks (~3%) ──
        for (int y = SURFACE_Y + 1; y < towerTop; y++) {
            for (int dx = -TOWER_HALF; dx <= TOWER_HALF; dx++) {
                for (int dz = -TOWER_HALF; dz <= TOWER_HALF; dz++) {
                    if (rand.nextInt(100) < 3) {
                        int meta = rand.nextInt(4) | 4;
                        set(world, chunk, cx + dx, y, cz + dz,
                                Blocks.stone_brick_stairs, meta);
                    }
                }
            }
        }

        // ── 3. Spiral staircase with corners ──────────────────────────────────
        int stepsPerSide = 2 * TOWER_HALF;
        List<int[]> rev  = new ArrayList<int[]>();

        for (int i = 0; i < stepsPerSide; i++)
            rev.add(new int[]{ -TOWER_HALF + i,  STAIR_DIST, 0 });
        rev.add(new int[]{  TOWER_HALF,  STAIR_DIST, 3 });

        for (int i = 0; i < stepsPerSide; i++)
            rev.add(new int[]{  STAIR_DIST,  TOWER_HALF - i, 3 });
        rev.add(new int[]{  STAIR_DIST, -TOWER_HALF, 1 });

        for (int i = 0; i < stepsPerSide; i++)
            rev.add(new int[]{  TOWER_HALF - i, -STAIR_DIST, 1 });
        rev.add(new int[]{ -TOWER_HALF, -STAIR_DIST, 2 });

        for (int i = 0; i < stepsPerSide; i++)
            rev.add(new int[]{ -STAIR_DIST, -TOWER_HALF + i, 2 });
        rev.add(new int[]{ -STAIR_DIST,  TOWER_HALF, 0 });

        int revSize     = rev.size();
        int totalHeight = staircaseTop - SURFACE_Y;

        for (int relY = 0; relY <= totalHeight; relY++) {
            int   y    = SURFACE_Y + relY;
            int[] step = rev.get(relY % revSize);
            int   dx   = step[0], dz = step[1], meta = step[2];

            if (rand.nextInt(100) < 5) continue;

            set(world, chunk, cx + dx, y, cz + dz, pickStairBlock(rand), meta);

            int backDX = (Math.abs(dx) == STAIR_DIST) ? (dx > 0 ? TOWER_HALF : -TOWER_HALF) : dx;
            int backDZ = (Math.abs(dz) == STAIR_DIST) ? (dz > 0 ? TOWER_HALF : -TOWER_HALF) : dz;
            setWeatheredBlock(world, chunk, cx + backDX, y, cz + backDZ, rand);
        }

        // ── 4. Pool cap ────────────────────────────────────────────────────────
        for (int dx = -TOWER_HALF; dx <= TOWER_HALF; dx++) {
            for (int dz = -TOWER_HALF; dz <= TOWER_HALF; dz++) {
                set(world, chunk, cx + dx, towerTop, cz + dz, Blocks.stonebrick, META_NORMAL);
            }
        }

        // ── 5. Pool lip ────────────────────────────────────────────────────────
        for (int dx = -TOWER_HALF; dx <= TOWER_HALF; dx++) {
            for (int dz = -TOWER_HALF; dz <= TOWER_HALF; dz++) {
                if (Math.abs(dx) == TOWER_HALF || Math.abs(dz) == TOWER_HALF) {
                    set(world, chunk, cx + dx, towerTop + 1, cz + dz, Blocks.stonebrick, META_NORMAL);
                    set(world, chunk, cx + dx, towerTop + 2, cz + dz, Blocks.stonebrick, META_NORMAL);
                }
            }
        }

        // ── 6. Water pool ──────────────────────────────────────────────────────
        // Blocks.water is the static variant, and writing it straight into
        // storage schedules no liquid tick, so the pool stays put.
        for (int dx = -(TOWER_HALF - 1); dx <= (TOWER_HALF - 1); dx++) {
            for (int dz = -(TOWER_HALF - 1); dz <= (TOWER_HALF - 1); dz++) {
                set(world, chunk, cx + dx, towerTop + 1, cz + dz, Blocks.water, 0);
            }
        }

        // ── 7. Notch upper lip ─────────────────────────────────────────────────
        for (int i = -1; i <= 1; i++) {
            set(world, chunk, cx + i,          towerTop + 2, cz + TOWER_HALF, Blocks.air, 0);
            set(world, chunk, cx + i,          towerTop + 2, cz - TOWER_HALF, Blocks.air, 0);
            set(world, chunk, cx + TOWER_HALF, towerTop + 2, cz + i,          Blocks.air, 0);
            set(world, chunk, cx - TOWER_HALF, towerTop + 2, cz + i,          Blocks.air, 0);
        }

        // ── 8. Relight once, instead of ~16,000 times ─────────────────────────
        chunk.generateSkylightMap();
        chunk.isModified = true;
    }

    private void setWeatheredBlock(World world, Chunk chunk, int x, int y, int z, Random rand) {
        int r = rand.nextInt(100);
        if      (r < 70) set(world, chunk, x, y, z, Blocks.stonebrick,  META_NORMAL);
        else if (r < 90) set(world, chunk, x, y, z, Blocks.stonebrick,  META_CRACKED);
        else             set(world, chunk, x, y, z, Blocks.cobblestone, 0);
    }

    private Block pickStairBlock(Random rand) {
        return (rand.nextInt(100) < 30) ? Blocks.stone_stairs : Blocks.stone_brick_stairs;
    }

    /**
     * Worldgen-only block writer.
     *
     * world.setBlock routes through Chunk.func_150807_a, which updates the
     * heightmap and calls relightBlock -> updateSkylightNeighborHeight ->
     * checkLightFor on four neighbouring columns. Building a solid column
     * bottom-up raises the heightmap on every single write, so that lighting
     * work runs ~16,000 times and dominates the cost of generating the tower.
     *
     * Writing into ExtendedBlockStorage skips all of it; build() calls
     * generateSkylightMap once at the end to fix up lighting in a single pass.
     *
     * Only valid during chunk population: no client block updates are sent, and
     * no neighbour notifications fire. Do not reuse this at runtime.
     */
    private void set(World world, Chunk chunk, int x, int y, int z, Block block, int meta) {
        if (y < 0 || y >= 256) return;

        // Safety net if the footprint is ever widened past the chunk.
        if ((x >> 4) != chunk.xPosition || (z >> 4) != chunk.zPosition) {
            world.setBlock(x, y, z, block, meta, 2);
            return;
        }

        ExtendedBlockStorage[] storage = chunk.getBlockStorageArray();
        ExtendedBlockStorage section = storage[y >> 4];

        if (section == null) {
            if (block == Blocks.air) return;
            section = new ExtendedBlockStorage((y >> 4) << 4, !world.provider.hasNoSky);
            storage[y >> 4] = section;
        }

        int lx = x & 15, ly = y & 15, lz = z & 15;

        // func_150818_a is the 1.7.10 stable-mapping name; some MCP versions
        // expose it as setBlockByExtId.
        section.func_150818_a(lx, ly, lz, block);
        section.setExtBlockMetadata(lx, ly, lz, meta);
    }
}