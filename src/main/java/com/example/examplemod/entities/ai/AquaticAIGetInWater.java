package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntitySiren;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

public class AquaticAIGetInWater extends EntityAIBase {
    private final EntityCreature creature;
    private final double movementSpeed;
    private final World worldObj; // In 1.7.10, the field is named worldObj
    private double shelterX;
    private double shelterY;
    private double shelterZ;

    public AquaticAIGetInWater(EntityCreature theCreatureIn, double movementSpeedIn) {
        this.creature = theCreatureIn;
        this.movementSpeed = movementSpeedIn;
        this.worldObj = theCreatureIn.worldObj; // Use worldObj in 1.7.10
        this.setMutexBits(1);
    }

    protected boolean isAttackerInWater() {
        return creature.getAttackTarget() != null && !creature.getAttackTarget().isInWater();
    }

    public boolean shouldExecute() {
        if (creature.riddenByEntity != null
                || (creature instanceof EntityTameable && ((EntityTameable) creature).isTamed())
                || creature.isInWater()
                || isAttackerInWater()
                || (creature instanceof EntitySiren && (((EntitySiren) creature).isSinging() || ((EntitySiren) creature).wantsToSing()))) {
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

    /**
     * Returns whether an in-progress EntityAIBase should continue executing.
     */
    public boolean continueExecuting() {
        // In 1.7.10 the method is named continueExecuting() rather than shouldContinueExecuting()
        return !this.creature.getNavigator().noPath();
    }

    /**
     * Execute a one shot task or start executing a continuous task.
     */
    public void startExecuting() {
        this.creature.getNavigator().tryMoveToXYZ(this.shelterX, this.shelterY, this.shelterZ, this.movementSpeed);
    }

    public Vec3 findPossibleShelter() {
        return findPossibleShelter(10, 3);
    }

    protected Vec3 findPossibleShelter(int xz, int y) {
        Random random = this.creature.getRNG();
        int baseX = MathHelper.floor_double(this.creature.posX);
        // In 1.7.10 use the entity's boundingBox directly
        int baseY = MathHelper.floor_double(this.creature.boundingBox.minY);
        int baseZ = MathHelper.floor_double(this.creature.posZ);

        for (int i = 0; i < 10; ++i) {
            int x = baseX + random.nextInt(xz * 2) - xz;
            int yCoord = baseY + random.nextInt(y * 2) - y;
            int z = baseZ + random.nextInt(xz * 2) - xz;

            // Retrieve the block at the given coordinates
            Block block = this.worldObj.getBlock(x, yCoord, z);
            if (block != null && block.getMaterial() == Material.water) {
                return Vec3.createVectorHelper(x, yCoord, z);
            }
        }

        return null;
    }
}
