package com.example.examplemod.pathfinding;

import com.example.examplemod.entities.EntityDeathWorm;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class PathNavigateDeathWormSand extends PathNavigate {
    private final EntityDeathWorm worm;
    private final EntityLiving entity;
    private Vec3 lastPos = Vec3.createVectorHelper(0, 0, 0);
    private int lastStuckCheck = 0;
    private double localSpeed = 1.0D;


    public PathNavigateDeathWormSand(EntityDeathWorm deathworm, World world) {
        super(deathworm, world);
        this.worm = deathworm;
        this.entity = deathworm;
    }

    @Override
    public void setSpeed(double speed) {
        super.setSpeed(speed);  // updates the internal private speed
        this.localSpeed = speed;
    }

    private boolean canNavigate() {
        return worm.isInSand();
    }

    private Vec3 getEntityPosition() {
        return Vec3.createVectorHelper(entity.posX, entity.posY + 0.5D, entity.posZ);
    }

    @Override
    public PathEntity getPathToEntityLiving(Entity target) {
        if (!canNavigate()) return null;
        return super.getPathToEntityLiving(target);
    }

    @Override
    public PathEntity getPathToXYZ(double x, double y, double z) {
        if (!canNavigate()) return null;
        return super.getPathToXYZ(x, y, z);
    }

    @Override
    public void onUpdateNavigation() {
        if (!this.noPath()) {
            if (canNavigate()) {
                pathFollow();
            }

            if (!this.noPath()) {
                Vec3 vec3 = this.getPath().getPosition(entity);
                if (vec3 != null) {
                    entity.getMoveHelper().setMoveTo(vec3.xCoord, vec3.yCoord, vec3.zCoord, this.localSpeed);
                }
            }
        }
    }

    private void pathFollow() {
        PathEntity path = this.getPath();
        if (path == null || path.isFinished()) return;

        Vec3 entityPos = getEntityPosition();
        float f = 0.65F;

        Vec3 nextPos = path.getVectorFromIndex(entity, path.getCurrentPathIndex());
        if (entityPos.squareDistanceTo(nextPos) < f * f) {
            path.incrementPathIndex();
        }

        int maxCheck = Math.min(path.getCurrentPathIndex() + 6, path.getCurrentPathLength() - 1);
        for (int i = maxCheck; i > path.getCurrentPathIndex(); i--) {
            Vec3 altPos = path.getVectorFromIndex(entity, i);
            if (altPos.squareDistanceTo(entityPos) <= 36.0D && isDirectPathBetweenPoints(entityPos, altPos)) {
                path.setCurrentPathIndex(i);
                break;
            }
        }

        checkForStuck(entityPos);
    }

    private void checkForStuck(Vec3 currentPos) {
        int tick = entity.ticksExisted;
        if (tick - lastStuckCheck > 100) {
            if (currentPos.squareDistanceTo(lastPos) < 2.25D) {
                this.clearPathEntity();
            }
            lastStuckCheck = tick;
            lastPos = currentPos;
        }
    }

    private boolean isDirectPathBetweenPoints(Vec3 start, Vec3 end) {
        MovingObjectPosition hit = worm.worldObj.rayTraceBlocks(
                start, Vec3.createVectorHelper(end.xCoord, end.yCoord + 0.5D, end.zCoord)
        );

        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            int x = hit.blockX;
            int y = hit.blockY;
            int z = hit.blockZ;
            return worm.worldObj.getBlock(x, y, z).getMaterial() == Material.sand;
        }

        return false;
    }

    public boolean canEntityStandOnPos(int x, int y, int z) {
        return worm.worldObj.isBlockNormalCubeDefault(x, y, z, true);
    }
}
