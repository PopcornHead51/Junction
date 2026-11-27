package com.example.examplemod.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class EntityPingu extends EntityMob {

    private boolean isAggressive = false;
    private boolean HPbelow30 = false;
    private boolean HPbelow50 = false;

    private static final UUID field_110189_bq = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final AttributeModifier field_110190_br = (new AttributeModifier(field_110189_bq, "Attacking speed boost", 0.45D, 0)).setSaved(false);
    /** Above zero if this PigZombie is Angry. */
    private int angerLevel;
    /** A random delay until this PigZombie next makes a sound. */
    private int randomSoundDelay;
    private Entity field_110191_bu;

    public EntityPingu(World p_i1738_1_) {
        super(p_i1738_1_);
        this.setSize(0.5F, 0.8F);
        initEntityAI();
    }

    public EntityPingu(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }

    protected void initEntityAI()
    {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 2.0D, false));
        this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.applyEntityAI();
    }

    protected void applyEntityAI()
    {
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
        //this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(20.0D);
        //this.getEntityAttribute(SWIM_SPEED).setBaseValue(0.25D);
    }

    public boolean canBreatheUnderwater()
    {
        return true;
    }

    @Override
    public void onUpdate()
    {

        if (this.field_110191_bu != this.entityToAttack && !this.worldObj.isRemote) {
            IAttributeInstance iattributeinstance = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            iattributeinstance.removeModifier(field_110190_br);

            if (this.entityToAttack != null) {
                iattributeinstance.applyModifier(field_110190_br);
            }
        }

        this.field_110191_bu = this.entityToAttack;

        if (this.randomSoundDelay > 0 && --this.randomSoundDelay == 0) {
            this.playSound("examplemod:pingu.hurt", this.getSoundVolume() * 2.0F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) * 1.8F);
        }

        super.onUpdate();
    }

    public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
        super.writeEntityToNBT(p_70014_1_);
        p_70014_1_.setShort("Anger", (short)this.angerLevel);
    }

    public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
        super.readEntityFromNBT(p_70037_1_);
        this.angerLevel = p_70037_1_.getShort("Anger");
    }

    protected Entity findPlayerToAttack() {
        return this.angerLevel == 0 ? null : super.findPlayerToAttack();
    }

    public boolean attackEntityFrom(DamageSource p_70097_1_, float p_70097_2_) {
        if (this.isEntityInvulnerable()) {
            return false;
        } else {
            Entity entity = p_70097_1_.getEntity();

            if (entity instanceof EntityPlayer) {
                List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(32.0D, 32.0D, 32.0D));

                for (int i = 0; i < list.size(); ++i) {
                    Entity entity1 = (Entity) list.get(i);

                    if (entity1 instanceof EntityPingu) {
                        EntityPingu entitypigzombie = (EntityPingu) entity1;
                        entitypigzombie.becomeAngryAt(entity);
                    }
                }

                this.becomeAngryAt(entity);
            }

            return super.attackEntityFrom(p_70097_1_, p_70097_2_);
        }
    }

    private void becomeAngryAt(Entity p_70835_1_) {
        this.entityToAttack = p_70835_1_;
        this.angerLevel = 400 + this.rand.nextInt(400);
        this.randomSoundDelay = this.rand.nextInt(40);
    }

    @Override
    public void onLivingUpdate()
    {
        if (/**!Modconfig.SunScreen_Mode &&*/ !this.worldObj.isRemote && this.ticksExisted % 20 == 0 && !this.isWet())
        {
            int i = MathHelper.floor_double(this.posX);
            int j = MathHelper.floor_double(this.posY);
            int k = MathHelper.floor_double(this.posZ);

            if (this.worldObj.getBiomeGenForCoords(i, k).getFloatTemperature(i, j, k) > 1.0F) {
                this.attackEntityFrom(DamageSource.onFire, 1.0F);
            }
        }
/**
        if(this.getHealth() < this.getMaxHealth() * 0.3F && !this.HPbelow30) {
            if (/**this.isServerWorld() &&*/ //!this.isBurning()) {
            //    this.playSound(Blocks.glass.stepSound.getBreakSound(), 1F, 1.0F);
                /**if (Modconfig.Pingu_Extra_Ice) {
                    int chance = rand.nextInt(2) + 1;
                    for (int amount = 0; amount < chance; ++amount)
                        entityDropItem(new ItemStack(FishItems.SHATTERED_ICE), 0.0F);
                }*/
    /**        }
            this.HPbelow30 = true;
        }
        else if(this.getHealth() < this.getMaxHealth() * 0.5F && !this.HPbelow50) {
            if (/**this.isServerWorld() && *///!this.isBurning()) {
    //            this.playSound(Blocks.glass.stepSound.getBreakSound(), 1F, 1.0F);
                /**  if (Modconfig.Pingu_Extra_Ice) {
                    int chance = rand.nextInt(2) + 1;
                    for (int amount = 0; amount < chance; ++amount)
                        entityDropItem(new ItemStack(FishItems.SHATTERED_ICE), 0.0F);
                } */
       /**     }
            this.HPbelow50 = true;
        }
        else if(this.getHealth() >= this.getMaxHealth() * 0.5F && this.HPbelow30 && this.HPbelow50) {
            this.HPbelow30 = false;
            this.HPbelow50 = false;
        }*/

        if(this.recentlyHit == 0 && this.isWet() && this.rand.nextInt(50) < 2)
            this.heal(0.5F);

        super.onLivingUpdate();
    }


    public boolean attackEntityAsMob(Entity p_70652_1_) {
        boolean flag = super.attackEntityAsMob(p_70652_1_);

        if (flag) {
            int i = this.worldObj.difficultySetting.getDifficultyId();

            if (this.getHeldItem() == null && this.isBurning() && this.rand.nextFloat() < (float)i * 0.3F) {
                p_70652_1_.setFire(2 * i);
            }
        }

        return flag;
    }


    protected void updateAITasks()
    {
        super.updateAITasks();
        if(this.getAttackTarget() != null && !this.getAttackTarget().isDead)
        {
            isAggressive = true;
            this.worldObj.setEntityState(this, (byte)11);
        }
        else
        {
            isAggressive = false;
            this.worldObj.setEntityState(this, (byte)34);
        }
    }

    @SideOnly(Side.CLIENT)
    public boolean isAggressive()
    {
        return isAggressive;
    }

    public float getEyeHeight()
    {
        return this.height * 0.8F;
    }

    public EnumCreatureAttribute getCreatureAttribute()
    {
        return EnumCreatureAttribute.UNDEAD;
    }

    protected String getLivingSound() {
        return "examplemod:pingu.ambient";
    }

    protected String getHurtSound() {
        return "examplemod:pingu.hurt";
    }

    protected String getDeathSound() {
        return "examplemod:pingu.death";
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.chicken.step", 0.15F, 1.0F);
    }

}
