package com.example.examplemod.entities.ai;


import com.example.examplemod.entities.EntityHippocampus;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class HippocampusAIRide extends EntityAIBase {

    private final EntityHippocampus dragon;
    private EntityPlayer player;

    public HippocampusAIRide(EntityHippocampus dragon) {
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
                lookVec = rotateYaw(lookVec, (float)Math.PI * 0.5f);
            } else if (player.moveStrafing < 0) {
                lookVec = rotateYaw(lookVec, (float)Math.PI * -0.5f);
            }

            if(Math.abs(player.moveStrafing) > 0.0){
                speed *= 0.25D;
            }
            if(player.moveForward < 0.0){
                speed *= 0.15D;
            }
            x += lookVec.xCoord * 10;
            if(dragon.isInWater()){
                y += lookVec.yCoord * 10;
            }
            z += lookVec.zCoord * 10;
        }
        dragon.getMoveHelper().setMoveTo(x, y, z, speed);
    }

    private Vec3 rotateYaw(Vec3 vec, float angle) {
        float cos = MathHelper.cos(angle);
        float sin = MathHelper.sin(angle);
        double x = vec.xCoord * cos - vec.zCoord * sin;
        double z = vec.xCoord * sin + vec.zCoord * cos;
        return Vec3.createVectorHelper(x, vec.yCoord, z);
    }



}
