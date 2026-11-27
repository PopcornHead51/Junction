package com.example.examplemod.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityLilSludge extends EntityMob {

    private boolean isAggressive = false;
    private int limitedLifeTicks;
    private int fire_aspect;
    private int sharpness;
    private int knockback;
    private int bane_of_arthropods;
    private int smite;
    private int lifesteal;
    private int poisonous;
    private int corrosive;
    private int unbreaking;


    public EntityLilSludge(World world) {
        super(world);
        this.setSize(0.7F, 1.0F);
        this.limitedLifeTicks = -1;
        this.initEntityAI();

    }

    public EntityLilSludge(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }

    protected void entityInit() {
        super.entityInit();
    }

    protected void initEntityAI()
    {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAILeapAtTarget(this, 0.4F));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.applyEntityAI();
    }

    protected void applyEntityAI()
    {
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true)) ;
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
      //  this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(0.0D);
    }

    public void setLimitedLife(int limitedLifeTicksIn)
    {
        this.limitedLifeTicks = limitedLifeTicksIn;
    }

    public float getBonusDamage(EntityLivingBase entityLivingBaseIn) {
        return (0.5f * this.sharpness + 0.5f)
                + (entityLivingBaseIn.getCreatureAttribute().equals(EnumCreatureAttribute.ARTHROPOD) ? (float)bane_of_arthropods * 2.5f : 0)
                + (entityLivingBaseIn.getCreatureAttribute().equals(EnumCreatureAttribute.UNDEAD) ? (float)smite * 2.5f : 0);
    }

    public int getLifestealLevel() {
        return this.lifesteal;
    }

    @Override
    public void onUpdate()
    {
        super.onUpdate();
    }

    @Override
    public void onLivingUpdate()
    {
     /**   if(this.limitedLifeTicks >= 0 && this.ticksExisted >= this.limitedLifeTicks) {
            if (!this.world.isRemote && this.world.getGameRules().getBoolean("showDeathMessages") && this.getOwner() instanceof EntityPlayerMP)
            {
                this.getOwner().sendMessage(SpawnUtil.TimeupDeathMessage(this));
            }
            this.playSound(this.getDeathSound(), this.getSoundVolume(), this.getSoundPitch());
            this.setDead();
        } */

        if (/**!Modconfig.SunScreen_Mode &&*/ !this.worldObj.isRemote && this.ticksExisted % 20 == 0 && !this.isWet())
        {
            int i = MathHelper.floor_double(this.posX);
            int j = MathHelper.floor_double(this.posY);
            int k = MathHelper.floor_double(this.posZ);

            if (this.worldObj.getBiomeGenForCoords(i, k).getFloatTemperature(i, j, k) > 1.0F) {
                this.attackEntityFrom(DamageSource.onFire, 1.0F);
            }
        }

        super.onLivingUpdate();
    }

    /**
     * Called when the entity is attacked.
     */
    public boolean attackEntityFrom(DamageSource source, float amount)
    {
        return super.attackEntityFrom(source, amount);
    }

   /** public boolean attackEntityAsMob(Entity entityIn)
    {
        boolean flag = super.attackEntityAsMob(entityIn);

        if (flag)
        {
            this.applyEnchantments(this, entityIn);

            if(entityIn instanceof EntityLivingBase) {
                if(this.fire_aspect > 0)
                    entityIn.setFire((this.fire_aspect * 4) - 1);

                if(this.knockback > 0)
                    ((EntityLivingBase)entityIn).knockBack(this, (float)this.knockback * 0.5F, (this.posX - entityIn.posX)/this.getDistance(entityIn), (this.posZ - entityIn.posZ)/this.getDistance(entityIn));

                if(this.bane_of_arthropods > 0 && (((EntityLivingBase) entityIn).getCreatureAttribute().equals(EnumCreatureAttribute.ARTHROPOD))) {
                    int i = 20 + this.rand.nextInt(10 * bane_of_arthropods);
                    ((EntityLivingBase)entityIn).addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, i, 3));
                }

                if(this.poisonous > 0)
                    ((EntityLivingBase)entityIn).addPotionEffect(new PotionEffect(MobEffects.POISON, 8*20, this.poisonous - 1));

                if(this.corrosive > 0)
                    ((EntityLivingBase)entityIn).addPotionEffect(new PotionEffect(ModMobEffects.CORRODED, 4*20, this.corrosive - 1));
            }
        }

        return flag;
    } */

   protected void updateAITasks()
   {
       super.updateAITasks();
       if(this.getAttackTarget() != null)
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

    public boolean isChild() {
        return true;
    }

    public float getEyeHeight()
    {
        return 0.6F;
    }

    protected String getLivingSound() {
        return "examplemod:sludgeling.ambient";
    }

    protected String getHurtSound() {
        return "examplemod:sludgeling.hurt";
    }

    protected String getDeathSound() {
        return "examplemod:sludgeling.death";
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.zombie.step", 0.15F, 1.0F);
    }

    @Override
    protected boolean isAIEnabled() {

        return true;

    }

    public void readEntityFromNBT(NBTTagCompound compound)
    {
        super.readEntityFromNBT(compound);
        this.setLimitedLife(compound.getInteger("LifeTicks"));
        this.fire_aspect = compound.getInteger("fire_aspect");
        this.sharpness = compound.getInteger("sharpness");
        this.knockback = compound.getInteger("knockback");
        this.bane_of_arthropods = compound.getInteger("bane_of_arthropods");
        this.smite = compound.getInteger("fire_aspect");
        this.lifesteal = compound.getInteger("lifesteal");
        this.poisonous = compound.getInteger("poisonous");
        this.corrosive = compound.getInteger("corrosive");
        this.unbreaking = compound.getInteger("unbreaking");
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20 + ((float)this.unbreaking * 2.0F));
    }

    public void writeEntityToNBT(NBTTagCompound compound)
    {
        super.writeEntityToNBT(compound);
        compound.setInteger("LifeTicks", this.limitedLifeTicks - this.ticksExisted);
        compound.setInteger("fire_aspect", this.fire_aspect);
        compound.setInteger("sharpness", this.sharpness);
        compound.setInteger("knockback", this.knockback);
        compound.setInteger("bane_of_arthropods", this.bane_of_arthropods);
        compound.setInteger("smite", this.smite);
        compound.setInteger("lifesteal", this.lifesteal);
        compound.setInteger("poisonous", this.poisonous);
        compound.setInteger("corrosive", this.corrosive);
        compound.setInteger("unbreaking", this.unbreaking);
    }

    public EnumCreatureAttribute getCreatureAttribute()
    {
        return EnumCreatureAttribute.UNDEAD;
    }




}
