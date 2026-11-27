package com.example.examplemod.entities;

import javax.annotation.Nullable;


import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.MathHelper.MathHelper;
import com.example.examplemod.effect.ModMobEffects;
import com.example.examplemod.entities.ai.EntityAIPickupMeat;
import com.google.common.base.Predicate;

import com.sun.javafx.geom.Vec3d;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.event.sound.SoundEvent;


public class EntityWendigo extends EntityMob implements IAggressive {

    public static final int POUNCING = 27;
    public boolean SUNSCREEN_MODE = true;
    public boolean WENDIGO_ANIMAL_ATTACK = true;
    public boolean Wendigo_Spawn_Underground = false;
    public double Wendigo_Health = 60D;
    public double Wendigo_Attack = 8;
    public boolean Wendigo_KeepDistance = true;
    public double Wendigo_Attack_Volume = 4;


  //  private static final DataParameter<Boolean> POUNCING = EntityDataManager.<Boolean>createKey(EntityWendigo.class, DataSerializers.BOOLEAN);
    private boolean isAggressive = false;
    private int attackTimer;
    private EntityAIAvoidEntity avoid;
    private boolean isAvoiding;

    /**
     * set the Cooldown to pounce attack
     */
    private int jumpTimer;
    /**
     * 4: Attack with both hands 5: right hand 6: left hand
     */
    public byte AttackStance;

    public EntityWendigo(World worldIn) {
        super(worldIn);
        this.setSize(1.6F, 2.6F);
        this.experienceValue = 20;
        this.isAvoiding = false;
    }

