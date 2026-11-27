package com.example.examplemod.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityWeta extends EntityMob {

    private boolean isAggressive = false;
    private int attackTimer = 0;
    private EntityAIEatCrops DestroyCrops;

    public EntityWeta(World worldIn) {
        super(worldIn);
        this.setSize(0.8F, 0.5F);
        this.experienceValue = 1;
        initEntityAI();
    }

    public EntityWeta(World world, double v, float v1, double v2) {

        this(world) ;

        setPosition(v, v1, v2);

    }

    protected void initEntityAI()
    {
        this.DestroyCrops = new EntityAIEatCrops(this);

        this.tasks.addTask(1, new EntityAISwimming(this));
        //this.tasks.addTask(2, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(3, new EntityAILeapAtTarget(this, 0.4F));
        //this.tasks.addTask(3, new EntityAITempt(this, 1.0D, FishItems.CANEPORK, false));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        this.tasks.addTask(5, this.DestroyCrops);
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(6, new EntityAILookIdle(this));
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(12);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.8D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0D);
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

    public boolean attackEntityAsMob(Entity entityIn)
    {
        if (super.attackEntityAsMob(entityIn))
        {
            this.attackTimer = 5;
            this.worldObj.setEntityState(this, (byte)4);
            //this.applyEnchantments(this, entityIn);

            return true;
        }
        else
        {
            return false;
        }
    }

    @Override
    public void onLivingUpdate() {
        if (this.attackTimer > 0) {
            --this.attackTimer;
        }

        super.onLivingUpdate();
    }


    public boolean isAggressive() {
        return isAggressive;
    }

    public int getAttackTimer() {
        return this.attackTimer;
    }

    public void setAttackTimer(int i) {
        this.attackTimer = i;
    }

    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id)
    {
        if (id == 4)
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
        }
    }

    @Override
    public float getEyeHeight()
    {
        return 0.1F;
    }

    protected String getLivingSound() {
        return "examplemod:weta.ambient";
    }

    protected String getHurtSound() {
        return "examplemod:weta.hurt";
    }

    protected String getDeathSound() {
        return "examplemod:weta.death";
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.spider.step", 0.15F, 1.0F);
    }


}


class EntityAIEatCrops extends EntityAIBase
{
    private EntityWeta field_151500_b;
    private World field_151501_c;
    private static final String __OBFID = "CL_00001582";

    public EntityAIEatCrops(EntityWeta p_i45314_1_)
    {
        this.field_151500_b = p_i45314_1_;
        this.field_151501_c = p_i45314_1_.worldObj;
        this.setMutexBits(7);
    }

    /**
     * Returns whether the EntityAIBase should begin execution.
     */
    public boolean shouldExecute()
    {
        if (this.field_151500_b.getRNG().nextInt(25) != 0)
        {
            return false;
        }
        else
        {
            {
                int i = MathHelper.floor_double(this.field_151500_b.posX);
                int j = MathHelper.floor_double(this.field_151500_b.posY);
                int k = MathHelper.floor_double(this.field_151500_b.posZ);
                return this.field_151501_c.getBlock(i, j - 1, k) == Blocks.farmland;
            }

        }
    }

    /**
     * Execute a one shot task or start executing a continuous task
     */
    public void startExecuting()
    {
        this.field_151501_c.setEntityState(this.field_151500_b, (byte)10);
        this.field_151500_b.getNavigator().clearPathEntity();
    }

    /**
     * Resets the task
     */
    public void resetTask()
    {
    }

    /**
     * Returns whether an in-progress EntityAIBase should continue executing
     */
    public boolean continueExecuting()
    {
        return false;
    }

    /**
     * Updates the task
     */
    public void updateTask()
    {
        int i = MathHelper.floor_double(this.field_151500_b.posX);
        int j = MathHelper.floor_double(this.field_151500_b.posY);
        int k = MathHelper.floor_double(this.field_151500_b.posZ);

        if (this.field_151501_c.getBlock(i, j - 1, k) == Blocks.farmland && this.field_151501_c.getBlock(i, j, k) instanceof IGrowable)
        {
            if (this.field_151501_c.getGameRules().getGameRuleBooleanValue("mobGriefing"))
            {
                this.field_151501_c.playAuxSFX(2001, i, j , k, Block.getIdFromBlock(Blocks.grass));
                this.field_151501_c.setBlock(i, j, k, Blocks.air, 0, 2);
                this.field_151501_c.setBlock(i, j - 1, k, Blocks.dirt, 0, 2);
            }
        }
    }
}