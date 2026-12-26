package com.example.examplemod.dimension;

import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;

import java.util.Arrays;
import java.util.Random;

/**
 * Shapes the underside of the Abyss (dimension 43) as if huge worms had crawled along it: rounded grooves that
 * cross each other and leave blunt ridges and hanging lobes in between.
 */
public class MapGenAbyssUnderside extends MapGenBase {

    // ── Tuning ────────────────────────────────────────────────────────────

    /** Average number of worms per chunk. Fewer leaves more hanging rock between the grooves. */
    private static final double WORMS_PER_CHUNK = 0.55D;
    /** Radius of a worm in blocks: smallest, and how much can be added. */
    private static final double RADIUS = 8.0D, EXTRA_RADIUS = 4.0D;
    /** Height at which worms crawl. Higher cuts deeper into the rock. */
    private static final double CRAWL_Y = 206.0D, CRAWL_RANGE = 3.5D;

    /** The rock must reach down to here before this runs. Nothing is left below it. */
    public static final int ROCK_BOTTOM = 196;

    /** Spacing of the large shallow bowls that round off whatever the worms miss. */
    private static final int BOWL_GRID = 12;

    /** Lowest height that is still rock, per column of the chunk being generated. */
    private final double[] surface = new double[256];

    public MapGenAbyssUnderside() {
        this.range = 5; // Worms reach at most 64 blocks plus their radius.
    }

    @Override
    public void func_151539_a(IChunkProvider provider, World world, int chunkX, int chunkZ, Block[] blocks) {
        Arrays.fill(this.surface, ROCK_BOTTOM);
        bowls(world.getSeed(), chunkX, chunkZ);
        super.func_151539_a(provider, world, chunkX, chunkZ, blocks);
        for (int column = 0; column < 256; column++) {
            for (int y = 0; y + 0.5D < this.surface[column]; y++) blocks[column * 256 + y] = null;
        }
    }

    private void bowls(long seed, int chunkX, int chunkZ) {
        int reach = 20;
        int minX = floorDiv(chunkX * 16 - reach), maxX = floorDiv(chunkX * 16 + 15 + reach);
        int minZ = floorDiv(chunkZ * 16 - reach), maxZ = floorDiv(chunkZ * 16 + 15 + reach);
        for (int gx = minX; gx <= maxX; gx++) {
            for (int gz = minZ; gz <= maxZ; gz++) {
                Random random = new Random(seed ^ gx * 341873128712L ^ gz * 132897987541L);
                random.nextInt(); // The first value is very similar for neighbouring seeds.
                double x = (gx + 0.25D + random.nextDouble() * 0.5D) * BOWL_GRID;
                double z = (gz + 0.25D + random.nextDouble() * 0.5D) * BOWL_GRID;
                press(chunkX, chunkZ, x, 194.5D + random.nextDouble() * 3.0D, z, 13.0D + random.nextDouble() * 2.5D);
            }
        }
    }

    private static int floorDiv(int block) {
        return MathHelper.floor_double((double) block / BOWL_GRID);
    }

    @Override
    protected void func_151538_a(World world, int fromX, int fromZ, int chunkX, int chunkZ, Block[] blocks) {
        double roll = this.rand.nextDouble() * WORMS_PER_CHUNK * 2.0D;
        int worms = (int) roll + (this.rand.nextDouble() < roll - (int) roll ? 1 : 0);
        for (; worms > 0; worms--) {
            worm(this.rand.nextLong(), chunkX, chunkZ,
                    fromX * 16 + this.rand.nextInt(16), fromZ * 16 + this.rand.nextInt(16));
        }
    }

    /** Every chunk in reach replays the whole worm, so nothing here may depend on the chunk being generated. */
    private void worm(long seed, int chunkX, int chunkZ, double x, double z) {
        Random random = new Random(seed);
        double size = RADIUS + random.nextDouble() * EXTRA_RADIUS;
        double level = CRAWL_Y + (random.nextDouble() * 2.0D - 1.0D) * CRAWL_RANGE;
        double yaw = random.nextDouble() * Math.PI * 2.0D, turn = 0.0D;
        double phase = random.nextDouble() * Math.PI * 2.0D;
        int steps = 18 + random.nextInt(15);
        for (int step = 0; step <= steps; step++) {
            // Body segments: a gentle swelling every dozen blocks or so, plus a little unevenness.
            double radius = size + Math.sin(phase + step * 1.1D) * 0.9D + (random.nextDouble() - 0.5D) * 0.8D;
            double y = level + Math.sin(phase + step * 0.33D) * 1.5D;
            // Rise out of the void at one end and sink back at the other, so that grooves fade out.
            double end = Math.min(step, steps - step);
            if (end < 4) y -= (4 - end) * 1.6D;
            press(chunkX, chunkZ, x, y, z, radius);

            turn = turn * 0.7D + (random.nextDouble() - random.nextDouble()) * 0.22D;
            yaw += turn;
            x += Math.cos(yaw) * 2.0D;
            z += Math.sin(yaw) * 2.0D;
        }
    }

    /** Push a sphere up into the rock from below. */
    private void press(int chunkX, int chunkZ, double x, double y, double z, double radius) {
        x -= chunkX * 16;
        z -= chunkZ * 16;
        int minX = Math.max(0, MathHelper.floor_double(x - radius)), maxX = Math.min(15, MathHelper.floor_double(x + radius));
        int minZ = Math.max(0, MathHelper.floor_double(z - radius)), maxZ = Math.min(15, MathHelper.floor_double(z + radius));
        for (int bx = minX; bx <= maxX; bx++) {
            double dx = bx + 0.5D - x;
            for (int bz = minZ; bz <= maxZ; bz++) {
                double dz = bz + 0.5D - z;
                double rise = radius * radius - dx * dx - dz * dz;
                if (rise <= 0.0D) continue;
                double top = y + Math.sqrt(rise);
                if (top > this.surface[bx * 16 + bz]) this.surface[bx * 16 + bz] = top;
            }
        }
    }
}
