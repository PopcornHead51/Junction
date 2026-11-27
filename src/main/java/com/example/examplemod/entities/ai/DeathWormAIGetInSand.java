package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityDeathWorm;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

public class DeathWormAIGetInSand extends EntityAIBase {
    private final EntityDeathWorm creature;
    private final double movementSpeed;
    private final World world;
    private double shelterX;
    private double shelterY;
    private double shelterZ;

    public DeathWormAIGetInSand(EntityDeathWorm theCreatureIn, double movementSpeedIn) {
        this.creature = theCreatureIn;
        this.movementSpeed = movementSpeedIn;
        this.world = theCreatureIn.worldObj;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (creature.riddenByEntity != null || creature.isInSand() || (creature.getEntityToAttack() != null && !creature.getEntityToAttack().isInWater())) {
            return false;
        } else {
            double[] vec = this.findPossibleShelter();

            if (vec == null) {
                return false;
            } else {
                this.shelterX = vec[0];
                this.shelterY = vec[1];
                this.shelterZ = vec[2];
                return true;
            }
        }
    }

    @Override
    public boolean continueExecuting() {
        return !this.creature.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        this.creature.getNavigator().tryMoveToXYZ(this.shelterX, this.shelterY, this.shelterZ, this.movementSpeed);
    }

    private double[] findPossibleShelter() {
        Random random = this.creature.getRNG();
        int baseX = MathHelper.floor_double(this.creature.posX);
        int baseY = MathHelper.floor_double(this.creature.boundingBox.minY);
        int baseZ = MathHelper.floor_double(this.creature.posZ);

        for (int i = 0; i < 10; ++i) {
            int x = baseX + random.nextInt(20) - 10;
            int y = baseY + random.nextInt(6) - 3;
            int z = baseZ + random.nextInt(20) - 10;

            if (this.world.getBlock(x, y, z).getMaterial() == Material.sand) {
                return new double[]{x, y, z};
            }
        }

        return null;
    }
}
