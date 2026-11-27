package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

import java.util.Random;

/**
 * Direct port of F&A DinoAIFindAirTarget for dragons.
 * Sets dragon.currentTarget to a random air block when flying without an attack target.
 */
public class DragonAIFindAirTarget extends EntityAIBase {

    private final EntityDragonBase dragon;
    private int shelterX, shelterY, shelterZ;

    public DragonAIFindAirTarget(EntityDragonBase dragon) {
        this.dragon = dragon;
    }

    @Override
    public boolean shouldExecute() {
        if (!dragon.isAdult()) return false;

        // If we have a direct path to currentTarget, clear it (F&A logic)
        if (dragon.currentTarget != null) {
            Vec3 dragonPos = Vec3.createVectorHelper(dragon.posX, dragon.posY, dragon.posZ);
            Vec3 targetPos = Vec3.createVectorHelper(dragon.currentTarget.posX, dragon.currentTarget.posY, dragon.currentTarget.posZ);
            if (dragon.isDirectPathBetweenPoints(dragonPos, targetPos)) {
                dragon.currentTarget = null;
            }
        }

        if (!dragon.isFlying() && !dragon.onGround) {
            dragon.currentTarget = null;
            return false;
        }

        // Already has a target
        if (dragon.currentTarget != null) return false;

        Vec3 vec = findAirTarget();
        if (vec == null) return false;

        shelterX = (int) vec.xCoord;
        shelterY = (int) vec.yCoord;
        shelterZ = (int) vec.zCoord;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return dragon.currentTarget != null;
    }

    @Override
    public void startExecuting() {
        dragon.currentTarget = new ChunkCoordinates(shelterX, shelterY, shelterZ);
    }

    private Vec3 findAirTarget() {
        Random rand = dragon.getRNG();
        if (dragon.getAttackTarget() == null) {
            // Wander: pick a random nearby air block (F&A exact logic)
            for (int i = 0; i < 10; i++) {
                int sign1 = rand.nextBoolean() ? -1 : 1;
                int sign2 = rand.nextBoolean() ? -1 : 1;
                int sign3 = rand.nextBoolean() ? -1 : 1;
                int sign4 = rand.nextBoolean() ? -1 : 1;
                ChunkCoordinates air = new ChunkCoordinates(
                        (int) dragon.posX + sign1 * (6 + rand.nextInt(10)),
                        (int) dragon.posY + 5 + sign2 * rand.nextInt(6),
                        (int) dragon.posZ + sign3 * (6 + rand.nextInt(10)));
                ChunkCoordinates ground = new ChunkCoordinates(
                        (int) dragon.posX + sign1 * (3 + rand.nextInt(4)),
                        (int) dragon.posY + 3,
                        (int) dragon.posZ + sign4 * (3 + rand.nextInt(4)));

                if (dragon.worldObj.getBlock(air.posX, air.posY, air.posZ).getMaterial() == Material.air) {
                    return Vec3.createVectorHelper(air.posX, air.posY, air.posZ);
                }
                // F&A: if block under is not air, aim for a ground-level target
                if (dragon.worldObj.getBlock(
                        (int)dragon.posX, (int)dragon.posY - 1, (int)dragon.posZ).getMaterial() != Material.air) {
                    return Vec3.createVectorHelper(ground.posX, ground.posY, ground.posZ);
                }
            }
        } else {
            // Has attack target — fly toward it (F&A exact)
            ChunkCoordinates targetPos = new ChunkCoordinates(
                    (int) dragon.getAttackTarget().posX,
                    (int) dragon.getAttackTarget().posY,
                    (int) dragon.getAttackTarget().posZ);
            if (dragon.worldObj.getBlock(targetPos.posX, targetPos.posY, targetPos.posZ).getMaterial() == Material.air) {
                return Vec3.createVectorHelper(targetPos.posX, targetPos.posY, targetPos.posZ);
            }
        }
        return null;
    }
}