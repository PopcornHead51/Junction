package com.example.examplemod.entities;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.world.World;

public class EntityHuman extends EntityTameable {


    public EntityHuman(World world) {
        super(world);
        this.getNavigator().setBreakDoors(true);
        setSize(1,2);
        preventEntitySpawning = true ;
        this.tasks.addTask(0,new EntityAIWander(this,0.5));
        this.tasks.addTask(1, new EntityAIPanic(this,0.4));
        this.tasks.addTask(1, new EntityAITempt(this, 1.0, Items.melon, false));
        this.tasks.addTask(2, new EntityAIMoveIndoors(this));
        this.tasks.addTask(3, new EntityAIFollowParent(this, 1.1));
        this.tasks.addTask(4, new EntityAIOpenDoor(this, true));
    }

    public EntityHuman(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }

    public boolean isAIEnabled(){

        return true;

    }

    @Override
    public EntityAgeable createChild(EntityAgeable entity) {
        return new EntityHuman(worldObj);
    }

    protected String getLivingSound() {
        return "examplemod:Brotha.ambient";
    }

    protected String getHurtSound() {
        return "examplemod:Brotha.ambient";
    }

}

