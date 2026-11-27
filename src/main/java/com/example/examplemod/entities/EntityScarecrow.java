package com.example.examplemod.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityScarecrow extends EntityTameable {

    // DataWatcher indices – choose indices that do not conflict with inherited ones.
    private static final int DATA_SKIN = 20;
    private static final int DATA_COLLAR_COLOR = 21;
    // In 1.7.10, EntityTameable uses index 17 for the owner name.

    private int attackTimer;
    private int cleaveTimer;
    /**
     * 4: Vertical, 5: Horizontal attack stance.
     */
    public byte AttackStance;

    private EntityAIMoveTowardsRestriction move;
    private EntityAIWatchClosest watch;
    private EntityAILookIdle look;

    // Custom fields added for 1.7.10 support.
    private boolean silent;
    private boolean aggressive;

    // Simple state enum to simulate sitting vs. wandering.
    public static enum State {
        WANDERING,
        SITTING;
    }
    private State state = State.WANDERING;

    public EntityScarecrow(World worldIn) {
        super(worldIn);
        this.setSize(0.8F, 3.0F);
        initEntityAI();
    }

    // Additional constructor.
    public EntityScarecrow(World world, double x, float y, double z) {
        super(world);
        setPosition(x, y, z);
    }

    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        return null;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        // Register our own data values.
        this.dataWatcher.addObject(DATA_SKIN, Integer.valueOf(this.rand.nextInt(2)));
        // Assuming 14 is the dye damage value for brown.
        this.dataWatcher.addObject(DATA_COLLAR_COLOR, Integer.valueOf(14));
        this.silent = false;
        this.aggressive = false;
    }

    protected void initEntityAI() {
        this.move = new EntityAIMoveTowardsRestriction(this, 1.0D);
        this.watch = new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F);
        this.look = new EntityAILookIdle(this);

        this.tasks.addTask(0, new EntityAISwimming(this));
        // Use custom melee attack AI.
        this.tasks.addTask(2, new AIScarecrowAttackMelee(this, 1.0D, true));
        this.tasks.addTask(5, this.move);
        this.tasks.addTask(8, this.watch);
        this.tasks.addTask(8, this.look);
        applyEntityAI();
    }

    protected void applyEntityAI() {
        // Targeting tasks.
        this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(4, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false));
    }

    @Override
    protected void applyEntityAttributes() {
        // Ensure attributes are registered.
        if (this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.maxHealth) == null) {
            this.getAttributeMap().registerAttribute(SharedMonsterAttributes.maxHealth);
        }
        if (this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.attackDamage) == null) {
            this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        }
        if (this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.movementSpeed) == null) {
            this.getAttributeMap().registerAttribute(SharedMonsterAttributes.movementSpeed);
        }
        if (this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.knockbackResistance) == null) {
            this.getAttributeMap().registerAttribute(SharedMonsterAttributes.knockbackResistance);
        }
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(10);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1.0D);
    }

    @Override
    public void onUpdate() {
        // Decrement timers.
        if (this.attackTimer > 0) {
            --this.attackTimer;
        }
        if (this.cleaveTimer > 0) {
            --this.cleaveTimer;
        }
        // Adjust movement speed if ridden.
        if (this.riddenByEntity != null) {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4D);
        } else {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        }

        // --- Begin Ported onLivingUpdate Logic ---
        // Use getLastAttacker() instead of revengeTarget.
        if (!this.worldObj.isRemote && !this.isTamed() && this.getLastAttacker() == null) {
            float brightness = this.getBrightness(1.0F);  // Supply a partial tick value.
            if (this.worldObj.isDaytime() &&
                    brightness > 0.5F &&
                    this.worldObj.canBlockSeeTheSky(MathHelper.floor_double(this.posX),
                            MathHelper.floor_double(this.posY),
                            MathHelper.floor_double(this.posZ)) &&
                    this.getAttackTarget() == null) {
                if (this.state != State.SITTING) {
                    doSitCommand(null);
                }
                setSilent(true);
            } else if (this.state != State.WANDERING) {
                doFollowCommand(null);
                doWanderCommand(null);
                setSilent(false);
            }
        }
        // --- End Ported onLivingUpdate Logic ---

        // If silent, disable horizontal movement by preventing motion updates.
        // (This is also reinforced in moveEntity below.)
        if (this.silent && this.getAttackTarget() == null) {
            this.motionX = 0.0D;
            this.motionZ = 0.0D;
        }

        // Handle attack animations and effects.
        EntityLivingBase target = this.getAttackTarget();
        if (target != null && this.attackTimer == 10 && this.deathTime <= 0 && this.AttackStance == 4) {
            this.playSound("scarecrow.scythe", 1.0F, 0.85F / (this.rand.nextFloat() * 0.4F + 0.8F));
        } else if (target != null && this.attackTimer == 14 && this.deathTime <= 0 && this.AttackStance == 5) {
            this.playSound("scarecrow.spin", 1.0F, 0.85F);
        } else if (target != null &&
                this.getDistanceSqToEntity(target) < 9.0D &&
                this.attackTimer == 5 &&
                this.deathTime <= 0 &&
                this.canEntityBeSeen(target)) {
            int diffId = this.worldObj.difficultySetting.getDifficultyId();
            float difficultyFactor = 1.0F + diffId * 0.5F;
            if (this.AttackStance == 4) {
                if (target.attackEntityFrom(DamageSource.causeMobDamage(this),
                        (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue())) {
                    target.addPotionEffect(new PotionEffect(Potion.wither.id, 4 * 20 * (int)difficultyFactor, 1));
                    if (this.getHeldItem() == null && this.isBurning() && this.rand.nextFloat() < difficultyFactor * 0.3F) {
                        target.setFire(2 * (int)difficultyFactor);
                    }
                }
            } else {
                for (Object o : this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, target.boundingBox.expand(2.0D, 0.25D, 2.0D))) {
                    EntityLivingBase nearby = (EntityLivingBase)o;
                    if (!this.isEntityEqual(nearby) && !this.isOnSameTeam(nearby)) {
                        if (nearby.attackEntityFrom(DamageSource.causeMobDamage(this),
                                (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue())) {
                            nearby.knockBack(this, 0.4F, MathHelper.sin(this.rotationYaw * 0.017453292F),
                                    -MathHelper.cos(this.rotationYaw * 0.017453292F));
                            nearby.addPotionEffect(new PotionEffect(Potion.wither.id, 4 * 20 * (int)difficultyFactor, 1));
                            if (this.getHeldItem() == null && this.isBurning() && this.rand.nextFloat() < difficultyFactor * 0.3F) {
                                nearby.setFire(2 * (int)difficultyFactor);
                            }
                        }
                    }
                }
            }
        }
        super.onUpdate();
    }

    // Override moveEntity to prevent horizontal movement when silent.
    @Override
    public void moveEntity(double x, double y, double z) {
        if (this.silent && this.getAttackTarget() == null) {
            // Prevent horizontal movement.
            super.moveEntity(0.0D, y, 0.0D);
        } else {
            super.moveEntity(x, y, z);
        }
    }

    // Methods to simulate sitting and wandering.
    public void doSitCommand(EntityPlayer player) {
        this.state = State.SITTING;
    }

    public void doFollowCommand(EntityPlayer player) {
        this.state = State.WANDERING;
    }

    public void doWanderCommand(EntityPlayer player) {
        this.state = State.WANDERING;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack itemstack = player.getCurrentEquippedItem();
        if (this.isTamed() && isOwner(player) && itemstack != null &&
                itemstack.getItem() instanceof ItemDye) {
            int dyeColor = itemstack.getItemDamage();
            if (dyeColor != this.getCollarColor()) {
                this.setCollarColor(dyeColor);
                if (!player.capabilities.isCreativeMode) {
                    --itemstack.stackSize;
                }
                return true;
            }
        } else if (this.isTamed() && isOwner(player)) {
            // Implement mounting/passenger transfer if desired.
        }
        return super.interact(player);
    }

    @Override
    public double getMountedYOffset() {
        return this.getSkin() != 0 ? 2.6D : 2.2D;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (this.attackTimer == 0) {
            this.attackTimer = 15;
            if (this.cleaveTimer == 0) {
                this.AttackStance = 5;
                this.cleaveTimer = 140;
            } else {
                this.AttackStance = 4;
            }
            return true;
        }
        return false;
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
    }

    public int getAttackTimer() {
        return this.attackTimer;
    }

    public int getSkin() {
        return this.dataWatcher.getWatchableObjectInt(DATA_SKIN);
    }

    public void setSkin(int skinType) {
        this.dataWatcher.updateObject(DATA_SKIN, Integer.valueOf(skinType));
        if (skinType == 2) {
            this.setCollarColor(0);
        }
    }

    public int getCollarColor() {
        return this.dataWatcher.getWatchableObjectInt(DATA_COLLAR_COLOR) & 15;
    }

    public void setCollarColor(int color) {
        this.dataWatcher.updateObject(DATA_COLLAR_COLOR, Integer.valueOf(color));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Variant", this.getSkin());
        compound.setByte("CollarColor", (byte)this.getCollarColor());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.setSkin(compound.getInteger("Variant"));
        if (compound.hasKey("CollarColor")) {
            this.setCollarColor(compound.getByte("CollarColor"));
        }
    }

    // Retrieve the owner name from DataWatcher index 17.
    public String getOwnerName() {
        return this.dataWatcher.getWatchableObjectString(17);
    }

    public boolean isOwner(EntityPlayer player) {
        String owner = this.getOwnerName();
        return owner != null && owner.equals(player.getCommandSenderName());
    }

    // Getters and setters for custom state flags.
    public boolean isSilent() {
        return this.silent;
    }

    public void setSilent(boolean silent) {
        this.silent = silent;
    }

    public boolean isAggressive() {
        return this.aggressive;
    }

    public void setAggressive(boolean aggressive) {
        this.aggressive = aggressive;
    }

    /**
     * Custom melee attack AI for the scarecrow.
     * This class extends EntityAIAttackOnCollide and stores a reference to the scarecrow.
     */
    static class AIScarecrowAttackMelee extends EntityAIAttackOnCollide {
        private final EntityScarecrow scarecrow;

        public AIScarecrowAttackMelee(EntityScarecrow scarecrow, double speed, boolean useLongMemory) {
            super(scarecrow, speed, useLongMemory);
            this.scarecrow = scarecrow;
        }

        public boolean shouldExecute() {
            return super.shouldExecute();
        }

        // Remove @Override if necessary.
        protected double getAttackReachSqr(EntityLivingBase target) {
            return (double)(this.scarecrow.width * 4.0F * this.scarecrow.width * 4.0F + target.width);
        }
    }
}
