package com.example.examplemod.entities;

import com.example.examplemod.entities.IBlacklistedFromStatues;
import com.example.examplemod.enums.EnumSkullType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMobSkull extends EntityAnimal implements IBlacklistedFromStatues {

    private static final int DATA_WATCHER_YAW = 20;
    private static final int DATA_WATCHER_SKULL_ENUM = 21;

    public EntityMobSkull(World worldIn) {
        super(worldIn);
        this.setSize(0.9F, 0.65F);
        this.ignoreFrustumCheck = true;
        // Disable AI by clearing tasks
        this.tasks.taskEntries.clear();
        this.targetTasks.taskEntries.clear();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
    }

    /**
     * Checks if there is an air block below the entity.
     */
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

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_WATCHER_YAW, Float.valueOf(0.0F));
        this.dataWatcher.addObject(DATA_WATCHER_SKULL_ENUM, Integer.valueOf(0));
    }

    public float getYaw() {
        return this.dataWatcher.getWatchableObjectFloat(DATA_WATCHER_YAW);
    }

    public void setYaw(float yaw) {
        this.dataWatcher.updateObject(DATA_WATCHER_YAW, Float.valueOf(yaw));
    }

    private int getEnumOrdinal() {
        return this.dataWatcher.getWatchableObjectInt(DATA_WATCHER_SKULL_ENUM);
    }

    private void setEnumOrdinal(int ordinal) {
        this.dataWatcher.updateObject(DATA_WATCHER_SKULL_ENUM, Integer.valueOf(ordinal));
    }

    public EnumSkullType getSkullType() {
        int i = getEnumOrdinal();
        if(i < 0) {
            i = 0;
        } else if(i >= EnumSkullType.values().length) {
            i = EnumSkullType.values().length - 1;
        }
        return EnumSkullType.values()[i];
    }

    public void setSkullType(EnumSkullType skullType) {
        setEnumOrdinal(skullType.ordinal());
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        this.turnIntoItem();
        return super.attackEntityFrom(source, amount);
    }

    public void turnIntoItem() {
        if(this.isDead) {
            return;
        }
        this.setDead();
        ItemStack stack = new ItemStack(getSkullType().skull_item, 1, 0);
        if(!this.worldObj.isRemote) {
            this.entityDropItem(stack, 0.0F);
        }
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if(player.isSneaking()) {
            this.setYaw(player.rotationYaw);
        }
        return super.interact(player);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        this.setYaw(compound.getFloat("SkullYaw"));
        this.setEnumOrdinal(compound.getInteger("SkullType"));
        super.readEntityFromNBT(compound);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        compound.setFloat("SkullYaw", this.getYaw());
        compound.setInteger("SkullType", this.getEnumOrdinal());
        super.writeEntityToNBT(compound);
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity entity) {
        // No collision behavior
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
    public void onLivingUpdate(){
        this.motionX = 0;
        this.motionY = 0;
        this.motionZ = 0;
        super.onLivingUpdate();
    }

    protected String getHurtSound() {
        return "mob.skeleton.hurt";
    }


//    @Override
//    public boolean isMobDead() {
//        return true;
//    }

    // Required abstract method; returns null as breeding is unsupported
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
