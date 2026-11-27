package com.example.examplemod.entities;


import com.example.examplemod.enums.EnumDragonEgg;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.UUID;

public class EntityDragonEgg extends EntityLiving implements IBlacklistedFromStatues, IDeadMob {

    private static final int DATA_DRAGON_TYPE = 20;
    private static final int DATA_DRAGON_AGE = 21;

    private UUID ownerUniqueId;

    public EntityDragonEgg(World worldIn) {
        super(worldIn);
        this.isImmuneToFire = true;
        this.setSize(0.45F, 0.55F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_DRAGON_TYPE, 0); // ordinal of EnumDragonEgg
        this.dataWatcher.addObject(DATA_DRAGON_AGE, 0);  // age
    }

    public EnumDragonEgg getType() {
        int ordinal = this.dataWatcher.getWatchableObjectInt(DATA_DRAGON_TYPE);
        if (ordinal < 0 || ordinal >= EnumDragonEgg.values().length) {
            ordinal = 0;
        }
        return EnumDragonEgg.values()[ordinal];
    }

    public void setType(EnumDragonEgg type) {
        this.dataWatcher.updateObject(DATA_DRAGON_TYPE, type.ordinal());
    }

    public int getDragonAge() {
        return this.dataWatcher.getWatchableObjectInt(DATA_DRAGON_AGE);
    }

    public void setDragonAge(int age) {
        this.dataWatcher.updateObject(DATA_DRAGON_AGE, age);
    }

    public UUID getOwnerId() {
        return this.ownerUniqueId;
    }

    public void setOwnerId(UUID uuid) {
        this.ownerUniqueId = uuid;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Color", this.getType().ordinal());
        tag.setByte("DragonAge", (byte) this.getDragonAge());
        tag.setString("OwnerUUID", this.ownerUniqueId != null ? this.ownerUniqueId.toString() : "");
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        int color = tag.getInteger("Color");
        this.setType(EnumDragonEgg.values()[color]);
        this.setDragonAge(tag.getByte("DragonAge"));

        String s = "";
        if (tag.hasKey("OwnerUUID")) {
            s = tag.getString("OwnerUUID");
        } else if (tag.hasKey("Owner")) {
            s = tag.getString("Owner"); // 1.7.10 just use the old string
        }

        if (!s.isEmpty()) {
            try {
                this.ownerUniqueId = UUID.fromString(s);
            } catch (IllegalArgumentException e) {
                this.ownerUniqueId = null;
            }
        }
    }




    @Override
    public void onUpdate() {
        super.onUpdate();
        this.setAir(200);
        getType().dragonType.updateEggCondition(this);
    }



    public ItemStack getItem() {
        return new ItemStack(Items.stick);
//        switch (getType().ordinal()) {
//            default:
//                return new ItemStack(IafItemRegistry.dragonegg_red);
//            case 1:
//                return new ItemStack(IafItemRegistry.dragonegg_green);
//            case 2:
//                return new ItemStack(IafItemRegistry.dragonegg_bronze);
//            case 3:
//                return new ItemStack(IafItemRegistry.dragonegg_gray);
//            case 4:
//                return new ItemStack(IafItemRegistry.dragonegg_blue);
//            case 5:
//                return new ItemStack(IafItemRegistry.dragonegg_white);
//            case 6:
//                return new ItemStack(IafItemRegistry.dragonegg_sapphire);
//            case 7:
//                return new ItemStack(IafItemRegistry.dragonegg_silver);
//            case 8:
//                return new ItemStack(IafItemRegistry.dragonegg_electric);
//            case 9:
//                return new ItemStack(IafItemRegistry.dragonegg_amythest);
//            case 10:
//                return new ItemStack(IafItemRegistry.dragonegg_copper);
//            case 11:
//                return new ItemStack(IafItemRegistry.dragonegg_black);
//        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!worldObj.isRemote && !source.canHarmInCreative() && !this.isDead) {
            this.dropItem(this.getItem().getItem(), 1);
        }
        this.setDead();
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity entity) {
        // No collision
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return this.boundingBox;
    }

    @Override
    public boolean canBeTurnedToStone() {
        return false;
    }

    public void onPlayerPlace(EntityPlayer player) {
        this.setOwnerId(player.getUniqueID());
    }

    @Override
    public boolean isMobDead() {
        return true;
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
