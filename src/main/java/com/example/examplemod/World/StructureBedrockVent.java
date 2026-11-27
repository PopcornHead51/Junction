package com.example.examplemod.World;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;


public class StructureBedrockVent {

    Block portal;
    Block breakBlockk;

    public void generate(World world, Random rand, int x, int y, int z, Block portal, Block breakBlock) {

        this.breakBlockk = breakBlock;
        this.portal = portal;

        int height = 6 + rand.nextInt(3); // Height: 6–8
        double baseRadius = 5.0;

        for (int dy = 0; dy < height - 1; dy++) {
            double radiusAtY = baseRadius * (1.0 - dy / (double) height);
            int r = (int) Math.ceil(radiusAtY);
        //    System.out.println("Placing TeleporterVoid at: " + x + " " + y + " " + z);


            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    int worldX = x + dx;
                    int worldY = y + dy;
                    int worldZ = z + dz;

                    boolean isShell = dist <= radiusAtY + 0.5 && dist >=  1.0;
                    boolean isInside = dist < radiusAtY - 1.0;
                    boolean isCenter = dx == 0 && dz == 0;

                    if (isShell) {
                        world.setBlock(worldX, worldY, worldZ, Blocks.bedrock);
                    } else if (isInside && isCenter) {
                        if (dy == 0 || dy == 1) {
                            world.setBlock(worldX, worldY, worldZ, this.portal);
                            // base layer = portal
                        } else if (isCenter) {
                            // leave air in the center column (except top layer)
                            world.setBlockToAir(worldX, worldY, worldZ);
                        } else {
                            world.setBlock(worldX, worldY, worldZ, Blocks.bedrock);
                        }
                    }
                }
            }
        }

        // Top crumbling bedrock cap
        int topY = y + height - 1;
        double radiusAtTop = baseRadius * (1.0 - (height - 1) / (double) height);
        int rTop = (int) Math.ceil(radiusAtTop);

        for (int dx = -rTop; dx <= rTop; dx++) {
            for (int dz = -rTop; dz <= rTop; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                int worldX = x + dx;
                int worldZ = z + dz;

                if (dist <= radiusAtTop + 0.5) {
                    world.setBlock(worldX, topY, worldZ, this.breakBlockk);
                }
            }
        }
        // === Create spherical sector-shaped air cavity above ===
        int cavityRadius = 12;
        float verticalAngleLimit = (float) Math.PI / 3; // 60 degrees
        int centerX = x;
        int centerY = y + height; // Just above the structure
        int centerZ = z;

        for (int dx = -cavityRadius; dx <= cavityRadius; dx++) {
            for (int dy = 0; dy <= cavityRadius; dy++) { // Only above
                for (int dz = -cavityRadius; dz <= cavityRadius; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > cavityRadius) continue;

                    double angle = Math.acos(dy / dist); // angle from Y-axis
                    if (angle <= verticalAngleLimit) {
                        int worldX = centerX + dx;
                        int worldY = centerY + dy -4;
                        int worldZ = centerZ + dz;

                        if (world.getBlock(worldX, worldY, worldZ) != this.breakBlockk && world.getBlock(worldX, worldY, worldZ) != Blocks.bedrock && !world.isAirBlock(worldX, worldY, worldZ)) {
                            world.setBlockToAir(worldX, worldY, worldZ);
                        }
                    }
                }
            }
        }

    }
}
