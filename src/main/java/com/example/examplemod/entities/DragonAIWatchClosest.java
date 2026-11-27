package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIWatchClosest;

public class DragonAIWatchClosest extends EntityAIWatchClosest {

    private final EntityDragonBase dragon;

    public DragonAIWatchClosest(EntityDragonBase dragon, Class<? extends Entity> watchTargetClass, float maxDistance) {
        super(dragon, watchTargetClass, maxDistance);
        this.dragon = dragon;
    }

    @Override
    public boolean shouldExecute() {
        if (!dragon.canMove() || dragon.getAnimation() == EntityDragonBase.ANIMATION_SHAKEPREY) return false;
        return super.shouldExecute();
    }
}