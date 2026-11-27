package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntitySiren;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import java.util.Random;

public class AquaticAIGetOutOfWater extends EntityAIBase {
    private final EntityCreature creature;
    private final double movementSpeed;
    private final World world;
    private double shelterX;
    private double shelterY;
    private double shelterZ;

    public AquaticAIGetOutOfWater(EntityCreature theCreatureIn, double movementSpeedIn) {
        this.creature = theCreatureIn;
        this.movementSpeed = movementSpeedIn;
        this.world = theCreatureIn.worldObj;  // In 1.7.10, use worldObj
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        // Check if the creature is in water and that it wants to sing (custom behavior)
        if (!creature.isInWater() || !((EntitySiren) creature).wantsToSing()) {
            return false;
        } else {
            Vec3 shelter = this.findPossibleShelter();
            if (shelter == null) {
                return false;
            } else {
                this.shelterX = shelter.xCoord;
                this.shelterY = shelter.yCoord;
                this.shelterZ = shelter.zCoord;
                return true;
            }
        }
    }

    @Override
    public boolean continueExecuting() {
        // In 1.7.10, the method name is continueExecuting() instead of shouldContinueExecuting()
        return !this.creature.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        this.creature.getNavigator().tryMoveToXYZ(this.shelterX, this.shelterY, this.shelterZ, this.movementSpeed);
    }

    private Vec3 findPossibleShelter() {
        Random random = this.creature.getRNG();
        // Get the base block coordinates from the creature's current position:
        int baseX = MathHelper.floor_double(this.creature.posX);
        int baseY = MathHelper.floor_double(this.creature.getBoundingBox().minY);
        int baseZ = MathHelper.floor_double(this.creature.posZ);

        // Try up to 10 times to find an opaque block nearby:
        for (int i = 0; i < 10; ++i) {
            int x = baseX + random.nextInt(20) - 10;
            int y = baseY + random.nextInt(6) - 3;
            int z = baseZ + random.nextInt(20) - 10;
            // In 1.7.10, world.getBlock(x, y, z) returns the Block instance,
            // and you can check if it is opaque using its isOpaqueCube() method.
            if (this.world.getBlock(x, y, z).isOpaqueCube()) {
                return Vec3.createVectorHelper(x, y, z);
            }
        }
        return null;
    }
}
