package com.example.examplemod.entities;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.init.Items;
import net.minecraft.world.World;

public class EntitySludgeLord extends EntityAnimal {


    public EntitySludgeLord(World world) {
        super(world);
        setSize(1,1);
        this.tasks.addTask(0, new EntityAIWander(this,0.5));
        this.tasks.addTask(1, new EntityAIPanic(this,1));
        this.tasks.addTask(2, new EntityAITempt(this, 1, Items.diamond, false));
        this.tasks.addTask(3, new EntityAIFollowParent(this,0.5));
    }

    public EntitySludgeLord(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }

    @Override
    public EntityAgeable createChild(EntityAgeable entity) {

        return new EntitySludgeLord(worldObj);
    }

    @Override
    protected boolean isAIEnabled() {

        return true;

    }
}
