package com.example.examplemod.World;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

public class StructureBedrockVentUpsideDown {

    Block portal;

    public void generate(World world, Random rand, int x, int y, int z, Block portal) {

        this.portal = portal;

        int height = 6 + rand.nextInt(3); // Height: 6–8
        double baseRadius = 5.0;

        for (int dy = 0; dy < height - 1; dy++) {
            double radiusAtY = baseRadius * (1.0 - dy / (double) height);
            int r = (int) Math.ceil(radiusAtY);
            if (dy == 0 || dy == 1) {
            //    System.out.println("Placing TeleporterOverworld at: " + x + " " + y + " " + z);
                world.setBlock(x, y, z, this.portal);
            }
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    int worldX = x + dx;
                    int worldY = y - dy; // Flip Y direction
                    int worldZ = z + dz;

                    boolean isShell = dist <= radiusAtY + 0.5 && dist >= 1.0;
                    boolean isInside = dist < radiusAtY - 1.0;
                    boolean isCenter = dx == 0 && dz == 0;

                    if (isShell) {
                        world.setBlock(worldX, worldY, worldZ, Blocks.bedrock);
                    } else if (isInside && isCenter) {
                        if (dy == 0 || dy == 1) {
                            world.setBlock(worldX, worldY, worldZ, this.portal);
                        } else {
                            world.setBlock(worldX, worldY, worldZ,Blocks.air);
                        }
                    }
                }
            }
        }

        // === Create spherical sector-shaped air cavity below ===
        int cavityRadius = 12;
        float verticalAngleLimit = (float) Math.PI / 3; // 60 degrees
        int centerX = x;
        int centerY = y - height; // Just below the structure
        int centerZ = z;

        int lowestAirY = -1; // Track lowest Y in center air column

        for (int dx = -cavityRadius; dx <= cavityRadius; dx++) {
            for (int dy = 0; dy <= cavityRadius; dy++) { // Only below
                for (int dz = -cavityRadius; dz <= cavityRadius; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > cavityRadius) continue;

                    double angle = Math.acos(dy / dist); // angle from Y-axis
                    if (angle <= verticalAngleLimit) {
                        int worldX = centerX + dx;
                        int worldY = centerY - dy + 4; // Slight Y offset
                        int worldZ = centerZ + dz;

                        if (world.getBlock(worldX, worldY, worldZ) != Blocks.bedrock
                                && !world.isAirBlock(worldX, worldY, worldZ)) {
                            world.setBlockToAir(worldX, worldY, worldZ);
                        }

                        // Track lowest air Y for the center column
                        if (dx == 0 && dz == 0 && world.isAirBlock(worldX, worldY, worldZ)) {
                            if (lowestAirY == -1 || worldY < lowestAirY) {
                                lowestAirY = worldY;
                            }
                        }
                    }
                }
            }
        }

        // === Place water source in cross shape at bottom of central air cavity ===
        if (lowestAirY != -1) {
            int[][] offsets = {
                    {0, 0},   // center
                    {1, 0},   // east
                    {-1, 0},  // west
                    {0, 1},   // south
                    {0, -1}   // north
            };

            for (int[] offset : offsets) {
                int wx = x + offset[0];
                int wz = z + offset[1];

                world.setBlock(wx, lowestAirY, wz, Blocks.water);

                // === Build cobblestone column under water source ===
                int belowY = lowestAirY - 1;
                while (belowY > 1 && world.isAirBlock(wx, belowY, wz)) {
                    world.setBlock(wx, belowY, wz, Blocks.cobblestone);
                    belowY--;
                }
            }
        }
    }
}