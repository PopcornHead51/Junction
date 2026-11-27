package com.example.examplemod.entities.ai;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import java.util.Comparator;

public class AquaticAIFindWaterTarget extends EntityAIBase {
    protected Sorter fleePosSorter;
    private final EntityCreature mob;
    private final int range;

    public AquaticAIFindWaterTarget(EntityCreature mob, int range, boolean avoidAttacker) {
        this.mob = mob;
        this.range = range;
        this.setMutexBits(1);
        this.fleePosSorter = new Sorter(mob);
    }

    @Override
    public boolean shouldExecute() {
        // In 1.7.10, isBeingRidden() doesn't exist; we check riddenByEntity.
        if (!this.mob.isInWater() || this.mob.isRiding() || this.mob.riddenByEntity != null) {
            return false;
        }
        PathNavigate navigator = this.mob.getNavigator();
        // getPath() now returns a PathEntity.
        PathEntity path = navigator.getPath();
        PathPoint finalPoint = null;
        if (path != null && path.getCurrentPathLength() > 0) {
            finalPoint = path.getPathPointFromIndex(path.getCurrentPathLength() - 1);
        }

        // The original code compares squared distances (9 == 3*3)
        if (this.mob.getRNG().nextFloat() < 0.15F ||
                (finalPoint != null && this.mob.getDistanceSq(finalPoint.xCoord, finalPoint.yCoord, finalPoint.zCoord) < 9)) {

            if (finalPoint != null ||
                    (!navigator.noPath() && !isDirectPathBetweenPoints(this.mob, getEntityVec3(this.mob),
                            Vec3.createVectorHelper(finalPoint.xCoord, finalPoint.yCoord, finalPoint.zCoord)))) {
                navigator.clearPathEntity();
            }
            if (navigator.noPath()) {
                ChunkCoordinates coords = this.findWaterTarget();
                if (coords != null) {
                    navigator.tryMoveToXYZ(coords.posX, coords.posY, coords.posZ, 1.0D);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean continueExecuting() {
        return false;
    }

    public ChunkCoordinates findWaterTarget() {
        // Starting coordinate based on the mob's current position.
        ChunkCoordinates coords = new ChunkCoordinates((int)this.mob.posX, (int)this.mob.boundingBox.minY, (int)this.mob.posZ);
        if (this.mob.getAttackTarget() == null || this.mob.getAttackTarget().isDead) {
            for (int i = 0; i < 10; i++) {
                int randX = coords.posX + this.mob.getRNG().nextInt(this.range * 2) - this.range;
                int randY = coords.posY + this.mob.getRNG().nextInt(6) - 3;
                int randZ = coords.posZ + this.mob.getRNG().nextInt(this.range * 2) - this.range;
                // Check if the block is water.
                if (this.mob.worldObj.getBlock(randX, randY, randZ).getMaterial() == Material.water) {
                    return new ChunkCoordinates(randX, randY, randZ);
                }
            }
        } else {
            // If there is an attack target, head toward its location.
            return new ChunkCoordinates((int)this.mob.getAttackTarget().posX, (int)this.mob.getAttackTarget().posY, (int)this.mob.getAttackTarget().posZ);
        }
        return null;
    }

    public boolean isDirectPathBetweenPoints(Entity entity, Vec3 startVec, Vec3 endVec) {
        World world = entity.worldObj;
        // Ray trace blocks using the factory method for Vec3 creation.
        MovingObjectPosition mop = world.rayTraceBlocks(startVec,
                Vec3.createVectorHelper(endVec.xCoord, endVec.yCoord + entity.height * 0.5D, endVec.zCoord), false);
        return (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK);
    }

    // Helper: Convert entity's position to a Vec3.
    private Vec3 getEntityVec3(Entity entity) {
        return Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
    }

    public class Sorter implements Comparator<ChunkCoordinates> {
        private ChunkCoordinates pos;

        public Sorter(Entity theEntityIn) {
            this.pos = new ChunkCoordinates((int)theEntityIn.posX, (int)theEntityIn.posY, (int)theEntityIn.posZ);
        }

        @Override
        public int compare(ChunkCoordinates cc1, ChunkCoordinates cc2) {
            // Update current position.
            this.pos = new ChunkCoordinates((int)AquaticAIFindWaterTarget.this.mob.posX, (int)AquaticAIFindWaterTarget.this.mob.posY, (int)AquaticAIFindWaterTarget.this.mob.posZ);
            double d0 = distanceSq(this.pos, cc1);
            double d1 = distanceSq(this.pos, cc2);
            return Double.compare(d1, d0);
        }

        private double distanceSq(ChunkCoordinates a, ChunkCoordinates b) {
            double dx = a.posX - b.posX;
            double dy = a.posY - b.posY;
            double dz = a.posZ - b.posZ;
            return dx * dx + dy * dy + dz * dz;
        }
    }
}