    public EntityWendigo(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v,v1,v2);
        initEntityAI();
    }

    protected void initEntityAI() {
        this.avoid = new EntityAIAvoidEntity(this, EntityPlayer.class, 30.0F, 2.0D, 2.0D);

        this.tasks.addTask(0, new EntityAISwimming(this));
        if (SUNSCREEN_MODE) this.tasks.addTask(1, new EntityAIFleeSun(this, 2.0D));
        this.tasks.addTask(2, new EntityAILeapAtTarget(this, 0.4F));
        this.tasks.addTask(2, new AIWendigoLeapAtTarget(this, 0.7F));
        this.tasks.addTask(3,new EntityAIAttackOnCollide(this, EntityPlayer.class,1.2D,false));
        this.tasks.addTask(5, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.applyEntityAI();
    }

    protected void applyEntityAI() {
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAIPickupMeat(this, EntityItem.class, true));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        if (WENDIGO_ANIMAL_ATTACK)
            this.targetTasks.addTask(5, new EntityAINearestAttackableTarget(this, EntityAgeable.class, 0, true));
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(60);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(35.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(Wendigo_Attack);
     //   this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(6.0D);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.5D);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (Wendigo_Spawn_Underground) {
            return SpawnUtil.isAllowedDimension(this.dimension) && super.getCanSpawnHere() && this.worldObj.canBlockSeeTheSky((int)this.posX,(int) this.posY, (int) this.posZ);
        }

        return SpawnUtil.isAllowedDimension(this.dimension) && super.getCanSpawnHere();
    }

    protected void entityInit() {
        super.entityInit();

        if (this.dataWatcher == null) {
            this.dataWatcher = new DataWatcher(this);
        }

        this.dataWatcher.addObject(POUNCING, (byte)0);
    }

    /**
     * Will return how many at most can spawn in a chunk at once.
     */
    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public double getMountedYOffset() {
        return -0.85D;
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();



        EntityLivingBase target = (EntityLivingBase) this.getEntityToAttack();

        System.out.println(jumpTimer);


        if (this.attackTimer > 0) {
            --this.attackTimer;
        }

        if (this.jumpTimer > 0) {
            --this.jumpTimer;
        }

        if (this.isPouncing() && this.onGround) {
            this.setPouncing(false);
        }

        if (!this.worldObj.isRemote) {
            if (target != null && this.getDistanceSqToEntity(target) < 4D && this.getAttackTimer() == 10 && this.deathTime <= 0 && this.canEntityBeSeen(target)) {
                boolean flag = false;

                if (this.AttackStance == (byte) 4) {
                    flag = this.getEntityToAttack().attackEntityFrom(DamageSource.causeMobDamage(this), (float) this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.attackDamage).getAttributeValue() * 1.5F);
                    if (target instanceof EntityPlayer) {}
                        //((EntityPlayer) target).disableShield(true);
                } else
                    flag = this.getEntityToAttack().attackEntityFrom(DamageSource.causeMobDamage(this), (float) this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.attackDamage).getAttributeValue());

                if (flag) {
                    float f = this.worldObj.difficultySetting.getDifficultyId(); // 0–3
                    if (this.getHeldItem()==null&& this.isBurning() && this.rand.nextFloat() < f * 0.3F) {
                        this.getEntityToAttack().setFire(2 * (int) f);
                    }

                    if (target instanceof EntityLivingBase) {
                        ((EntityLivingBase) this.getEntityToAttack()).addPotionEffect(new PotionEffect(Potion.hunger.id, 7 * 20 * (int) f, 4));
                    }
                }
            }
        }
    }

    public boolean attackEntityAsMob(Entity entityIn) {
        this.attackTimer = 20;
        this.AttackStance = (byte) (4 + this.rand.nextInt(3));
        this.worldObj.setEntityState(this, this.AttackStance);

        return true;
    }

    /**
     * Called when the entity is attacked.
     */
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.isFireDamage())
            return super.attackEntityFrom(source, 2.0F * amount);
        return super.attackEntityFrom(source, amount);
    }

    protected void updateAITasks() {
        super.updateAITasks();
        if (this.getEntityToAttack() != null) {
            isAggressive = true;
            this.worldObj.setEntityState(this, (byte) 11);
        } else {
            isAggressive = false;
            this.worldObj.setEntityState(this, (byte) 34);
        }

        if (Wendigo_KeepDistance) {
            if (this.worldObj.isDaytime()) {
                if (this.getEntityToAttack() == null && !this.isAvoiding) {
                    this.targetTasks.addTask(2, this.avoid);
                    this.isAvoiding = true;
                }
            } else if (this.isAvoiding) {
                this.targetTasks.removeTask(this.avoid);
                this.isAvoiding = false;
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public boolean isAggressive() {
        return isAggressive;
    }

    /**
     * Called only once on an entity when first time spawned, via egg, mob spawner, natural spawning etc, but not called
     * when entity is reloaded from nbt. Mainly used for initializing attributes and inventory
     */
    @Override
    @Nullable
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingdata) {
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(Wendigo_Health);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(Wendigo_Attack);
        this.setHealth(this.getMaxHealth());

        return super.onSpawnWithEgg(livingdata);
    }

    public int getAttackTimer() {
        return this.attackTimer;
    }

    @Override
    public void setAttackTimer(int i) {
        this.attackTimer = i;
    }

    @SideOnly(Side.CLIENT)
    public void setAttackStance(byte byteIn) {
        this.AttackStance = byteIn;
    }

    @SideOnly(Side.CLIENT)
    public byte getAttackStance() {
        return this.AttackStance;
    }

    public void setPouncing(boolean pouncing) {
        this.dataWatcher.updateObject(POUNCING, (byte)(pouncing ? 1 : 0));
    }

    public boolean isPouncing() {
        return this.dataWatcher.getWatchableObjectByte(POUNCING) == 1;
    }

    /**
     * Handler for {@link World#setEntityState}
     */
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        switch (id) {
            case 4:
            case 5:
            case 6:
                this.attackTimer = 20;
                this.AttackStance = id;
                break;
            case 11:
                this.isAggressive = true;
                break;
            case 34:
                this.isAggressive = false;
                break;
            default:
                //super.handleStatusUpdate(id);
                break;
        }
    }

    static class AIWendigoLeapAtTarget extends EntityAIBase {
        /**
         * The entity that is leaping.
         */
        private final EntityLiving leaper;
        /**
         * The entity that the leaper is leaping towards.
         */
        private EntityLivingBase leapTarget;

        public AIWendigoLeapAtTarget(EntityLiving leapingEntity, float leapMotionYIn) {
            this.leaper = leapingEntity;
            this.setMutexBits(5);
        }

        /**
         * Returns whether the EntityAIBase should begin execution.
         */
        public boolean shouldExecute() {
            this.leapTarget = (EntityLivingBase) ((EntityWendigo)(this.leaper)).getEntityToAttack();
            if (this.leapTarget == null || ((EntityWendigo) this.leaper).jumpTimer > 0) {
                return false;
            } else {
                float f = this.leaper.getDistanceToEntity(this.leapTarget);
                if (!(f < 12.0D) && !(f > 20.0D)) {
                    return this.leaper.onGround;
                } else {
                    return false;
                }
            }
        }

        /**
         * Returns whether an in-progress EntityAIBase should continue executing
         */
        public boolean shouldContinueExecuting() {
            return this.leaper.onGround && ((EntityWendigo) this.leaper).jumpTimer >= 235;
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void updateTask() {
            Vec3 vec3d1 = Vec3.createVectorHelper(this.leapTarget.posX - this.leaper.posX, 0.0D, this.leapTarget.posZ - this.leaper.posZ);
            float d0 = this.leaper.getDistanceToEntity(this.leapTarget);

            if (((EntityWendigo) this.leaper).jumpTimer == 235) {
                double lengthSq = vec3d1.lengthVector() * vec3d1.lengthVector();
                if (lengthSq > 1.0E-7D) {
                    vec3d1 = vec3d1.normalize();
                    double scale = Math.min(d0, 15) * 0.2F;
                    vec3d1 = Vec3.createVectorHelper(
                            vec3d1.xCoord * scale,
                            vec3d1.yCoord * scale,
                            vec3d1.zCoord * scale
                    );
                    this.leaper.motionX += vec3d1.xCoord;
                    this.leaper.motionY += vec3d1.yCoord + 0.3F + 0.1F * MathHelper.clamp(this.leapTarget.getEyeHeight() - this.leaper.posY, 0, 2);
                    this.leaper.motionZ += vec3d1.zCoord;
                    ((EntityWendigo) this.leaper).setPouncing(true);
                }
            }
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void startExecuting() {
            Vec3 vecpos = this.leapTarget.getPosition(0).subtract(this.leaper.getPosition(0)) ;
            Vec3d vec3d = new Vec3d(vecpos.xCoord,vecpos.yCoord,vecpos.zCoord);
            this.leaper.getNavigator().clearPathEntity();
            this.leaper.setRotationYawHead(-((float) Math.atan2(vec3d.x, vec3d.z)) * (180F / (float) Math.PI));
            this.leaper.rotationYaw = this.leaper.getRotationYawHead(); // ???
            this.leaper.playSound("examplemod:wendigo_attack", (float)  4.0D, 1.0F);
            ((EntityWendigo) this.leaper).jumpTimer = 240;
        }

        /**
         * Reset the task's internal state. Called when this task is interrupted by another one
         */
        public void resetTask() {
        }
    }

    public float getEyeHeight() {
        return 2.4F;
    }

    @Override
    public int getTalkInterval() {
        return 200;
    }

    // Immune to Deathtouched, Corroded, Fear, Wither, and Slowness
    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return effect.getPotionID() != ModMobEffects.FRAGILE.id && effect.getPotionID() != ModMobEffects.CORRODED.id && effect.getPotionID() != ModMobEffects.FEAR.id
                && effect.getPotionID() != Potion.wither.id && effect.getPotionID() != Potion.moveSlowdown.id && super.isPotionApplicable(effect);
    }

    @Override
    protected String getLivingSound() {
        return "examplemod:wendigo_ambient";
    }

    @Override
    protected String getHurtSound() {
        return "examplemod:wendigo_hurt";
    }

    @Override
    protected String getDeathSound() {
        return "examplemod:wendigo_death";
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.zombie.step", 0.15F, 1.0F);
    }


    /**
     * Get this Entity's EnumCreatureAttribute
     */
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

//    @Override
//    @Nullable
//    protected ResourceLocation getLootTable() {
//        return LootTableHandler.WENDIGO;
//    }
}