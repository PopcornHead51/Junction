package com.example.examplemod.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class EntityUnburied extends EntityMob {

    private boolean isAggressive = false;
    private int attackTimer;
    protected int spellTicks;
    private boolean BirthAnimation;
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

    public EntityUnburied(World world) {
        super(world);
        setSize(1,1.95F);
        this.getNavigator().setBreakDoors(true);
        this.tasks.addTask(7, new EntityAIWander(this, 0.3));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this,1));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(6, new EntityAIMoveThroughVillage(this, 1, false));
        this.tasks.addTask(4, new EntityAIAttackOnCollide(this,EntityVillager.class, 1.4, false));
        this.tasks.addTask(4, new EntityAIAttackOnCollide(this, EntityIronGolem.class, 1.4, false));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
    //    this.tasks.addTask(6, new EntityAIFollowOwner(this, 1.0D, 10.0F, 2.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true)) ;
       // this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
    //    this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
     //   this.targetTasks.addTask(4, new AICopyOwnerTarget(this));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityIronGolem.class, 0, true));

//        this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
  //      this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
 /*     //  this.targetTasks.addTask(4, new AICopyOwnerTarget(this));
        this.targetTasks.addTask(5, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true, true, (p_210136_0_) -> {
            return !(this.getOwner() instanceof EntityPlayer);
        }));
        this.targetTasks.addTask(5, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true, true, (p_210136_0_) -> {
            return !(this.getOwner() instanceof EntityPlayer);
        }));**/
    }

    /**@Override
    public EntityAgeable createChild(EntityAgeable p_90011_1_) {
        return null;
    }
*/

    public EntityUnburied(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);
        BirthAnimation = true;
        this.setSize(1.0F, 1.95F);
        this.limitedLifeTicks = 100000;

    }

    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23000000417232513D);
