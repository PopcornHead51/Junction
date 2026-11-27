package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

public class DragonAIWander extends EntityAIBase {

    private final EntityDragonBase dragon;
    private double xPosition, yPosition, zPosition;
    private final double speed;
    private final int executionChance;

    public DragonAIWander(EntityDragonBase dragon, double speed) {
        this(dragon, speed, 20);
    }

    public DragonAIWander(EntityDragonBase dragon, double speed, int chance) {
        this.dragon = dragon;
        this.speed = speed;
        this.executionChance = chance;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!dragon.canMove() || dragon.getControllingPassenger() != null) return false;
        if (dragon.isFlying() || dragon.isHovering()) return false;
        if (dragon.getRNG().nextInt(executionChance) != 0) return false;

        Vec3 vec3 = RandomPositionGenerator.findRandomTarget(dragon, 10, 7);
        if (vec3 == null) return false;

        xPosition = vec3.xCoord;
        yPosition = vec3.yCoord;
        zPosition = vec3.zCoord;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return !dragon.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        dragon.getNavigator().tryMoveToXYZ(xPosition, yPosition, zPosition, speed);
    }
}