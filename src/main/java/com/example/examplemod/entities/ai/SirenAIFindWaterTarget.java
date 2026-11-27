package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntitySiren;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.Vec3;
import java.util.ArrayList;
import java.util.List;

public class SirenAIFindWaterTarget extends EntityAIBase {
    private final EntitySiren mob;

    public SirenAIFindWaterTarget(EntitySiren mob) {
        this.mob = mob;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.mob.isInWater()) {
            return false;
        }
        if (this.mob.getRNG().nextFloat() < 0.5F) {
            // In Forge 1.7.10, getPath() returns a PathEntity.
            PathEntity path = this.mob.getNavigator().getPath();
            if ((path != null && path.getFinalPathPoint() != null) ||
                    (!this.mob.getNavigator().noPath() &&
                            !this.mob.isDirectPathBetweenPoints(
                                    Vec3.createVectorHelper(this.mob.posX, this.mob.posY, this.mob.posZ),
                                    Vec3.createVectorHelper(path.getFinalPathPoint().xCoord,
                                            path.getFinalPathPoint().yCoord,
                                            path.getFinalPathPoint().zCoord)))) {
                this.mob.getNavigator().clearPathEntity();
            }
            if (this.mob.getNavigator().noPath()) {
                Vec3 targetVec = this.findWaterTarget();
                if (targetVec != null) {
                    this.mob.getNavigator().tryMoveToXYZ(targetVec.xCoord, targetVec.yCoord, targetVec.zCoord, 1.0);
                    return true;
                }
            }
        }
        return false;
    }

    // In Forge 1.7.10, the method is named continueExecuting()
    @Override
    public boolean continueExecuting() {
        return false;
    }

    public Vec3 findWaterTarget() {
        if (this.mob.getAttackTarget() == null || this.mob.getAttackTarget().isDead) {
            List<Vec3> water = new ArrayList<Vec3>();
            List<Vec3> singTargets = new ArrayList<Vec3>();

            int startX = (int)this.mob.posX - 5;
            int endX = (int)this.mob.posX + 5;
            int startY = (int)this.mob.posY - 5;
            int endY = (int)this.mob.posY + 5;
            int startZ = (int)this.mob.posZ - 5;
            int endZ = (int)this.mob.posZ + 5;

            for (int x = startX; x < endX; x++) {
                for (int y = startY; y < endY; y++) {
                    for (int z = startZ; z < endZ; z++) {
                        if (mob.wantsToSing()) {
                            // Check for a solid block with air above it.
                            if (this.mob.worldObj.getBlock(x, y, z).getMaterial().isSolid() &&
                                    this.mob.worldObj.isAirBlock(x, y + 1, z) &&
                                    this.mob.isDirectPathBetweenPoints(
                                            Vec3.createVectorHelper(this.mob.posX, this.mob.posY, this.mob.posZ),
                                            Vec3.createVectorHelper(x, y + 1, z))) {
                                singTargets.add(Vec3.createVectorHelper(x, y + 1, z));
                            }
                        }
                        // For water blocks, compare with Material.water.
                        if (this.mob.worldObj.getBlock(x, y, z).getMaterial() == Material.water &&
                                this.mob.isDirectPathBetweenPoints(
                                        Vec3.createVectorHelper(this.mob.posX, this.mob.posY, this.mob.posZ),
                                        Vec3.createVectorHelper(x, y, z))) {
                            water.add(Vec3.createVectorHelper(x, y, z));
                        }
                    }
                }
            }
            if (!singTargets.isEmpty()) {
                return singTargets.get(this.mob.getRNG().nextInt(singTargets.size()));
            }
            if (!water.isEmpty()) {
                return water.get(this.mob.getRNG().nextInt(water.size()));
            }
        } else {
            // If the mob has an attack target, return its current position.
            return Vec3.createVectorHelper(
                    this.mob.getAttackTarget().posX,
                    this.mob.getAttackTarget().posY,
                    this.mob.getAttackTarget().posZ);
        }
        return null;
    }
}
