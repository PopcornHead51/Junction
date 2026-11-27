package com.example.examplemod.block;

import java.util.Random;
import java.util.WeakHashMap;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockUnstablePortal extends Block {

    private Random rand = new Random();
    int destroyTimer = -1;

    // Track cooldown for players to prevent instant re-teleport

    public BlockUnstablePortal(int time) {
        super(Material.portal);
        this.setTime(time);
        this.setBlockName("unstablePortal");
        this.setBlockTextureName("minecraft:portal");
        this.setBlockBounds(0f, 0f, 0f, 1f, 1f, 1f);
        this.setLightLevel(1.0F);
        this.setHardness(0.5F);
        this.setTickRandomly(true);
    }

    public void setTime(int time) {
        this.destroyTimer = time;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {

        if (destroyTimer > 0) destroyTimer--;
        // Destroy this block if it's an "unstable temporary portal"
        // This is called because we scheduled it with scheduleBlockUpdate()
        if (world.getBlock(x, y, z) == this && destroyTimer ==0) {
            world.setBlockToAir(x, y, z);
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "mob.endermen.portal", 1.0F, 1.0F);
            // Optional: spawn particles on destruction
            for (int i = 0; i < 5; i++) {
                double px = x + rand.nextDouble();
                double py = y + rand.nextDouble();
                double pz = z + rand.nextDouble();
                world.spawnParticle("portal", px, py, pz, 0, 0.1, 0);
            }
        }
    }


    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null; // Non-solid
    }


    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, net.minecraft.entity.Entity entity) {
        if (world.isRemote || !(entity instanceof EntityPlayer)) return;

        EntityPlayer player = (EntityPlayer) entity;

        // Check cooldown
        if (player.timeUntilPortal != 0) return;

        // Teleport safely
        teleportPlayerSafely(world, player, x, y, z, 16);

        // Set cooldown (2 seconds)
        player.timeUntilPortal = 60;

        // Play teleport sound
        world.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);

        // Destroy this portal and connected ones
        destroyConnectedPortals(world, x, y, z);

        // Spawn temporary portal blocks near the player
        spawnTemporaryPortals(world, (int)player.posX, (int)player.posY, (int)player.posZ, 3);
    }

    // ---- Safe Teleport Methods ----
    private boolean isSafeTeleportSpot(World world, int x, int y, int z) {
        return world.isAirBlock(x, y, z) &&
                world.isAirBlock(x, y + 1, z) &&
                world.getBlock(x, y - 1, z).getMaterial().isSolid();
    }

    private void teleportPlayerSafely(World world, EntityPlayer player, int originX, int originY, int originZ, int range) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int newX = originX + rand.nextInt(range * 2) - range;
            int newY = MathHelper.clamp_int(originY + rand.nextInt(6) - 3, 1, world.getHeight() - 2);
            int newZ = originZ + rand.nextInt(range * 2) - range;

            // Find solid ground
            while (!world.getBlock(newX, newY - 1, newZ).getMaterial().isSolid() && newY > 1) newY--;

            // Move up until safe
            while (newY < world.getHeight() - 2 && !isSafeTeleportSpot(world, newX, newY, newZ)) newY++;

            if (isSafeTeleportSpot(world, newX, newY, newZ)) {
                player.setPositionAndUpdate(newX + 0.5, newY, newZ + 0.5);
                return;
            }
        }

        // Fallback: above origin if no safe spot found
        int safeY = originY + 1;
        while (!isSafeTeleportSpot(world, originX, safeY, originZ) && safeY < world.getHeight() - 2) safeY++;
        player.setPositionAndUpdate(originX + 0.5, safeY, originZ + 0.5);
    }

    // ---- Portal Destruction ----
    private void destroyConnectedPortals(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this) return;

        world.setBlockToAir(x, y, z);

        int[][] offsets = {
                {1, 0, 0}, {-1, 0, 0},
                {0, 1, 0}, {0, -1, 0},
                {0, 0, 1}, {0, 0, -1}
        };

        for (int[] off : offsets) {
            int nx = x + off[0];
            int ny = y + off[1];
            int nz = z + off[2];
            if (world.getBlock(nx, ny, nz) == this) {
                destroyConnectedPortals(world, nx, ny, nz);
            }
        }
    }

    // ---- Temporary Portal Spawning ----
    private void spawnTemporaryPortals(World world, int x, int y, int z, int count) {
        for (int i = 0; i < count; i++) {
            int px = x + rand.nextInt(5) - 2;
            int py = y + rand.nextInt(3) - 1;
            int pz = z + rand.nextInt(5) - 2;

            if (world.isAirBlock(px, py, pz)) {
                world.setBlock(px, py, pz, ExampleMod.timedPortal);

                // Schedule removal after 1-2 sec
                int delay = 0 ;
                this.destroyTimer = 100;

                world.scheduleBlockUpdate(px, py, pz, this, delay);
            }
        }
    }



    // ---- Particles ----
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        for (int i = 0; i < 3; i++) {
            double px = x + rand.nextDouble();
            double py = y + rand.nextDouble();
            double pz = z + rand.nextDouble();
            world.spawnParticle("portal", px, py, pz, 0, 0.1, 0);
        }
    }
}
