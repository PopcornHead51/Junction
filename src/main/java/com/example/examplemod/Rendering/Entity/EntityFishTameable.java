package com.example.examplemod.Rendering.Entity;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public abstract class EntityFishTameable extends EntityTameable {
    protected static final int DATAWATCHER_TAMED = 16;
    protected static final int DATAWATCHER_OWNER_UUID_MOST = 17;
    protected static final int DATAWATCHER_OWNER_UUID_LEAST = 18;
    protected static final int DATAWATCHER_STATE = 19;

    protected EntityAISit aiSit;
    protected EntityAIFollowOwner aiFollow;
    protected EntityAIWander aiWander;

    public enum State {
        WANDERING, FOLLOWING, SITTING
    }
    protected State state = State.WANDERING;

    public EntityFishTameable(World worldIn) {
        super(worldIn);
        this.setupAI();
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATAWATCHER_TAMED, Byte.valueOf((byte)0));
        this.dataWatcher.addObject(DATAWATCHER_OWNER_UUID_MOST, Long.valueOf(0));
        this.dataWatcher.addObject(DATAWATCHER_OWNER_UUID_LEAST, Long.valueOf(0));
        this.dataWatcher.addObject(DATAWATCHER_STATE, Integer.valueOf(0));
    }

    protected void setupAI() {
        this.aiSit = new EntityAISit(this);
        this.aiFollow = new EntityAIFollowOwner(this, 1.0D, 10.0F, 2.0F);
        this.aiWander = new EntityAIWander(this, 1.0D);

        this.tasks.addTask(1, this.aiSit);
        this.tasks.addTask(2, this.aiFollow);
        this.tasks.addTask(3, this.aiWander);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
    }

    public boolean isTamed() {
        return this.dataWatcher.getWatchableObjectByte(DATAWATCHER_TAMED) == 1;
    }

    public void setTamed(boolean tamed) {
        this.dataWatcher.updateObject(DATAWATCHER_TAMED, Byte.valueOf((byte)(tamed ? 1 : 0)));
    }

    @Nullable
    public UUID getOwnerUUID() {
        String uuid = this.dataWatcher.getWatchableObjectString(DATAWATCHER_OWNER_UUID_MOST) + "-" +
                this.dataWatcher.getWatchableObjectString(DATAWATCHER_OWNER_UUID_LEAST);
        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void setOwnerUUID(UUID uuid) {
        this.dataWatcher.updateObject(DATAWATCHER_OWNER_UUID_MOST, uuid.getMostSignificantBits());
        this.dataWatcher.updateObject(DATAWATCHER_OWNER_UUID_LEAST, uuid.getLeastSignificantBits());
    }

    public State getState() {
        return State.values()[this.dataWatcher.getWatchableObjectInt(DATAWATCHER_STATE)];
    }

    public void setState(State state) {
        this.dataWatcher.updateObject(DATAWATCHER_STATE, state.ordinal());
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack itemstack = player.inventory.getCurrentItem();

        if (this.isTamed() && this.isOwner(player)) {
            if (!(itemstack.getItem() != null) && isTamingItem(itemstack.getItem())) {
                if (!player.capabilities.isCreativeMode) {
                    itemstack.stackSize--;
                }

                this.heal(4.0F);
                return true;
            }

            if (!this.worldObj.isRemote) {
                this.aiSit.setSitting(!this.isSitting());
                this.isJumping = false;
            }
            return true;
        }
        else if (!this.isTamed() && isTamingItem(itemstack.getItem())) {
            if (!player.capabilities.isCreativeMode) {
                itemstack.stackSize--;
            }

            if (this.rand.nextInt(3) == 0) {
                this.setTamed(true);
                this.setOwnerUUID(player.getUniqueID());
                this.playTameEffect(true);
                this.worldObj.setEntityState(this, (byte)7);
            } else {
                this.playTameEffect(false);
                this.worldObj.setEntityState(this, (byte)6);
            }
            return true;
        }

        return super.interact(player);
    }

    protected abstract boolean isTamingItem(Item item);

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("Tamed", this.isTamed());
        if (this.getOwnerUUID() != null) {
            compound.setString("OwnerUUID", this.getOwnerUUID().toString());
        }
        compound.setInteger("State", this.getState().ordinal());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.setTamed(compound.getBoolean("Tamed"));
        if (compound.hasKey("OwnerUUID")) {
            try {
                this.setOwnerUUID(UUID.fromString(compound.getString("OwnerUUID")));
            } catch (IllegalArgumentException e) {
                // Handle invalid UUID
            }
        }
        this.setState(State.values()[compound.getInteger("State")]);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.isEntityInvulnerable()) {
            return false;
        }

        Entity entity = source.getEntity();
        if (this.isTamed() && entity instanceof EntityLivingBase &&
                ((EntityLivingBase)entity).isEntityAlive() &&
                this.isOwner((EntityLivingBase)entity)) {
            return false;
        }

        return super.attackEntityFrom(source, amount);
    }

    public boolean isOwner(EntityLivingBase entity) {
        return entity.getUniqueID().equals(this.getOwnerUUID());
    }

    protected void doSitCommand(EntityPlayer player) {
        this.setState(State.SITTING);
        this.aiSit.setSitting(true);
        this.aiFollow.resetTask();
    }

    protected void doFollowCommand(EntityPlayer player) {
        this.setState(State.FOLLOWING);
        this.aiSit.setSitting(false);
    }

    protected void doWanderCommand(EntityPlayer player) {
        this.setState(State.WANDERING);
        this.aiSit.setSitting(false);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id == 6 || id == 7) {
            this.playTameEffect(id == 7);
        } else {
            super.handleHealthUpdate(id);
        }
    }

    protected void playTameEffect(boolean success) {
        // Particle effect implementation would go here
    }

    @Override
    public EntityAgeable createChild(EntityAgeable ageable) {
        return null; // Disable breeding
    }
}
