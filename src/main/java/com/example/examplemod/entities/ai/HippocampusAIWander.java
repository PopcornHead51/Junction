package com.example.examplemod.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.passive.EntityTameable;

public class HippocampusAIWander extends EntityAIWander {

    private EntityCreature entityH;


    public HippocampusAIWander(EntityCreature creatureIn, double speedIn) {
        super(creatureIn, speedIn);
        this.entityH = creatureIn;
    }

    public boolean shouldExecute() {
        return !(entityH instanceof EntityTameable && ((EntityTameable) entityH).isSitting()) && !this.entityH.isInWater() && super.shouldExecute();
    }

    public boolean continueExecuting() {
        return !(entityH instanceof EntityTameable && ((EntityTameable) entityH).isSitting()) && !this.entityH.isInWater() && super.continueExecuting();
    }
}