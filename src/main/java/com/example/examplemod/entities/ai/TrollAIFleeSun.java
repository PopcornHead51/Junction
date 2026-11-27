package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityTroll;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

public class TrollAIFleeSun extends EntityAIBase {
    private final EntityTroll troll;
    private final double movementSpeed;
    private final World world;
    private double shelterX;
    private double shelterY;
    private double shelterZ;

    public TrollAIFleeSun(EntityTroll theCreatureIn, double movementSpeedIn) {
        this.troll = theCreatureIn;
        this.movementSpeed = movementSpeedIn;
        this.world = theCreatureIn.worldObj;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        int trollX = (int) troll.posX;
        int trollY = (int) troll.boundingBox.minY;
        int trollZ = (int) troll.posZ;

        if (!this.world.isDaytime()) {
            return false;
        } else if (!this.world.canBlockSeeTheSky(trollX, trollY, trollZ)) {
            return false;
        } else {
            Vec3 vec3 = this.findPossibleShelter();
            if (vec3 == null) {
                return false;
            } else {
                this.shelterX = vec3.xCoord;
                this.shelterY = vec3.yCoord;
                this.shelterZ = vec3.zCoord;
                return true;
            }
        }
    }

    @Override
    public boolean continueExecuting() {
        return !this.troll.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        this.troll.getNavigator().tryMoveToXYZ(this.shelterX, this.shelterY, this.shelterZ, this.movementSpeed);
    }

    private Vec3 findPossibleShelter() {
        Random random = this.troll.getRNG();
        int baseX = (int) this.troll.posX;
        int baseY = (int) this.troll.boundingBox.minY;
        int baseZ = (int) this.troll.posZ;

        for (int i = 0; i < 10; ++i) {
            int offsetX = baseX + random.nextInt(20) - 10;
            int offsetY = baseY + random.nextInt(6) - 3;
            int offsetZ = baseZ + random.nextInt(20) - 10;

            if (!this.world.canBlockSeeTheSky(offsetX, offsetY, offsetZ)
                    && this.troll.getBlockPathWeight(offsetX, offsetY, offsetZ) < 0.0F) {
                return Vec3.createVectorHelper(offsetX, offsetY, offsetZ);
            }
        }

        return null;
    }
}
