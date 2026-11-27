package com.example.examplemod.effect;

import com.sun.javafx.geom.Vec3d;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

public class MobEffectFear extends MobEffectMod {

    public MobEffectFear() {
        super(26,"fear", true, 205, 90, 30);
    }

    @Override
    public void performEffect(EntityLivingBase entityLivingBaseIn, int amplifier) {
        if(entityLivingBaseIn instanceof EntityCreature) {
            EntityCreature mob = ((EntityCreature) entityLivingBaseIn);
            Vec3 vec = RandomPositionGenerator.findRandomTarget(mob, 20, 5);
            mob.setAttackTarget(null);
            mob.setRevengeTarget(null);
            if(vec != null) {
                mob.getNavigator().tryMoveToXYZ(vec.xCoord, vec.yCoord, vec.zCoord, 1.35D);
            }
        }
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        int i = 10;
        if (i > 0) {
            return duration % i == 0;
        } else {
            return true;
        }
    }
}