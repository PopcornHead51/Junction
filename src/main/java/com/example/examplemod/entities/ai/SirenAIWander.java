package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntitySiren;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIWander;

public class SirenAIWander extends EntityAIWander {

    // Store the creature reference since the parent's entity field is private.
    private final EntityCreature creature;

    public SirenAIWander(EntityCreature creatureIn, double speedIn) {
        super(creatureIn, speedIn);
        this.creature = creatureIn;
    }

    @Override
    public boolean shouldExecute() {
        // Cast the creature to EntitySiren to access isSinging().
        return !this.creature.isInWater() && !((EntitySiren)this.creature).isSinging() && super.shouldExecute();
    }

    @Override
    public boolean continueExecuting() {
        return !this.creature.isInWater() && !((EntitySiren)this.creature).isSinging() && super.continueExecuting();
    }
}
