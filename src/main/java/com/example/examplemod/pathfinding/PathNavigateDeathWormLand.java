package com.example.examplemod.pathfinding;

import com.example.examplemod.entities.EntityDeathWorm;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class PathNavigateDeathWormLand extends PathNavigate {

    private final EntityDeathWorm worm;

    public PathNavigateDeathWormLand(EntityDeathWorm worm, World world) {
        super(worm, world);
        this.worm = worm;
    }

    @Override
    public PathEntity getPathToEntityLiving(Entity target) {
        if (!customCanNavigate()) {
            return null;
        }
        return super.getPathToEntityLiving(target);
    }

    @Override
    public PathEntity getPathToXYZ(double x, double y, double z) {
        if (!customCanNavigate()) {
            return null;
        }

        int i = MathHelper.floor_double(x);
        int j = MathHelper.floor_double(y);
        int k = MathHelper.floor_double(z);

        // Custom logic: allow pathfinding into air blocks above solid ground
        while (j > 0 && worm.worldObj.getBlock(i, j - 1, k).getMaterial() == Material.air) {
            --j;
        }

        return super.getPathToXYZ(i, j, k);
    }

    private boolean customCanNavigate() {
        return worm.onGround || worm.isInSand() || worm.ridingEntity != null;
    }

    // Optional: replicate getPathableYPos logic with sand logic
    public int getAdjustedPathableY() {
        if (worm.isInSand()) {
            int y = (int) worm.boundingBox.minY;
            int tries = 0;
            while (tries++ < 16 && worm.worldObj.getBlock(
                    MathHelper.floor_double(worm.posX),
                    y,
                    MathHelper.floor_double(worm.posZ)).getMaterial() == Material.sand) {
                y++;
            }
            return y;
        } else {
            return (int) (worm.boundingBox.minY + 0.5D);
        }
    }
}
