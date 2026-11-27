package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityDeathWorm;
import net.minecraft.entity.ai.EntityAIWander;

public class DeathWormAIWander extends EntityAIWander {

    private final EntityDeathWorm worm;

    public DeathWormAIWander(EntityDeathWorm creatureIn, double speedIn) {
        super(creatureIn, speedIn);
        this.worm = creatureIn;
    }

    public boolean shouldExecute() {
        return !worm.isInSand() && super.shouldExecute();
    }

    public boolean continueExecuting() {
        return !worm.isInSand() && super.continueExecuting();
    }
}