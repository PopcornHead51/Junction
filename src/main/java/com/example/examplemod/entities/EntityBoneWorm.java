package com.example.examplemod.entities;



import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class EntityBoneWorm extends EntityMob implements IRangedAttackMob {

    private static final int DW_UNDERGROUND = 17;
    private static final int DW_SKIN_TYPE   = 18;

    private boolean isAggressive = false;
    public double LocationFix;
    public int attackTimer[] = {0, 0};
    public int diggingTimer[] = {0, 0};

    // We manage ranged attack timing manually since EntityAIAttackRanged doesn't exist in 1.7.10
    protected EntityAICustomRangedAttack range_atk;
    protected EntityAIAvoidEntity avoid_player;
    private int avoid_cooldown;

    // Ranged attack cooldown tracking
    private int rangedAttackCooldown = 0;
    private static final int RANGED_ATTACK_MIN = 40;
    private static final int RANGED_ATTACK_MAX = 60;

    public EntityBoneWorm(World worldIn) {
        super(worldIn);
        this.setSize(0.8F, 2.0F);
        this.LocationFix = 0.0D;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_UNDERGROUND, (byte) 0);
        this.dataWatcher.addObject(DW_SKIN_TYPE,   0);
    }

    protected void initEntityAI() {
        this.range_atk    = new EntityAICustomRangedAttack(this, 12.0F);
        this.avoid_player = new EntityAIAvoidEntity(this, EntityPlayer.class, 10.0F, 1.0D, 1.2D);

        this.tasks.addTask(0, this.range_atk);
        if (true) this.tasks.addTask(3, new EntityAIFleeSun(this, 1.0D));
        this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.applyEntityAI();
    }

    protected void applyEntityAI() {
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new AIBoneWormTarget(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7D);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1.0D);
    }

    @Override
    public boolean getCanSpawnHere() {
        return SpawnUtil.isAllowedDimension(this.dimension) && super.getCanSpawnHere();
    }

    private boolean isWalking() {
        return Math.abs(this.posX - this.prevPosX) > 0.05D
                || Math.abs(this.posY - this.prevPosY) > 0.05D
                || Math.abs(this.posZ - this.prevPosZ) > 0.05D;
    }

    public boolean isDigging() {
        return this.diggingTimer[0] != 0 || this.diggingTimer[1] != 0;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        int bx = MathHelper.floor_double(this.posX);
        int by = MathHelper.floor_double(this.posY) - 1;
        int bz = MathHelper.floor_double(this.posZ);
        Block block   = this.worldObj.getBlock(bx, by, bz);
        int blockMeta = this.worldObj.getBlockMetadata(bx, by, bz);
        boolean solid = block.isOpaqueCube();

        // Spawn block crack particles while moving on solid ground
        if (this.isWalking() && solid && this.worldObj.isRemote) {
            String particle = "blockcrack_" + Block.getIdFromBlock(block) + "_" + blockMeta;
            for (int i = 0; i < 4; i++) {
                this.worldObj.spawnParticle(particle,
                        this.posX + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                        this.posY + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                        this.posZ + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                        this.rand.nextGaussian() * 0.02D,
                        this.rand.nextGaussian() * 0.02D,
                        this.rand.nextGaussian() * 0.02D);
            }
            if (this.ticksExisted % 10 == 0) {
                this.worldObj.playSoundAtEntity(this, "examplemod:ENTITY_BONEWORM_BURROW", 0.25F, 0.5F);
            }
        }

        if (!this.worldObj.isRemote) {
            boolean hasTarget = this.getAttackTarget() != null;

            if (!this.isUnderground() && !this.isDigging()) {
                // Worm is surfaced — build up LocationFix while walking on solid ground
                if (this.isWalking() && solid) {
                    if (this.LocationFix <= 3.5D) this.LocationFix += 0.125D;
                } else if (this.LocationFix > 0.0D) {
                    this.LocationFix -= 0.125D;
                    if (this.LocationFix < 0.0D) this.LocationFix = 0.0D;
                }

                // Go underground if LocationFix has built up enough AND we have a target
                if (this.LocationFix > 2.0D && hasTarget) {
                    this.extinguish();
                    this.diggingTimer[0] = 30;
                    this.setUnderground(true);
                    this.worldObj.setEntityState(this, (byte) 6);
                    this.worldObj.playSoundAtEntity(this, "examplemod:ENTITY_BONEWORM_BURROW", 1.0F, 1.0F);
                }

            } else if (this.isUnderground() && !this.isDigging()) {
                // Worm is underground — decrease LocationFix over time to surface
                if (this.LocationFix > 0.0D) {
                    this.LocationFix -= 0.05D; // slowly tick down while underground
                    if (this.LocationFix < 0.0D) this.LocationFix = 0.0D;
                }

                // Surface when LocationFix is low enough (ready to spit at player)
                if (this.LocationFix <= 1.0D) {
                    this.diggingTimer[1] = 20;
                    this.setUnderground(false);
                    this.worldObj.setEntityState(this, (byte) 7);
                    this.worldObj.playSoundAtEntity(this, "examplemod:ENTITY_BONEWORM_BURROW", 1.0F, 1.0F);
                }
            }
        }

        // Update hitbox size based on LocationFix (sinking into ground)
        if (solid) {
            this.setSize(this.width, Math.max(2.0F - (float) this.LocationFix, 0.5F));
        }

        // Avoid-player cooldown logic
        if (!this.worldObj.isRemote) {
            if (this.avoid_cooldown == 0) {
                this.tasks.addTask(0, this.range_atk);
                this.tasks.removeTask(this.avoid_player);
                this.avoid_cooldown = -1;
            }
            if (this.avoid_cooldown > 0) this.avoid_cooldown--;
        }
    }

    @Override
    public void onLivingUpdate() {
        for (int i = 0; i < 2; i++) {
            if (this.attackTimer[i] > 0)  --this.attackTimer[i];
            if (this.diggingTimer[i] > 0) --this.diggingTimer[i];
        }

        // Spit when surfaced, has a target, attack timer lines up, and not dead
        if (!this.isUnderground()
                && !this.isDigging()
                && this.getAttackTarget() != null
                && this.getEntitySenses().canSee(this.getAttackTarget())
                && this.getAttackTimer(0) == 7
                && this.deathTime <= 0) {
            this.spit(this.getAttackTarget());
        }

        // Digging extinguishes fire
        if (this.isUnderground() || this.isDigging()) this.extinguish();

        super.onLivingUpdate();
    }

    // 1.7.10 has no isOnSameTeam — implement equivalent logic manually
    public boolean isSameWormFamily(Entity entity) {
        if (entity == null) return false;
        if (entity == this) return true;
        return entity instanceof EntityBoneWorm
                || entity instanceof EntityForsaken
                || entity instanceof EntitySkeletonKing;
    }

    @SideOnly(Side.CLIENT)
    public double getLocationFix() {
        return this.LocationFix;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.LocationFix > 3.0D) return false;
        return super.attackEntityFrom(source, amount);
    }

    public void spit(EntityLivingBase target) {
        EntityAcidJet throwable = new EntityAcidJet(this.worldObj, this);

        double d0 = target.posY + (double) target.getEyeHeight() - 1.1D;
        double d1 = target.posX - this.posX;
        double d2 = d0 - throwable.posY;
        double d3 = target.posZ - this.posZ;
        float f = MathHelper.sqrt_double(d1 * d1 + d3 * d3) * 0.2F;

        throwable.setThrowableHeading(d1, d2 + (double) f, d3, 1.6F, 1.0F);

        this.worldObj.playSoundAtEntity(this, "examplemod:ENTITY_BONEWORM_ATTACK"
                ,
                1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
        this.worldObj.spawnEntityInWorld(throwable);

        if (target instanceof EntityPlayer) this.setRunning(100);
    }
    // Required by IRangedAttackMob
    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        this.attackTimer[0] = 15;
        this.worldObj.setEntityState(this, (byte) 4);
    }

    public void setRunning(int CD) {
        this.tasks.removeTask(this.range_atk);
        this.tasks.addTask(1, this.avoid_player);
        this.avoid_cooldown = CD;
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        boolean flag = super.attackEntityAsMob(entityIn);
        if (flag) {
            this.attackTimer[1] = 16;
            this.worldObj.setEntityState(this, (byte) 5);
        }
        return flag;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Variant", getSkin());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setSkin(compound.getInteger("Variant"));
    }

    @Override
    public void onDeath(DamageSource cause) {
        super.onDeath(cause);

        if (!worldObj.isRemote) {
            Entity killer = cause.getEntity();
            if (killer instanceof EntityCreeper) {
                EntityCreeper creeper = (EntityCreeper) killer;
                // ableToCauseSkullDrop/incrementDroppedSkulls don't exist in 1.7.10
                // EntityCreeper.getPowered() does exist though
                if (creeper.getPowered()) {
                    if (!(this instanceof EntitySoulWorm)) {
                        this.entityDropItem(new ItemStack(Items.skull, 1, 0), 0.0F);
                    } else {
                        this.entityDropItem(new ItemStack(Items.skull, 1, 1), 0.0F);
                    }
                }
            }
        }
    }

    // 1.7.10 drop method — replaces loot tables
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        // Put your drop logic here directly, e.g.:
        // this.dropItem(FishItems.someItem, 1);
        // Or call a static helper in your handler that doesn't use ResourceLocation
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();

        if (this.getAttackTarget() != null) {
            isAggressive = true;
            this.worldObj.setEntityState(this, (byte) 11);
        } else {
            isAggressive = false;
            this.worldObj.setEntityState(this, (byte) 34);
        }
    }

    public boolean isAggressive() { return isAggressive; }

    public int getSkin() {
        return this.dataWatcher.getWatchableObjectInt(DW_SKIN_TYPE);
    }

    public void setSkin(int skinType) {
        this.dataWatcher.updateObject(DW_SKIN_TYPE, skinType);
    }

    public int getAttackTimer(int i) { return this.attackTimer[i]; }

    public boolean isUnderground() {
        return this.dataWatcher.getWatchableObjectByte(DW_UNDERGROUND) == 1;
    }

    public void setUnderground(boolean b) {
        this.dataWatcher.updateObject(DW_UNDERGROUND, b ? (byte) 1 : (byte) 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if      (id == 4)  { this.attackTimer[0] = 15; }
        else if (id == 5)  { this.attackTimer[1] = 16; }
        else if (id == 6)  { this.diggingTimer[0] = 30; }
        else if (id == 7)  { this.diggingTimer[1] = 20; }
        else if (id == 11) { this.isAggressive = true; }
        else if (id == 34) { this.isAggressive = false; }
        else               { super.handleHealthUpdate(id); }
    }

    // -------------------------------------------------------------------------
    // Custom ranged attack AI (replaces EntityAIAttackRanged which is 1.8+)
    // -------------------------------------------------------------------------
    static class EntityAICustomRangedAttack extends EntityAIBase {
        private final EntityBoneWorm entity;
        private final float maxAttackDistSq;
        private int attackCooldown;
        private EntityLivingBase target;

        public EntityAICustomRangedAttack(EntityBoneWorm entity, float maxDist) {
            this.entity       = entity;
            this.maxAttackDistSq = maxDist * maxDist;
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase t = this.entity.getAttackTarget();
            if (t == null || !t.isEntityAlive()) return false;
            this.target = t;
            return true;
        }

        @Override
        public boolean continueExecuting() {
            return shouldExecute() || !this.entity.getNavigator().noPath();
        }

        @Override
        public void resetTask() {
            this.target = null;
        }

        @Override
        public void updateTask() {
            if (this.target == null) return;

            double distSq = this.entity.getDistanceSqToEntity(this.target);
            boolean canSee = this.entity.getEntitySenses().canSee(this.target);

            if (canSee) {
                this.entity.getLookHelper().setLookPositionWithEntity(this.target, 30.0F, 30.0F);
            }

            if (this.attackCooldown > 0) this.attackCooldown--;

            if (distSq <= this.maxAttackDistSq && canSee && this.attackCooldown == 0) {
                this.entity.attackEntityWithRangedAttack(this.target, 1.0F);
                // Random cooldown between RANGED_ATTACK_MIN and RANGED_ATTACK_MAX
                this.attackCooldown = RANGED_ATTACK_MIN
                        + this.entity.getRNG().nextInt(RANGED_ATTACK_MAX - RANGED_ATTACK_MIN);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Custom target AI — 1.7.10 constructor is (entity, class, checkSight, easilyReachable)
    // -------------------------------------------------------------------------
    static class AIBoneWormTarget extends EntityAINearestAttackableTarget {
        public AIBoneWormTarget(EntityBoneWorm entity, Class classTarget, boolean checkSight) {
            super(entity, classTarget, 0, checkSight);
        }

        @Override
        public boolean shouldExecute() {
            float brightness = this.taskOwner.getBrightness(1.0F);
            return brightness < 0.5F && super.shouldExecute();
        }
    }

    @Override
    public float getEyeHeight() { return this.height * 0.8F; }

    @Override
    protected String getLivingSound() {
        return "examplemod:ENTITY_BONEWORM_AMBIENT";
    }

    @Override
    protected String getHurtSound() {
        return "examplemod:ENTITY_BONEWORM_HURT";
    }

    @Override
    protected String getDeathSound() {
        return "examplemod:ENTITY_BONEWORM_DEATH";
    }

    protected String getStepSound() {
        return "examplemod:entity_spider_step";
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        this.worldObj.playSoundAtEntity(this, this.getStepSound(), 0.15F, 1.0F);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }


}