package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Faithful 1.7.10 port of I&F DragonAIRide.
 *
 * In 1.12.2 I&F uses PlayerFlightMoveHelper (setMoveTo + onUpdateMoveHelper).
 * In 1.7.10 EntityMoveHelper.onUpdateMoveHelper() is not called for flying
 * entities, so we apply motion directly here instead.
 *
 * Logic is identical to DragonAIRide.updateTask():
 *   - Read player.moveForward / moveStrafing to rotate the look vector
 *   - Add vertical component from dragon.up() / dragon.down()
 *   - Normalize result and multiply by speed to get motionX/Y/Z
 */
public class DragonAIRide extends EntityAIBase {

    private final EntityDragonBase dragon;
    private EntityPlayer player;

    public DragonAIRide(EntityDragonBase dragon) {
        this.dragon = dragon;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        player = dragon.getRidingPlayer();
        return player != null;
    }

    @Override
    public void startExecuting() {
        dragon.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        dragon.getNavigator().clearPathEntity();
        dragon.setAttackTarget(null);

        double speed = 0.9D * dragon.getFlightSpeedModifier();

        // Start from player look vector
        Vec3 look = player.getLookVec();
        double lx = look.xCoord;
        double ly = look.yCoord;
        double lz = look.zCoord;

        // Rotate based on strafe/back input — mirrors I&F exactly
        if (player.moveForward < 0) {
            lx = -lx; lz = -lz;
        } else if (player.moveStrafing > 0) {
            double tmp = lx; lx = -lz; lz = tmp;   // +90° yaw = left strafe
        } else if (player.moveStrafing < 0) {
            double tmp = lx; lx = lz; lz = -tmp;   // -90° yaw = right strafe
        }

        if (Math.abs(player.moveStrafing) > 0.0) speed *= 0.25D;
        if (player.moveForward < 0.0) speed *= 0.15D;

        // Vertical from spacebar (up) / sneak (down)
        if (dragon.up())   ly += 1.0;
        if (dragon.down()) ly -= 1.0;

        boolean moving = player.moveStrafing != 0 || player.moveForward != 0;
        boolean verticalInput = dragon.up() || dragon.down();

        if (!moving && !verticalInput) {
            // No input — slow down gradually
            dragon.motionX *= 0.85D;
            dragon.motionZ *= 0.85D;
            if (dragon.isFlying() || dragon.isHovering()) dragon.motionY *= 0.85D;
            return;
        }

        // Normalize the direction vector
        double len = Math.sqrt(lx*lx + ly*ly + lz*lz);
        if (len > 1e-7) { lx /= len; ly /= len; lz /= len; }

        if (moving) {
            dragon.motionX = lx * speed;
            dragon.motionZ = lz * speed;
        } else {
            dragon.motionX *= 0.85D;
            dragon.motionZ *= 0.85D;
        }

        if ((dragon.isFlying() || dragon.isHovering()) && verticalInput) {
            dragon.motionY = ly * speed;
        } else if (!dragon.isFlying() && !dragon.isHovering()) {
            // On ground — no vertical from input, gravity handles it
        } else {
            dragon.motionY *= 0.85D;
        }

        // Apply motion immediately (mirrors PlayerFlightMoveHelper.onUpdateMoveHelper)
        dragon.moveEntity(dragon.motionX, dragon.motionY, dragon.motionZ);

        // Face the direction of travel
        if (moving) {
            float targetYaw = (float) Math.toDegrees(Math.atan2(-lx, lz));
            dragon.rotationYaw = dragon.renderYawOffset =
                    limitAngle(dragon.rotationYaw, targetYaw, 5.0F);
        }
    }

    private static float limitAngle(float current, float target, float max) {
        float diff = MathHelper.wrapAngleTo180_float(target - current);
        if (diff > max)  diff = max;
        if (diff < -max) diff = -max;
        return current + diff;
    }
}