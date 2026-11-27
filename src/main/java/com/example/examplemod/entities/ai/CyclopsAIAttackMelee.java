package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityCyclops;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;

public class CyclopsAIAttackMelee extends EntityAIAttackOnCollide {

    private final EntityCyclops cyclops;
    private int attackTick;

    public CyclopsAIAttackMelee(EntityCyclops creature, double speedIn, boolean useLongMemory) {
        // In 1.7.10, EntityAIAttackOnCollide expects the attacking entity, the target class,
        // the movement speed, and a boolean for long memory.
        super(creature, EntityLivingBase.class, speedIn, useLongMemory);
        this.cyclops = creature;
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.cyclops.getAttackTarget();
        if (target == null) {
            return;
        }

        // Calculate squared distance using the cyclops reference rather than the base class' attacker.
        double distanceSq = this.cyclops.getDistanceSqToEntity(target);
        double attackReach = this.getAttackReach(target);

        // If the cyclops is blinded and the target is far away (squared distance >= 36), cancel the attack.
        if (isCyclopsBlinded() && distanceSq >= 36D) {
            this.resetTask();
            return;
        }

        // Decrement the attack cooldown counter if greater than zero.
        if (attackTick > 0) {
            attackTick--;
        }

        // If within attack range and cooldown has elapsed, perform the attack.
        if (distanceSq <= attackReach && attackTick <= 0) {
            attackTick = 20; // Reset attack cooldown.
            // In 1.7.10, swingItem() is used instead of swingArm(EnumHand.MAIN_HAND)
            this.cyclops.swingItem();
            this.cyclops.attackEntityAsMob(target);
        }
    }

    private boolean isCyclopsBlinded() {
        return this.cyclops.isBlinded();
    }

    protected double getAttackReach(EntityLivingBase attackTarget) {
        // Calculate attack reach based on the widths of the cyclops and the target.
        return (this.cyclops.width * 2.0F * this.cyclops.width * 2.0F + attackTarget.width);
    }
}
