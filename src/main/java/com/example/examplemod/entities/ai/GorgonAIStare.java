package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityGorgon;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

public class GorgonAIStare extends EntityAIBase {
    private final EntityGorgon entity;
    private final double moveSpeedAmp;
    private final float maxAttackDistance;
    private int seeTime;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;

    public GorgonAIStare(EntityGorgon gorgon, double speedAmplifier, float maxDistance) {
        this.entity = gorgon;
        this.moveSpeedAmp = speedAmplifier;
        this.maxAttackDistance = maxDistance * maxDistance; // Compare squared distances
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        return this.entity.getAttackTarget() == null;
    }

    @Override
    public boolean continueExecuting() {
        // In 1.7.10, we use getPath() instead of noPath()
        return this.shouldExecute() || this.entity.getNavigator().getPath() != null;
    }

    @Override
    public void resetTask() {
        super.resetTask();
        this.seeTime = 0;
        // resetActiveHand() removed for 1.7.10
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.entity.getAttackTarget();

        if (target != null) {
            if (EntityGorgon.isStoneMob(target)) {
                this.entity.setAttackTarget(null);
                this.resetTask();
                return;
            }

            // Replace dynamic turning speeds with constant values (30.0F) suitable for 1.7.10
            this.entity.getLookHelper().setLookPosition(
                    target.posX,
                    target.posY + target.getEyeHeight(),
                    target.posZ,
                    30.0F,
                    30.0F
            );

            double distanceSq = this.entity.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
            boolean canSee = this.entity.getEntitySenses().canSee(target);
            boolean wasSeeing = this.seeTime > 0;

            if (canSee != wasSeeing) {
                this.seeTime = 0;
            }
            if (canSee) {
                ++this.seeTime;
            } else {
                --this.seeTime;
            }

            if (distanceSq <= (double) this.maxAttackDistance && this.seeTime >= 20) {
                this.entity.getNavigator().clearPathEntity();
                ++this.strafingTime;
            } else {
                this.entity.getNavigator().tryMoveToEntityLiving(target, this.moveSpeedAmp);
                this.strafingTime = -1;
            }

            if (this.strafingTime >= 20) {
                if (this.entity.getRNG().nextFloat() < 0.3F) {
                    this.strafingClockwise = !this.strafingClockwise;
                }
                if (this.entity.getRNG().nextFloat() < 0.3F) {
                    this.strafingBackwards = !this.strafingBackwards;
                }
                this.strafingTime = 0;
            }

            if (this.strafingTime > -1) {
                // Adjust strafing behavior based on distance: if too far or too close.
                if (distanceSq > (double) (this.maxAttackDistance * 0.75F)) {
                    this.strafingBackwards = false;
                } else if (distanceSq < (double) (this.maxAttackDistance * 0.25F)) {
                    this.strafingBackwards = true;
                }

                // Define forward and strafe multipliers
                float forward = this.strafingBackwards ? -0.5F : 0.5F;
                float side = this.strafingClockwise ? 0.5F : -0.5F;

                // Compute new target position using the entity's rotation yaw.
                float yaw = this.entity.rotationYaw;
                double rad = Math.toRadians(yaw);
                double offsetX = forward * Math.cos(rad) - side * Math.sin(rad);
                double offsetZ = forward * Math.sin(rad) + side * Math.cos(rad);
                double newX = this.entity.posX + offsetX;
                double newZ = this.entity.posZ + offsetZ;

                // Use setMoveTo to simulate strafing behavior.
                this.entity.getMoveHelper().setMoveTo(newX, this.entity.posY, newZ, this.moveSpeedAmp);

                // Update look position continuously.
                this.entity.getLookHelper().setLookPosition(
                        target.posX,
                        target.posY + target.getEyeHeight(),
                        target.posZ,
                        30.0F,
                        30.0F
                );
            } else {
                this.entity.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
            }
        }
    }
}
