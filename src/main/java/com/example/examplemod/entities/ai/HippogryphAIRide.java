package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityHippogryph;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Handles direct player steering of the hippogryph while ridden.
 * Ground movement is handled here; vertical/flight is handled in EntityHippogryph.onUpdate().
 */
public class HippogryphAIRide extends EntityAIBase {

    private final EntityHippogryph hippogryph;
    private EntityPlayer player;

    public HippogryphAIRide(EntityHippogryph hippogryph) {
        this.hippogryph = hippogryph;
        this.setMutexBits(0);
    }

    @Override
    public boolean shouldExecute() {
        player = hippogryph.getRidingPlayer();
        return player != null;
    }

    @Override
    public void startExecuting() {
        hippogryph.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        hippogryph.getNavigator().clearPathEntity();
        hippogryph.setAttackTarget(null);

        if (hippogryph.isFlying() || hippogryph.isHovering()) {
            // In-air steering: nudge motionX/Z toward player look direction
            Vec3 look = player.getLookVec();
            float fwd   = player.moveForward;
            float strafe = player.moveStrafing;
            if (fwd != 0 || strafe != 0) {
                Vec3 dir = Vec3.createVectorHelper(look.xCoord, 0, look.zCoord);
                // normalize horizontal
                double len = Math.sqrt(dir.xCoord * dir.xCoord + dir.zCoord * dir.zCoord);
                if (len > 0) { dir = Vec3.createVectorHelper(dir.xCoord / len, 0, dir.zCoord / len); }

                Vec3 sdir = Vec3.createVectorHelper(-dir.zCoord, 0, dir.xCoord); // strafe = perp

                double speed = 0.12D;
                hippogryph.motionX += (dir.xCoord * fwd + sdir.xCoord * strafe) * speed;
                hippogryph.motionZ += (dir.zCoord * fwd + sdir.zCoord * strafe) * speed;

                // Clamp speed
                double horiz = Math.sqrt(hippogryph.motionX * hippogryph.motionX
                        + hippogryph.motionZ * hippogryph.motionZ);
                double maxSpeed = 0.6D;
                if (horiz > maxSpeed) {
                    double scale = maxSpeed / horiz;
                    hippogryph.motionX *= scale;
                    hippogryph.motionZ *= scale;
                }

                // Face direction of motion
                float angle = (float)(Math.atan2(hippogryph.motionZ, hippogryph.motionX)
                        * 180.0D / Math.PI) - 90.0F;
                float delta = MathHelper.wrapAngleTo180_float(angle - hippogryph.rotationYaw);
                hippogryph.rotationYaw += delta * 0.2F;
            }
        } else {
            // Ground steering: use move helper
            double x = hippogryph.posX;
            double y = hippogryph.posY;
            double z = hippogryph.posZ;
            double speed = 1.5D;
            if (player.moveForward != 0 || player.moveStrafing != 0) {
                Vec3 look = player.getLookVec();
                if (player.moveForward < 0) look = rotateYaw(look, (float) Math.PI);
                else if (player.moveStrafing > 0) look = rotateYaw(look, (float) Math.PI * 0.5F);
                else if (player.moveStrafing < 0) look = rotateYaw(look, (float) Math.PI * -0.5F);
                if (Math.abs(player.moveStrafing) > 0) speed *= 0.5D;
                if (player.moveForward < 0) speed *= 0.5D;
                x += look.xCoord * 10;
                z += look.zCoord * 10;
            }
            hippogryph.getMoveHelper().setMoveTo(x, y, z, speed);
        }
    }

    private Vec3 rotateYaw(Vec3 vec, float angle) {
        float cos = MathHelper.cos(angle);
        float sin = MathHelper.sin(angle);
        double x = vec.xCoord * cos - vec.zCoord * sin;
        double z = vec.xCoord * sin + vec.zCoord * cos;
        return Vec3.createVectorHelper(x, vec.yCoord, z);
    }
}
