package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityGorilla extends EntityAnimal {

    int skin = 0 ;

    public EntityGorilla(World p_i1738_1_) {
        super(p_i1738_1_);
        setSize(1.5F, 1.5F);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIPanic(this, 1.25D));
        this.tasks.addTask(2, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(3, new EntityAITempt(this, 1.1D, ExampleMod.bannana, false));
        this.tasks.addTask(4, new EntityAIFollowParent(this, 1.1D));
        this.tasks.addTask(5, new EntityAIEatLeaves(this));
        this.tasks.addTask(6, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
    }

    @Override
    public EntityAgeable createChild(EntityAgeable p_90011_1_) {
        return new EntityGorilla(this.worldObj);
    }

    public EntityGorilla(World world, double x, float y, double z) {
        this(world) ;
        setPosition(x,y,z);
    }

    protected void dropFewItems(boolean p_70628_1_, int p_70628_2_) {

            this.entityDropItem(new ItemStack(ExampleMod.bannana), 0.0F);

    }

    protected Item getDropItem() {
        return (ExampleMod.bannana);
    }

    protected String getLivingSound() {
        return "examplemod:Gorilla.ambient";
    }

    protected String getHurtSound() {
        return "examplemod:Gorilla.hurt";
    }

    protected String getDeathSound() {
        return "examplemod:Gorilla.hurt";
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.pig.step", 0.15F, 1.0F);
    }


    public int getSkin(EntityGorilla gorilla) {

        if ("Funky".equals(gorilla.getCustomNameTag())){

            skin = 1 ;
        } else if ("Funky Kong".equals(gorilla.getCustomNameTag())) {

            skin = 1;

        }else if ("FUNKY".equals(gorilla.getCustomNameTag())) {

            skin = 1;

        } else if ("FUNKY KONG".equals(gorilla.getCustomNameTag())) {

            skin = 1;

        }else if ("DK".equals(gorilla.getCustomNameTag())) {

            skin = 2 ;

        }else if ("Donkey Kong".equals(gorilla.getCustomNameTag())) {

            skin = 2 ;

        }else if ("DONKEY KONG".equals(gorilla.getCustomNameTag())) {

            skin = 2 ;

        }else if ("DONKEYKONGA".equals(gorilla.getCustomNameTag())) {

            skin = 2 ;

        }else if ("DONKEY KONGA".equals(gorilla.getCustomNameTag())) {

            skin = 2 ;

        }else if ("Donkey Konga".equals(gorilla.getCustomNameTag())) {

            skin = 2 ;

        }else if ("Harambe".equals(gorilla.getCustomNameTag())) {

            skin = 3 ;

        }
        return skin ;
    }




    }

     class EntityAIEatLeaves extends EntityAIBase{
         private EntityLiving field_151500_b;
         private World field_151501_c;
         int field_151502_a;

         public EntityAIEatLeaves(EntityLiving p_i45314_1_) {
             this.field_151500_b = p_i45314_1_;
             this.field_151501_c = p_i45314_1_.worldObj;
             this.setMutexBits(7);
         }

         /**
          * Returns whether the EntityAIBase should begin execution.
          */
         public boolean shouldExecute() {
             if (this.field_151500_b.getRNG().nextInt(this.field_151500_b.isChild() ? 50 : 1000) != 0) {
                 return false;
             } else {
                 int i = MathHelper.floor_double(this.field_151500_b.posX);
                 int j = MathHelper.floor_double(this.field_151500_b.posY);
                 int k = MathHelper.floor_double(this.field_151500_b.posZ);
                 return this.field_151501_c.getBlock(i, j, k) == Blocks.leaves && this.field_151501_c.getBlockMetadata(i, j, k) == 1 ? true : this.field_151501_c.getBlock(i, j - 1, k) == Blocks.leaves;
             }
         }

         /**
          * Execute a one shot task or start executing a continuous task
          */
         public void startExecuting() {
             this.field_151502_a = 40;
             this.field_151501_c.setEntityState(this.field_151500_b, (byte)10);
             this.field_151500_b.getNavigator().clearPathEntity();
         }

         /**
          * Resets the task
          */
         public void resetTask() {
             this.field_151502_a = 0;
         }

         /**
          * Returns whether an in-progress EntityAIBase should continue executing
          */
         public boolean continueExecuting() {
             return this.field_151502_a > 0;
         }

         public int func_151499_f() {
             return this.field_151502_a;
         }

         /**
          * Updates the task
          */
         public void updateTask() {
             this.field_151502_a = Math.max(0, this.field_151502_a - 1);

             if (this.field_151502_a == 4) {
                 int i = MathHelper.floor_double(this.field_151500_b.posX);
                 int j = MathHelper.floor_double(this.field_151500_b.posY);
                 int k = MathHelper.floor_double(this.field_151500_b.posZ);

                 if (this.field_151501_c.getBlock(i, j, k) == Blocks.leaves) {
                     if (this.field_151501_c.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
                         this.field_151501_c.func_147480_a(i, j, k, false);
                     }

                     this.field_151500_b.eatGrassBonus();
                 } else if (this.field_151501_c.getBlock(i, j - 1, k) == Blocks.leaves) {
                     if (this.field_151501_c.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
                         this.field_151501_c.playAuxSFX(2001, i, j - 1, k, Block.getIdFromBlock(Blocks.leaves));
                         this.field_151501_c.setBlock(i, j - 1, k, Blocks.air, 0, 2);
                     }

                     this.field_151500_b.eatGrassBonus();
                 }
             }
         }
     }




