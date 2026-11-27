package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityHippogryph;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class HippogryphAIMate extends EntityAIBase {

    private final EntityHippogryph hippogryph;
    private final World world;
    private int spawnBabyDelay;
    private final double moveSpeed;
    private EntityHippogryph targetMate;

    public HippogryphAIMate(EntityHippogryph hippogryph, double speed) {
        this.hippogryph = hippogryph;
        this.world = hippogryph.worldObj;
        this.moveSpeed = speed;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (!hippogryph.isInLove() || hippogryph.isSitting()) return false;
        this.targetMate = getNearbyMate();
        return this.targetMate != null;
    }

    @Override
    public boolean continueExecuting() {
        return targetMate != null && targetMate.isEntityAlive()
                && targetMate.isInLove() && spawnBabyDelay < 60;
    }

    @Override
    public void resetTask() {
        this.targetMate = null;
        this.spawnBabyDelay = 0;
    }

    @Override
    public void updateTask() {
        hippogryph.getLookHelper().setLookPositionWithEntity(targetMate, 10.0F,
                (float) hippogryph.getVerticalFaceSpeed());
        hippogryph.getNavigator().tryMoveToEntityLiving(targetMate, moveSpeed);
        ++spawnBabyDelay;
        if (spawnBabyDelay >= 60 && hippogryph.getDistanceSqToEntity(targetMate) < 9.0D) {
            spawnEgg();
        }
    }

    private EntityHippogryph getNearbyMate() {
        @SuppressWarnings("unchecked")
        List<EntityHippogryph> list = world.getEntitiesWithinAABB(EntityHippogryph.class,
                hippogryph.boundingBox.expand(8.0D, 4.0D, 8.0D));
        double best = Double.MAX_VALUE;
        EntityHippogryph found = null;
        for (EntityHippogryph candidate : list) {
            if (hippogryph.canMateWith(candidate)) {
                double dist = hippogryph.getDistanceSqToEntity(candidate);
                if (dist < best) {
                    found = candidate;
                    best = dist;
                }
            }
        }
        return found;
    }

    private void spawnEgg() {
        EntityItem egg = hippogryph.createEgg(targetMate);
        if (egg == null) return;

        // func_146083_cb() returns the EntityPlayer who triggered love mode (the "love cause")
        EntityPlayer cause = hippogryph.func_146083_cb();
        if (cause == null) cause = targetMate.func_146083_cb();

        hippogryph.setGrowingAge(6000);
        targetMate.setGrowingAge(6000);
        // resetInLove() is a public method on EntityAnimal in 1.7.10
        hippogryph.resetInLove();
        targetMate.resetInLove();

        egg.setLocationAndAngles(hippogryph.posX, hippogryph.posY, hippogryph.posZ, 0, 0);
        if (!world.isRemote) {
            world.spawnEntityInWorld(egg);
        }

        // Heart particles
        Random rng = hippogryph.getRNG();
        for (int i = 0; i < 7; ++i) {
            world.spawnParticle("heart",
                    hippogryph.posX + rng.nextGaussian() * hippogryph.width,
                    hippogryph.posY + 0.5D + rng.nextDouble() * hippogryph.height,
                    hippogryph.posZ + rng.nextGaussian() * hippogryph.width,
                    rng.nextGaussian() * 0.02D,
                    rng.nextGaussian() * 0.02D,
                    rng.nextGaussian() * 0.02D);
        }

        if (world.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            world.spawnEntityInWorld(new EntityXPOrb(world,
                    hippogryph.posX, hippogryph.posY, hippogryph.posZ, rng.nextInt(7) + 1));
        }
    }
}
