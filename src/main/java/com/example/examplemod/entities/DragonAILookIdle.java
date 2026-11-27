package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.ai.EntityAIBase;

public class DragonAILookIdle extends EntityAIBase {

    private final EntityDragonBase dragon;
    private double lookX, lookZ;
    private int idleTime;

    public DragonAILookIdle(EntityDragonBase dragon) {
        this.dragon = dragon;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (!dragon.canMove() || dragon.getAnimation() == EntityDragonBase.ANIMATION_SHAKEPREY) return false;
        return dragon.getRNG().nextFloat() < 0.02F;
    }

    @Override
    public boolean continueExecuting() {
        return idleTime >= 0;
    }

    @Override
    public void startExecuting() {
        double d0 = Math.PI * 2D * dragon.getRNG().nextDouble();
        lookX = Math.cos(d0);
        lookZ = Math.sin(d0);
        idleTime = 20 + dragon.getRNG().nextInt(20);
    }

    @Override
    public void updateTask() {
        --idleTime;
        dragon.getLookHelper().setLookPosition(
                dragon.posX + lookX,
                dragon.posY + dragon.getEyeHeight(),
                dragon.posZ + lookZ,
                dragon.getHorizontalFaceSpeed(),
                dragon.getVerticalFaceSpeed());
    }
}