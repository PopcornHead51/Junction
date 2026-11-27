package com.example.examplemod.entities.ai;

import com.sun.javafx.geom.Vec3d;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class EntityGroundAIRide<T extends EntityCreature & IGroundMount> extends EntityAIBase {

    private final T dragon;
    private EntityPlayer player;

    public EntityGroundAIRide(T dragon) {
        this.dragon = dragon;
        this.setMutexBits(0);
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
        double x = dragon.posX;
        double y = dragon.posY;
        double z = dragon.posZ;
        double speed = 1.8F * dragon.getRideSpeedModifier();
        if (player.moveStrafing != 0 || player.moveForward != 0) {
            Vec3 lookVec = player.getLookVec();
            if (player.moveForward < 0) {
                lookVec = rotateYaw(lookVec, (float)Math.PI);
            } else if (player.moveStrafing > 0) {
                lookVec = rotateYaw(lookVec, (float)Math.PI);
            } else if (player.moveStrafing < 0) {
                lookVec = rotateYaw(lookVec, (float)Math.PI);
            }
            if(Math.abs(player.moveStrafing) > 0.0){
                speed *= 0.25D;
            }
            if(player.moveForward < 0.0){
                speed *= 0.15D;
            }
            x += lookVec.xCoord * 10;
            z += lookVec.zCoord * 10;
        }
        dragon.getMoveHelper().setMoveTo(x, y, z, speed);
    }

    private Vec3 rotateYaw(Vec3 vec, float yaw) {
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double x = vec.xCoord * cos - vec.zCoord * sin;
        double z = vec.xCoord * sin + vec.zCoord * cos;
        return Vec3.createVectorHelper(x, vec.yCoord, z);
    }
}
