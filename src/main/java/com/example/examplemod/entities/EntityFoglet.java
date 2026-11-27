package com.example.examplemod.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class EntityFoglet extends EntitySpider {

    private boolean isAgressive = false ;
    public int skin ;

    public EntityFoglet(World world) {
        super(world);
        setSize(1,1.5F);
        this.tasks.addTask(7, new EntityAIWander(this, 0.3));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.setSkin();
        this.tasks.addTask(0, new EntityAISwimming(this));
        //this.tasks.addTask(2, new AICastingApell());
        //this.tasks.addTask(3, new EntityFoglet.AIUseSpell());
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        this.tasks.addTask(4, new EntityAIAttackOnCollide(this,EntityVillager.class, 1.4, false));
        this.tasks.addTask(4, new EntityAIAttackOnCollide(this,EntityIronGolem.class, 1.4, false));
        this.tasks.addTask(5, new EntityAIFleeSun(this, 1.0D));
        this.tasks.addTask(6, new EntityAIMoveTowardsRestriction(this, 1.0D));
       // this.tasks.addTask(7, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityIronGolem.class, 0, true));
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5D);
    }

    public EntityFoglet(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);
    }

    public void setSkin() {

        skin = (int)(Math.random() * 2) ;

    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData iEntityLivingData) {
        return (IEntityLivingData) iEntityLivingData;
    }


    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }


    public int getSkin() {

        return skin ;

    }



    public boolean skinChooser() {

        if (Math.random() > 0.5) {

            return true ;

        }

        else {

            return false ;

        }


    }

    @Override
    protected boolean isAIEnabled() {

        return true;

    }

    @Override
    protected String getLivingSound() {
        return "examplemod:Foglet.ambient";
    }

    /**
     * Returns the sound this mob makes when it is hurt.
     */
    protected String getHurtSound() {
        return "examplemod:Foglet.hurt";
    }

    /**
     * Returns the sound this mob makes on death.
     */
    protected String getDeathSound() {
        return "examplemod:Foglet.death";
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.zombie.step", 0.15F, 1.0F);
    }




    public boolean getIsHanging() {

        return  (this.isOnLadder() && (this.worldObj.getBlock((int)this.posX,(int)this.posY+2,(int)this.posZ) != Blocks.air) && this.motionY == 0) ;
    }

    public boolean isAggressive() {

        return false ;
    }

    public boolean isSpellcastingC() {

        return false ;

    }

    public boolean getIsClimbing() {
        return  (this.isOnLadder() &&  this.motionY != 0) ;
    }
}