//        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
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

    public boolean isSpellcasting()
    {
        return this.spellTicks > 0;

    }


    @SideOnly(Side.CLIENT)
    public int getSpellTicks()
    {
        return this.spellTicks;
    }

    protected boolean isCommandItem(Item itemIn) {
        return false;
    }
    @Override
    public void onUpdate()
    {
        Block block = this.worldObj.getBlock((int)this.posX, (int)this.posY - 1, (int)this.posZ);



        if (this.isSpellcasting()) {

            if (block.isOpaqueCube()) {
                if (worldObj.isRemote) {
                    for(int i = 0; i < 4; i++)
                        this.worldObj.spawnParticle("blockdust_" + Block.getIdFromBlock(block) + "_" + this.worldObj.getBlockMetadata((int)this.posX, (int)this.posY - 1, (int)this.posZ), this.posX + (double) (this.rand.nextFloat() * this.width * 2.0F) - (double) this.width, this.posY + (double) (this.rand.nextFloat() * this.width * 2.0F) - (double) this.width, this.posZ + (double) (this.rand.nextFloat() * this.width * 2.0F) - (double) this.width, this.rand.nextGaussian() * 0.02D, this.rand.nextGaussian() * 0.02D, this.rand.nextGaussian() * 0.02D);
                }
            }
            if (this.ticksExisted % 10 == 0) {
                this.worldObj.playSound(this.posX, this.posY, this.posZ, block.stepSound.getBreakSound(), 1F, 0.5F, false);
            }

            this.motionX = 0;
            this.motionY = 0;
            this.motionZ = 0;
        }

        super.onUpdate();
    }

   @Override
    public void onLivingUpdate()
    {
           if(this.BirthAnimation) {
            this.spellTicks = 20;
            this.worldObj.setEntityState(this, (byte)32);
            this.BirthAnimation = false;
        }

        if (this.attackTimer > 0) {
            --this.attackTimer;
        }

        if (this.spellTicks > 0) {
            --this.spellTicks;
        }
        /**
        if(this.limitedLifeTicks >= 0 && this.ticksExisted >= this.limitedLifeTicks) {

            this.playSound(this.getDeathSound(), this.getSoundVolume(), this.getSoundPitch());
            this.setDead();
        }*/

        if (this.worldObj.isDaytime() && !this.worldObj.isRemote && !this.isChild()) {
            float f = this.getBrightness(1.0F);

            if (f > 0.5F && this.rand.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && this.worldObj.canBlockSeeTheSky(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))) {
                boolean flag = true;
                ItemStack itemstack = this.getEquipmentInSlot(4);

                if (itemstack != null) {
                    if (itemstack.isItemStackDamageable()) {
                        itemstack.setItemDamage(itemstack.getItemDamageForDisplay() + this.rand.nextInt(2));

                        if (itemstack.getItemDamageForDisplay() >= itemstack.getMaxDamage()) {
                            this.renderBrokenItemStack(itemstack);
                            this.setCurrentItemOrArmor(4, (ItemStack)null);
                        }
                    }

                    flag = false;
                }

                if (flag) {
                    this.setFire(8);
                }
            }
        }

        super.onLivingUpdate();
    }

    protected void addRandomArmor() {
        super.addRandomArmor();

        if (this.rand.nextFloat() < (this.worldObj.difficultySetting == EnumDifficulty.HARD ? 0.05F : 0.01F)) {
            int i = this.rand.nextInt(3);

            if (i == 0) {
                this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
            } else {
                this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_shovel));
            }
        }
    }

    public boolean attackEntityFrom(DamageSource source, float amount)
    {
        return super.attackEntityFrom(source, amount);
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


    public boolean isAggressive()
    {
        return isAggressive;
    }

    public int getAttackTimer() {
        return this.attackTimer;
    }

    @Override
    protected boolean isAIEnabled() {

        return true;

    }

    public void setAttackTimer(int i) {
        this.attackTimer = i;
    }


    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id)
    {
        if (id == 32) {
            this.spellTicks = 20;
        }
        else if (id == 4)
        {
            this.attackTimer = 5;
        }
        else if (id == 11)
        {
            this.isAggressive = true;
        }
        else if (id == 34)
        {
            this.isAggressive = false;
        }
        else
        {
            super.handleHealthUpdate(id);
        }
    }

    public float getEyeHeight()
    {
        float f = 1.74F;

        if (this.isChild())
        {
            f = (float)((double)f - 0.81D);
        }

        return f;
    }

    class AICopyOwnerTarget extends EntityAITarget
    {
        public AICopyOwnerTarget(EntityCreature creature)
        {
            super(creature, false);
        }

        /**
         * Returns whether the EntityAIBase should begin execution.
         */
        /**   public boolean shouldExecute()
        {
            return EntityUnburied.this.getOwner() != null && EntityUnburied.this.getOwner() instanceof EntityLiving && ((EntityLiving) EntityUnburied.this.getOwner()).getAttackTarget() != null && this.isSuitableTarget(((EntityLiving) EntityUnburied.this.getOwner()).getAttackTarget(), false);
        } */

        @Override
        public boolean shouldExecute() {
            return true;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void startExecuting()
        {
           // EntityUnburied.this.setAttackTarget(((EntityLiving) EntityUnburied.this.getOwner()).getAttackTarget());
            super.startExecuting();
        }
    }

    protected String getLivingSound() {
        return "examplemod:unburied.ambient";
    }

    protected String getHurtSound() {
        return "examplemod:unburied.hurt";
    }

    protected String getDeathSound() {
        return "examplemod:unburied.death";
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.zombie.step", 0.15F, 1.0F);
    }

    public EnumCreatureAttribute getCreatureAttribute()
    {
        return EnumCreatureAttribute.UNDEAD;
    }

    protected Item getDropItem() {
        return Items.rotten_flesh;
    }

    protected void dropRareDrop(int p_70600_1_) {
        switch (this.rand.nextInt(3)) {
            case 0:
                this.dropItem(Items.iron_ingot, 1);
                break;
            case 1:
                this.dropItem(Items.carrot, 1);
                break;
            case 2:
                this.dropItem(Items.potato, 1);
        }
    }



 /**   @Override
    public String func_152113_b() {
        return null;
    }
*/

}
