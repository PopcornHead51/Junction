package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityDragonSkull extends EntityAnimal
        implements IBlacklistedFromStatues, IDeadMob {

    // ---- DataWatcher IDs (must be unique & > 19) ----
    private static final int DW_DRAGON_TYPE      = 20;
    private static final int DW_DRAGON_AGE       = 21;
    private static final int DW_DRAGON_STAGE     = 22;
    private static final int DW_DRAGON_DIRECTION = 23;

    public final float minSize = 0.3F;
    public final float maxSize = 8.58F;

    public EntityDragonSkull(World world) {
        super(world);
        this.setSize(0.9F, 0.65F);
        this.ignoreFrustumCheck = true;

        // Disable AI
        this.tasks.taskEntries.clear();
        this.targetTasks.taskEntries.clear();
    }

    // ---------------------------------------------------------------------
    // Attributes
    // ---------------------------------------------------------------------

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
    }

    // ---------------------------------------------------------------------
    // Core behavior
    // ---------------------------------------------------------------------

    public boolean isEntityInvulnerable(DamageSource source) {
        return source.getEntity() != null;
    }

    @Override
    public boolean isAIEnabled() {
        return false;
    }

    public boolean isOnWall() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY) - 1;
        int z = MathHelper.floor_double(this.posZ);
        return this.worldObj.isAirBlock(x, y, z);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.prevRotationYaw = 0F;
        this.rotationYaw = 0F;
    }

    /**
     * Mirrors EntityMobSkull.onLivingUpdate() — zero all motion every tick so
     * the skull has no gravity and doesn't drift. Must be set BEFORE super so
     * EntityLivingBase doesn't apply gravity or friction on top.
     */
    @Override
    public void onLivingUpdate() {
        this.motionX = 0;
        this.motionY = 0;
        this.motionZ = 0;
        super.onLivingUpdate();
    }

    // ---------------------------------------------------------------------
    // DataWatcher
    // ---------------------------------------------------------------------

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_DRAGON_TYPE, Integer.valueOf(0));
        this.dataWatcher.addObject(DW_DRAGON_AGE, Integer.valueOf(0));
        this.dataWatcher.addObject(DW_DRAGON_STAGE, Integer.valueOf(0));
        this.dataWatcher.addObject(DW_DRAGON_DIRECTION, Float.valueOf(0F));
    }

    public float getYaw() {
        return this.dataWatcher.getWatchableObjectFloat(DW_DRAGON_DIRECTION);
    }

    public void setYaw(float yaw) {
        this.dataWatcher.updateObject(DW_DRAGON_DIRECTION, yaw);
    }

    public int getType() {
        return this.dataWatcher.getWatchableObjectInt(DW_DRAGON_TYPE);
    }

    public void setType(int type) {
        this.dataWatcher.updateObject(DW_DRAGON_TYPE, type);
    }

    public int getStage() {
        return this.dataWatcher.getWatchableObjectInt(DW_DRAGON_STAGE);
    }

    public void setStage(int stage) {
        this.dataWatcher.updateObject(DW_DRAGON_STAGE, stage);
    }

    public int getDragonAge() {
        return this.dataWatcher.getWatchableObjectInt(DW_DRAGON_AGE);
    }

    public void setDragonAge(int age) {
        this.dataWatcher.updateObject(DW_DRAGON_AGE, age);
    }

    // ---------------------------------------------------------------------
    // Interaction / damage
    // ---------------------------------------------------------------------

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        this.turnIntoItem();
        return super.attackEntityFrom(source, amount);
    }

    public void turnIntoItem() {
        if (this.isDead) {
            return;
        }
        this.setDead();
        // Pick the correct ItemDragonSkull based on dragon type
        net.minecraft.item.Item skullItem;
        switch (this.getType()) {
            case 1:  skullItem = ExampleMod.itemIceDragonSkull;       break;
            case 2:  skullItem = ExampleMod.itemLightningDragonSkull;  break;
            default: skullItem = ExampleMod.itemFireDragonSkull;       break;
        }
        if (skullItem == null) return;

        ItemStack stack = new ItemStack(skullItem, 1);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("Stage", this.getStage());
        tag.setInteger("DragonAge", this.getDragonAge());
        stack.setTagCompound(tag);

        if (!this.worldObj.isRemote) {
            this.entityDropItem(stack, 0.0F);
        }
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (player.isSneaking()) {
            this.setYaw(player.rotationYaw);
        }
        return super.interact(player);
    }

    // ---------------------------------------------------------------------
    // NBT
    // ---------------------------------------------------------------------

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        this.setType(compound.getInteger("Type"));
        this.setStage(compound.getInteger("Stage"));
        this.setDragonAge(compound.getInteger("DragonAge"));
        this.setYaw(compound.getFloat("DragonYaw"));
        super.readEntityFromNBT(compound);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("Type", this.getType());
        compound.setInteger("Stage", this.getStage());
        compound.setInteger("DragonAge", this.getDragonAge());
        compound.setFloat("DragonYaw", this.getYaw());
        super.writeEntityToNBT(compound);
    }

    // ---------------------------------------------------------------------
    // Size logic
    // ---------------------------------------------------------------------

    public float getDragonSize() {
        float step = (minSize - maxSize) / 125F;

        if (this.getDragonAge() > 125) {
            return this.minSize + (step * 125);
        }

        return this.minSize + (step * this.getDragonAge());
    }

    public int getDragonStage() {
        return Math.max(getStage(), 1);
    }

    // ---------------------------------------------------------------------
    // Collision / despawn
    // ---------------------------------------------------------------------

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity entity) {
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return this.boundingBox;
    }

    @Override
    public boolean canBeTurnedToStone() {
        return false;
    }

    @Override
    public boolean isMobDead() {
        return true;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable ageable) {
        return null;
    }

    @Override
    public boolean isNoDespawnRequired() {
        return true;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }
}