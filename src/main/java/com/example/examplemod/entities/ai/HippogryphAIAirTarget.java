package com.example.examplemod.entities.ai;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.entities.EntityHippogryph;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.Vec3;

public class HippogryphAIAirTarget extends EntityAIBase {

    private final EntityHippogryph hippogryph;

    public HippogryphAIAirTarget(EntityHippogryph hippogryph) {
        this.hippogryph = hippogryph;
    }

    @Override
    public boolean shouldExecute() {
        if (hippogryph == null) return false;
        if (!hippogryph.isFlying() && !hippogryph.isHovering()) return false;
        if (hippogryph.isSitting()) return false;
        if (hippogryph.isChild()) return false;
        if (hippogryph.getOwner() != null && hippogryph.riddenByEntity == hippogryph.getOwner()) return false;

        // Clear stale target
        if (hippogryph.airTarget != null) {
            Vec3 targetVec = Vec3.createVectorHelper(
                    hippogryph.airTarget.getX(), hippogryph.posY, hippogryph.airTarget.getZ());
            if (hippogryph.getDistanceSquaredVec(targetVec) <= 3) {
                hippogryph.airTarget = null;
            }
        }

        if (hippogryph.airTarget != null) return false;

        BlockPos pos = findAirTarget();
        if (pos == null) return false;
        hippogryph.airTarget = pos;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        if (!hippogryph.isFlying() && !hippogryph.isHovering()) return false;
        if (hippogryph.isSitting()) return false;
        if (hippogryph.isChild()) return false;
        return hippogryph.airTarget != null;
    }

    private BlockPos findAirTarget() {
        if (hippogryph.getAttackTarget() == null) {
            for (int i = 0; i < 10; i++) {
                BlockPos pos = hippogryph.getBlockInViewHippogryph();
                if (pos != null) {
                    int bx = pos.getX(), by = pos.getY(), bz = pos.getZ();
                    if (hippogryph.worldObj.getBlock(bx, by, bz).getMaterial() == Material.air) {
                        return pos;
                    }
                }
            }
        } else {
            int tx = (int) hippogryph.getAttackTarget().posX;
            int ty = (int) hippogryph.getAttackTarget().posY;
            int tz = (int) hippogryph.getAttackTarget().posZ;
            BlockPos pos = new BlockPos(tx, ty, tz);
            if (hippogryph.worldObj.getBlock(tx, ty, tz).getMaterial() == Material.air) {
                return pos;
            }
        }
        return new BlockPos((int) hippogryph.posX, (int) hippogryph.posY, (int) hippogryph.posZ);
    }
}
