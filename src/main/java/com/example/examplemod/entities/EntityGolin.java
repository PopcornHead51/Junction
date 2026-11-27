package com.example.examplemod.entities;

import com.example.examplemod.item.GoblinMace;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.World;
import net.minecraft.entity.SharedMonsterAttributes ;
import net.minecraft.entity.monster.EntityZombie ;
import net.minecraftforge.client.event.sound.SoundEvent;

import javax.annotation.Nullable;


public class EntityGolin extends EntityMob {

    private boolean isAgressive = false ;

    public EntityGolin(World world) {
        super(world);
        setSize(1.0F,1.6F);
        this.tasks.addTask(7, new EntityAIWander(this, 0.3));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this,1));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this,EntityPlayer.class, 1.4, false));
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(6, new EntityAIMoveThroughVillage(this, 1, false));
        this.tasks.addTask(4, new EntityAIAttackOnCollide(this,EntityVillager.class, 1.4, false));
        this.tasks.addTask(4, new EntityAIAttackOnCollide(this,EntityIronGolem.class, 1.4, false));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true)) ;
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityIronGolem.class, 0, true));

        this.setCurrentItemOrArmor(0, new ItemStack(ExampleMod.goblinMace));
        this.equipmentDropChances[0] = 0.05F;

    }


    public EntityGolin(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }


    @Override
    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();


        // standard attributes registered to EntityLivingBase

        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23000000417232513D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(35.0D);

        // need to register any additional attributes
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
    }

    protected String getLivingSound() {
        return "mob.villager.idle";
    }


    protected String getHurtSound() {
        return "mob.villager.hit";
    }


    protected String getDeathSound() {
        return "mob.villager.death";
    }



    protected float getSoundPitch() {
    return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 2.0F;
}



        @Override
    protected boolean isAIEnabled() {

        return true;

    }



}

