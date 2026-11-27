package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityHippogryph;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

public class HippogryphAIWander extends EntityAIBase {

    private final EntityHippogryph hippogryph;
    private double xPosition;
    private double yPosition;
    private double zPosition;
    private final double speed;
    private int executionChance;
    private boolean mustUpdate;

    public HippogryphAIWander(EntityHippogryph creatureIn, double speedIn) {
        this(creatureIn, speedIn, 20);
    }

    public HippogryphAIWander(EntityHippogryph creatureIn, double speedIn, int chance) {
        this.hippogryph = creatureIn;
        this.speed = speedIn;
        this.executionChance = chance;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!hippogryph.canMove()) return false;
        if (hippogryph.isFlying() || hippogryph.isHovering()) return false;
        if (!this.mustUpdate) {
            if (hippogryph.getRNG().nextInt(executionChance) != 0) return false;
        }
        Vec3 vec = RandomPositionGenerator.findRandomTarget(hippogryph, 10, 7);
        if (vec == null) return false;
        this.xPosition = vec.xCoord;
        this.yPosition = vec.yCoord;
        this.zPosition = vec.zCoord;
        this.mustUpdate = false;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return !hippogryph.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        hippogryph.getNavigator().tryMoveToXYZ(xPosition, yPosition, zPosition, speed);
    }

    public void makeUpdate() { this.mustUpdate = true; }

    public void setExecutionChance(int chance) { this.executionChance = chance; }
}
