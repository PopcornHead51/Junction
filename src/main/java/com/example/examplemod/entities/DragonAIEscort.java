package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

public class DragonAIEscort extends EntityAIBase {

    private final EntityDragonBase dragon;
    private final double movementSpeed;

    public DragonAIEscort(EntityDragonBase dragon, double movementSpeed) {
        this.dragon = dragon;
        this.movementSpeed = movementSpeed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return dragon.canMove() && dragon.getAttackTarget() == null
                && dragon.getOwner() != null && dragon.getCommand() == 2;
    }

    @Override
    public boolean continueExecuting() {
        EntityPlayer owner = dragon.getOwner();
        if (owner == null || !owner.isEntityAlive()) return false;
        return dragon.canMove() && dragon.getAttackTarget() == null
                && (dragon.getDistanceToEntity(owner) > 15 || !dragon.getNavigator().noPath());
    }

    @Override
    public void updateTask() {
        EntityPlayer owner = dragon.getOwner();
        if (owner == null) return;
        double dist = dragon.getDistanceToEntity(owner);
        if (dist > dragon.boundingBox.getAverageEdgeLength()
                && (!dragon.isFlying() && !dragon.isHovering() || !dragon.isAllowedToTriggerFlight())) {
            dragon.getNavigator().tryMoveToEntityLiving(owner, movementSpeed);
        }
        if ((dist > 30 || owner.posY - dragon.posY > 8)
                && !dragon.isFlying() && !dragon.isHovering() && dragon.isAllowedToTriggerFlight()) {
            dragon.setHovering(true);
            dragon.setSleeping(false);
            dragon.setSitting(false);
            dragon.flyTicks = 0;
        }
    }
}