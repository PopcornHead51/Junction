package com.example.examplemod.entities.ai;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.entities.EntityDeathWorm;
import com.sun.javafx.geom.Vec3d;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathEntity;


import java.util.ArrayList;
import java.util.List;

public class DeathWormAIFindSandTarget extends EntityAIBase {
    private final EntityDeathWorm mob;
    private int range;

    public DeathWormAIFindSandTarget(EntityDeathWorm mob, int range) {
        this.mob = mob;
        this.range = range;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.mob.isInSand() || this.mob.isRiding() || this.mob.riddenByEntity != null) {
            return false;
        }
        if (this.mob.getRNG().nextFloat() < 0.5F) {
            PathEntity path = this.mob.getNavigator().getPath();
            if (!this.mob.getNavigator().noPath() || path != null && !isDirectPathBetweenPoints(this.mob, new Vec3d(mob.getPosition(0F).xCoord,mob.getPosition(0).yCoord,mob.getPosition(0).zCoord), new Vec3d(path.getFinalPathPoint().xCoord, path.getFinalPathPoint().yCoord, path.getFinalPathPoint().zCoord))) {
                this.mob.getNavigator().clearPathEntity();
            }
            if (this.mob.getNavigator().noPath()) {
                BlockPos vec3 = this.findSandTarget();
                if (vec3 != null) {
                    this.mob.getNavigator().tryMoveToXYZ(vec3.getX(), vec3.getY(), vec3.getZ(), 1.0);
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

    public BlockPos findSandTarget() {
        if (this.mob.getEntityToAttack() == null || this.mob.getEntityToAttack().isDead) {
            List<BlockPos> sand = new ArrayList<>();
            if (this.mob.isTamed() && this.mob.getWormHome() != null) {
                for (int x = this.mob.getWormHome().getX() - range; x < this.mob.getWormHome().getX() + range; x++) {
                    for (int y = this.mob.getWormHome().getY() - range; y < this.mob.getWormHome().getY() + range; y++) {
                        for (int z = this.mob.getWormHome().getZ() - range; z < this.mob.getWormHome().getZ() + range; z++) {
                            Block block = mob.worldObj.getBlock(x, y, z);
                            if (block.getMaterial() == Material.sand && isDirectPathBetweenPoints(this.mob, new Vec3d(mob.getPosition(0F).xCoord,mob.getPosition(0).yCoord,mob.getPosition(0).zCoord), new Vec3d(x, y, z))) {
                                sand.add(new BlockPos(x, y, z));
                            }
                        }
                    }
                }
            } else {
                for (int x = (int) this.mob.posX - range; x < (int) this.mob.posX + range; x++) {
                    for (int y = (int) this.mob.posY - range; y < (int) this.mob.posY + range; y++) {
                        for (int z = (int) this.mob.posZ - range; z < (int) this.mob.posZ + range; z++) {
                            Block block = mob.worldObj.getBlock(x, y, z);
                            if (block.getMaterial() == Material.sand && isDirectPathBetweenPoints(this.mob, new Vec3d(mob.getPosition(0F).xCoord,mob.getPosition(0).yCoord,mob.getPosition(0).zCoord), new Vec3d(x, y, z))) {
                                sand.add(new BlockPos(x, y, z));
                            }

                        }
                    }
                }
            }

            if (!sand.isEmpty()) {
                return sand.get(this.mob.getRNG().nextInt(sand.size()));
            }
        } else {
            BlockPos blockpos1 = new BlockPos(this.mob.getEntityToAttack());
            return new BlockPos(blockpos1.getX(), (double) blockpos1.getY() - 1, blockpos1.getZ());
        }
        return null;
    }

    public boolean isDirectPathBetweenPoints(Entity entity, Vec3d vec1, Vec3d vec2) {
        return true;
    }
}