package com.example.examplemod.entities;

import astrotibs.villagenames.prismarine.guardian.entity.pathfinding.PathNavigateSwimmer;
import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.entities.ai.*;
import com.example.examplemod.enums.EnumSkullType;
import com.example.examplemod.message.MessageDragonControl;
import com.example.examplemod.message.MessageHippogryphArmor;
import com.example.examplemod.packed.ExampleMod;
import com.example.examplemod.pathfinding.PathNavigateAmphibious;
import com.sun.javafx.geom.Vec3d;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import javafx.scene.effect.Effect;
import net.ilexiconn.llibrary.client.model.tools.ChainBuffer;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;

import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.ContainerHorseInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;

import net.minecraft.world.World;
import net.minecraftforge.client.event.sound.SoundEvent;
import org.lwjgl.input.Keyboard;


import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class EntityHippocampus extends EntityTameable implements ISyncMount, IAnimatedEntity, IDropArmor {

   // public static final ResourceLocation LOOT = LootTableList.register(new ResourceLocation("iceandfire", "hippocampus"));

//    private static final DataParameter<Integer> VARIANT = EntityDataManager.createKey(EntityHippocampus.class, DataSerializers.VARINT);
//    private static final DataParameter<Boolean> SADDLE = EntityDataManager.createKey(EntityHippocampus.class, DataSerializers.BOOLEAN);
//    private static final DataParameter<Integer> ARMOR = EntityDataManager.createKey(EntityHippocampus.class, DataSerializers.VARINT);
//    private static final DataParameter<Boolean> CHESTED = EntityDataManager.createKey(EntityHippocampus.class, DataSerializers.BOOLEAN);
//    private static final DataParameter<Byte> CONTROL_STATE = EntityDataManager.createKey(EntityHippocampus.class, DataSerializers.BYTE);

    private static final int VARIANT = 27;  // Example index for the hair color
    private static final int SADDLE = 28;  // Example index for aggression
    private static final int ARMOR = 29;
    private static final int CHESTED = 30;  // Example index for the hair color
    private static final int CONTROL_STATE = 31;  // Example index for aggression

    public static final int KEY_DOWN = Keyboard.KEY_X;


    public static Animation ANIMATION_SPEAK;
    private final Set<Item> temptItems;
    public float onLandProgress;
    @SideOnly(Side.CLIENT)
    public ChainBuffer tail_buffer;
    public EntityHippocampus.HippocampusInventory hippocampusInventory;
    public float sitProgress;
    public int airBorneCounter;
    private int animationTick;
    private Animation currentAnimation;
    private boolean isLandNavigator;
    private boolean isSitting;
    private boolean hasChestVarChanged = false;

    public EntityHippocampus(World worldIn) {
        super(worldIn);
        this.stepHeight = 1;
      //  this.spawnableBlock = Blocks.water;
        ANIMATION_SPEAK = Animation.create(15);
        this.setSize(1.95F, 0.95F);
        this.setVariant(this.getRNG().nextInt(6));
        // this.switchNavigator(true);
        this.tasks.addTask(0, new HippocampusAIRide(this));
//        this.tasks.addTask(0, new AquaticAITempt(this, 1.0D, Item.getItemFromBlock(Blocks.SPONGE), false));
        temptItems = new HashSet<>();
        if (ExampleMod.prismarineCrystal != null) {temptItems.add(ExampleMod.prismarineCrystal);}
        else {
            temptItems.add(Items.fish);
        }
        this.tasks.addTask(0, new AquaticAITempt(this, 1.0D, false, temptItems));
        this.tasks.addTask(1, new AquaticAIFindWaterTarget(this, 10, true));
        this.tasks.addTask(2, new AquaticAIGetInWater(this, 1.0D));
        this.tasks.addTask(3, new HippocampusAIWander(this, 1));
        this.tasks.addTask(4, new EntityAIMate(this, 1.0D));
        if (FMLCommonHandler.instance().getSide().isClient()) {
            tail_buffer = new ChainBuffer();
        }
        initHippocampusInv();
    }

    public EntityHippocampus(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v,v1,v2);
    }


    protected int getExperiencePoints(EntityPlayer player) {
        return 2;
    }

    public float getBlockPathWeight(BlockPos pos) {
        return worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ()).getMaterial() == Material.water ? 10F : super.getBlockPathWeight(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean isNotColliding() {
        return this.worldObj.checkNoEntityCollision(this.getBoundingBox(), this);
    }

    public boolean isPushedByWater() {
        return false;
    }

//    private void switchNavigator(boolean onLand) {
//        if (onLand) {
//            this.moveHelper = new EntityMoveHelper(this);
//            this.navigator = new PathNavigateAmphibious(this, this.worldObj);
//            this.isLandNavigator = true;
//        } else {
//            this.moveHelper = new EntityHippocampus.SwimmingMoveHelper();
//            this.navigator = new PathNavigateSwimmer(this, worldObj);
//            this.isLandNavigator = false;
//        }
//    }

    @Override
    protected void entityInit() {
        super.entityInit();

        // Initialize the DataWatcher
        if (this.dataWatcher == null) {
            this.dataWatcher = new DataWatcher(this);
        }

        // Add objects to the DataWatcher with the correct types
        this.dataWatcher.addObject(VARIANT, 0);        // Integer for hair color
        this.dataWatcher.addObject(ARMOR, 0);         // Integer for singing pose
        this.dataWatcher.addObject(SADDLE, (byte) 0);  // Byte for aggressive (0 = false, 1 = true)
        this.dataWatcher.addObject(CHESTED, (byte) 0);     // Byte for singing (0 = false, 1 = true)
        this.dataWatcher.addObject(CONTROL_STATE, (byte) 0);    // Byte for swimming (0 = false, 1 = true)

    }


    private void initHippocampusInv() {
        EntityHippocampus.HippocampusInventory animalchest = this.hippocampusInventory;
        this.hippocampusInventory = new EntityHippocampus.HippocampusInventory("hippocampusInventory", 18, this);
        this.hippocampusInventory.func_110133_a(this.getCommandSenderName());
        if (animalchest != null) {
            int i = Math.min(animalchest.getSizeInventory(), this.hippocampusInventory.getSizeInventory());
            for (int j = 0; j < i; ++j) {
                ItemStack itemstack = animalchest.getStackInSlot(j);
                if (itemstack != null) {
                    this.hippocampusInventory.setInventorySlotContents(j, itemstack.copy());
                }
            }

            if (worldObj.isRemote) {
                ItemStack saddle = animalchest.getStackInSlot(0);
                ItemStack chest = animalchest.getStackInSlot(1);
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 0, saddle.getItem() == Items.saddle && saddle != null ? 1 : 0));
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 1, chest.getItem() == Item
                        .getItemFromBlock(Blocks.chest) && chest != null ? 1 : 0));
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 2, this.getIntFromArmor(animalchest.getStackInSlot(2))));
            }
        }
    }

    @Nullable
    public Entity getControllingPassenger() {
         Entity passenger = this.riddenByEntity; {
            if (passenger instanceof EntityPlayer && this.getAttackTarget() != passenger) {
                EntityPlayer player = (EntityPlayer) passenger;
                return player;
            }
        }
        return null;
    }

    public int getIntFromArmor(ItemStack stack) {
        if (stack != null && stack.getItem() != null && stack.getItem() == Items.iron_horse_armor) {
            return 1;
        }
        if (stack != null && stack.getItem() != null && stack.getItem() == Items.golden_horse_armor) {
            return 2;
        }
        if (stack != null && stack.getItem() != null && stack.getItem() == Items.diamond_horse_armor) {
            return 3;
        }
        return 0;
    }

    public boolean replaceItemInInventory(int inventorySlot, @Nullable ItemStack itemStackIn) {
        int j = inventorySlot - 500 + 2;
        if (j >= 0 && j < this.hippocampusInventory.getSizeInventory()) {
            this.hippocampusInventory.setInventorySlotContents(j, itemStackIn);
            return true;
        } else {
            return false;
        }
    }

    public void onDeath(DamageSource cause) {
        super.onDeath(cause);
        if (hippocampusInventory != null && !this.worldObj.isRemote) {
            for (int i = 0; i < hippocampusInventory.getSizeInventory(); ++i) {
                ItemStack itemstack = hippocampusInventory.getStackInSlot(i);
                if (itemstack != null) {
                    this.entityDropItem(itemstack, 0.0F);
                }
            }
        }
    }


    private void setStateField(int i, boolean newState) {
        byte prevState = dataWatcher.getWatchableObjectByte(CONTROL_STATE);
        if (newState) {
            dataWatcher.updateObject(CONTROL_STATE, (byte) (prevState | (1 << i)));
        } else {
            dataWatcher.updateObject(CONTROL_STATE, (byte) (prevState & ~(1 << i)));
        }
    }

    public byte getControlState() {
        return dataWatcher.getWatchableObjectByte(CONTROL_STATE);
    }

    public void setControlState(byte state) {
        dataWatcher.updateObject(CONTROL_STATE, state);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40.0D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0D);
    }

    public boolean shouldDismountInWater(Entity rider) {
        return false;
    }

    @Override
    public void updateRiderPosition() {
        super.updateRiderPosition();
        Entity passenger = this.riddenByEntity ;
        {
            renderYawOffset = rotationYaw;
            this.rotationYaw = passenger.rotationYaw;

        }
        double ymod1 = this.onLandProgress * -0.02;
        passenger.setPosition(this.posX, this.posY + 2.3F + ymod1, this.posZ);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.worldObj.isRemote) {
            if (this.rand.nextInt(900) == 0 && this.deathTime == 0) {
                this.heal(1.0F);
            }
        }

        if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase && this.canBeSteered()) {
            EntityLivingBase rider = (EntityLivingBase) this.riddenByEntity;

            float forward = rider.moveForward;
            float strafe = rider.moveStrafing;

            this.rotationYaw = rider.rotationYaw;
            this.prevRotationYaw = this.rotationYaw;

            float speed = (float) (this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * this.getRideSpeedModifier());

            // Apply motion
            this.motionX += (-MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0F) * forward + MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0F) * strafe) * speed;
            this.motionZ += (MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0F) * forward + MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0F) * strafe) * speed;
        }

        AnimationHandler.INSTANCE.updateAnimations(this);
        if (getControllingPassenger() != null && getControllingPassenger() instanceof EntityLivingBase && this.ticksExisted % 20 == 0) {
            ((EntityLivingBase) getControllingPassenger()).addPotionEffect(new PotionEffect(Potion.waterBreathing.id, 30, 0));
        }
        if (!this.onGround) {
            airBorneCounter++;
        } else {
            airBorneCounter = 0;
        }
        if (worldObj.isRemote) {
            this.updateClientControls();
        }
        if (worldObj.isRemote) {
            tail_buffer.calculateChainSwingBuffer(40, 10, 1F, this);
        }
        if (this.up()) {
            if (!this.isInWater() && this.airBorneCounter == 0 && this.onGround) {
                this.jump();
            } else if (this.isInWater()) {
                this.motionY += 0.4D;
            }
        }
        if (this.down()) {
            this.motionY -= 0.4D;
        }
        if (this.isInWater() && this.isLandNavigator) {
          //  switchNavigator(false);
        }
        if (!this.isInWater() && !this.isLandNavigator) {
          //  switchNavigator(true);
        }
        boolean inWater = !this.isInWater();
        if (inWater && onLandProgress < 20.0F) {
            onLandProgress += 1F;
        } else if (!inWater && onLandProgress > 0.0F) {
            onLandProgress -= 1F;
        }
        boolean sitting = isSitting();
        if (sitting && sitProgress < 20.0F) {
            sitProgress += 0.5F;
        } else if (!sitting && sitProgress > 0.0F) {
            sitProgress -= 0.5F;
        }
        if (hasChestVarChanged && hippocampusInventory != null && !this.isChested()) {
            for (int i = 3; i < 18; i++) {
                if (hippocampusInventory.getStackInSlot(i) != null) {
                    if (!worldObj.isRemote) {
                        this.entityDropItem(hippocampusInventory.getStackInSlot(i), 1);
                    }
                    hippocampusInventory.setInventorySlotContents(i,null);
                }
            }
            hasChestVarChanged = false;
        }
    }

    public boolean up() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) & 1) == 1;
    }

    public boolean down() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) >> 1 & 1) == 1;
    }

    public boolean dismount() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) >> 2 & 1) == 1;
    }


    public boolean isBlinking() {
        return this.ticksExisted % 50 > 43;
    }

    public boolean getCanSpawnHere() {
        return this.posY > 30 && this.posY < (double) 63;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Variant", this.getVariant());
        compound.setBoolean("Chested", this.isChested());
        compound.setBoolean("Saddled", this.isSaddled());
        compound.setInteger("Armor", this.getArmor());
        compound.setBoolean("Tamed",this.isTamed());

        if (this.getOwner() != null) {
            compound.setString("OwnerUUID", this.getOwner().getUniqueID().toString());
        }

        if (hippocampusInventory != null) {
            NBTTagList nbttaglist = new NBTTagList();
            for (int i = 0; i < this.hippocampusInventory.getSizeInventory(); ++i) {
                ItemStack itemstack = this.hippocampusInventory.getStackInSlot(i);
                if (itemstack != null) {
                    NBTTagCompound nbttagcompound = new NBTTagCompound();
                    nbttagcompound.setByte("Slot", (byte) i);
                    itemstack.writeToNBT(nbttagcompound);
                    nbttaglist.appendTag(nbttagcompound);
                }
            }
            compound.setTag("Items", nbttaglist);
        }
        if (this.getCustomNameTag() != null && !this.getCustomNameTag().isEmpty()) {
            compound.setString("CustomName", this.getCustomNameTag());
        }

    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.setVariant(compound.getInteger("Variant"));
        this.setChested(compound.getBoolean("Chested"));
        this.setSaddled(compound.getBoolean("Saddled"));
        this.setArmor(compound.getInteger("Armor"));
        this.setTamed(compound.getBoolean("Tamed"));

        if (compound.hasKey("OwnerUUID")) {
            String uuid = compound.getString("OwnerUUID");
            if (!uuid.isEmpty()) {
                this.func_152115_b(uuid); // sets the owner UUID
                this.setTamed(true);      // ensure tamed status
            }
        }

        if (hippocampusInventory != null) {
            NBTTagList nbttaglist = compound.getTagList("Items", 10);
            this.initHippocampusInv();
            for (int i = 0; i < nbttaglist.tagCount(); ++i) {
                NBTTagCompound nbttagcompound = nbttaglist.getCompoundTagAt(i);
                int j = nbttagcompound.getByte("Slot") & 255;
                this.hippocampusInventory.setInventorySlotContents(j, ItemStack.loadItemStackFromNBT(nbttagcompound));
            }
        } else {
            NBTTagList nbttaglist = compound.getTagList("Items", 10);
            this.initHippocampusInv();
            for (int i = 0; i < nbttaglist.tagCount(); ++i) {
                NBTTagCompound nbttagcompound = nbttaglist.getCompoundTagAt(i);
                int j = nbttagcompound.getByte("Slot") & 255;
                this.initHippocampusInv();
                this.hippocampusInventory.setInventorySlotContents(j, ItemStack.loadItemStackFromNBT(nbttagcompound));
                //this.setArmorInSlot(j, this.getIntFromArmor(ItemStack.loadItemStackFromNBT(nbttagcompound)));
                ItemStack saddle = hippocampusInventory.getStackInSlot(0);
                ItemStack chest = hippocampusInventory.getStackInSlot(1);
                if (worldObj.isRemote) {
                    ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 0, saddle.getItem() == Items.saddle && saddle != null ? 1 : 0));
                    ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 1, chest.getItem() == Item
                            .getItemFromBlock(Blocks.chest) && chest != null ? 1 : 0));
                    ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 2, this.getIntFromArmor(hippocampusInventory.getStackInSlot(2))));
                }
            }
        }
    }


    public boolean isSaddled() {
            return this.dataWatcher.getWatchableObjectByte(SADDLE) == 1;
    }

    public void setSaddled(boolean saddle) {
        this.dataWatcher.updateObject(SADDLE, (byte)(saddle ? 1 : 0));
    }

    public boolean isChested() {
        return this.dataWatcher.getWatchableObjectByte(CHESTED) == 1;
    }

    public void setChested(boolean chested) {
        this.dataWatcher.updateObject(CHESTED, (byte)(chested ? 1 : 0));
        this.hasChestVarChanged = true;
    }

    @Override
    public boolean isSitting() {
        return super.isSitting();
    }

    public void setSitting(boolean sitting) {
       super.setSitting(sitting);
    }

    public int getArmor() {
        return this.dataWatcher.getWatchableObjectInt(ARMOR);
    }

    public void setArmor(int armorType) {
        this.dataWatcher.updateObject(ARMOR, armorType);
        double armorValue = 0;
        switch (armorType) {
            case 1:
                armorValue = 10;
                break;
            case 2:
                armorValue = 20;
                break;
            case 3:
                armorValue = 30;
        }
       // this.getEntityAttribute(SharedMonsterAttributes.armor).setBaseValue(armorValue);
    }

    public int getVariant() {
        return this.dataWatcher.getWatchableObjectInt(VARIANT);
    }

    public void setVariant(int variant) {
        this.dataWatcher.updateObject(VARIANT, variant);
    }

    @Override
    @Nullable
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingdata) {
        livingdata = super.onSpawnWithEgg(livingdata);
        this.setVariant(this.getRNG().nextInt(6));
        return livingdata;
    }

    @Override
    public int getAnimationTick() {
        return animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        animationTick = tick;
    }

    @Override
    public Animation getAnimation() {
        return currentAnimation;
    }

    @Override
    public void setAnimation(Animation animation) {
        currentAnimation = animation;
    }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{IAnimatedEntity.NO_ANIMATION, ANIMATION_SPEAK};
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable ageable) {
        if (ageable instanceof EntityHippocampus) {
            EntityHippocampus hippo = new EntityHippocampus(this.worldObj);
            hippo.setVariant(this.getRNG().nextBoolean() ? this.getVariant() : ((EntityHippocampus) ageable).getVariant());
            return hippo;
        }
        return null;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isInWater() {
        return super.isInWater() || this.isInsideOfMaterial(Material.water );
    }

//    @Override
//    public void travel(float strafe, float vertical, float forward) {
//        float f4;
//        if (this.isSitting()) {
//            super.travel(0, 0, 0);
//            return;
//        }
//        if (this.isServerWorld()) {
//            if (this.isInWater()) {
//                this.moveRelative(strafe, vertical, forward, 0.1F);
//                f4 = 0.6F;
//                float d0 = (float) EnchantmentHelper.getDepthStriderModifier(this);
//                if (d0 > 3.0F) {
//                    d0 = 3.0F;
//                }
//                if (!this.onGround) {
//                    d0 *= 0.5F;
//                }
//                if (d0 > 0.0F) {
//                    f4 += (0.54600006F - f4) * d0 / 3.0F;
//                }
//                this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
//                this.motionX *= f4;
//                this.motionX *= 0.900000011920929D;
//                this.motionY *= 0.900000011920929D;
//                this.motionY *= f4;
//                this.motionZ *= 0.900000011920929D;
//                this.motionZ *= f4;
//            } else {
//                super.travel(strafe, vertical, forward);
//            }
//        }
//        this.prevLimbSwingAmount = this.limbSwingAmount;
//        double deltaX = this.posX - this.prevPosX;
//        double deltaZ = this.posZ - this.prevPosZ;
//        double deltaY = this.posY - this.prevPosY;
//        float delta = MathHelper.sqrt_float((float) (deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ)) * 4.0F;
//        if (delta > 1.0F) {
//            delta = 1.0F;
//        }
//        this.limbSwingAmount += (delta - this.limbSwingAmount) * 0.4F;
//        this.limbSwing += this.limbSwingAmount;
//
//    }

    public boolean isBreedingItem(ItemStack stack) {
        return stack!=null&&  temptItems.contains(stack.getItem());
    }

    public void playLivingSound() {
        if (this.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
            this.setAnimation(ANIMATION_SPEAK);
        }
        super.playLivingSound();
    }

//    protected void playHurtSound(DamageSource source) {
//        if (this.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
//            this.setAnimation(ANIMATION_SPEAK);
//        }
//        super.playHurtSound(source);
//    }

    public boolean interact(EntityPlayer player) {
        ItemStack itemstack = player.getHeldItem();
        if (itemstack != null && temptItems.contains(itemstack.getItem()) && this.getGrowingAge() == 0 && !isInLove()) {
            this.setSitting(false);
            this.worldObj.setEntityState(this, (byte)18); // heart particles
            this.playSound("random.eat", 1.0F, 1.0F);
            if (!player.capabilities.isCreativeMode) {
                if (itemstack.stackSize -1 != 0) {
                    itemstack.stackSize = itemstack.stackSize - 1;
                } else {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, (ItemStack)null);
                }
            }
            return true;
        }
        if (itemstack != null && itemstack.getItem() == Item.getItemFromBlock(Blocks.sponge) /*&& itemstack.getMetadata() == 0*/) {
            if (!worldObj.isRemote) {
                this.heal(5);
                this.playSound("random.eat", 1.0F, 1.0F);
                for (int i = 0; i < 3; i++) {
                    this.worldObj.spawnParticle("iconcrack_" + Item.getIdFromItem(itemstack.getItem()),
                            this.posX + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                            this.posY + (this.rand.nextFloat() * this.height),
                            this.posZ + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                            0.0D, 0.0D, 0.0D);
                }
                if (!player.capabilities.isCreativeMode) {
                    if (itemstack.stackSize -1 != 0) {
                        itemstack.stackSize = itemstack.stackSize - 1;
                    } else {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, (ItemStack)null);
                    }                }
            }
            if (!this.isTamed() && this.getRNG().nextInt(3) == 0) {
               // this.setTamed(true);
                this.setOwner(player);
                for (int i = 0; i < 6; i++) {
                    this.worldObj.spawnParticle("heart", this.posX + (double) (this.rand.nextFloat() * this.width * 2.0F) - (double) this.width, this.posY + (double) (this.rand.nextFloat() * this.height), this.posZ + (double) (this.rand.nextFloat() * this.width * 2.0F) - (double) this.width, 0, 0, 0);
                }
            }
            return true;

        }
        if (this.getOwner() == player && itemstack != null && temptItems.contains(itemstack.getItem()) && this.getGrowingAge() == 0 && !isInLove()) {
            this.setSitting(false);
            this.worldObj.setEntityState(this, (byte)18); // heart particles
            this.playSound("eating", 1, 1);
            if (!player.capabilities.isCreativeMode) {
                if (itemstack.stackSize -1 != 0) {
                    itemstack.stackSize = itemstack.stackSize - 1;
                } else {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, (ItemStack)null);
                }            }
            return true;
        }
        if (this.getOwner() == player && itemstack != null && itemstack.getItem() == Items.stick) {
            this.setSitting(!this.isSitting());
            return true;
        }
        if (this.getOwner() == player && itemstack == null) {
            if (player.isSneaking()) {
                this.openGUI(player);
                return true;
            } else if (this.isSaddled() && !this.isChild() && !player.isRiding()) {
                player.mountEntity(this);
                return true;
            }
        }
        return super.interact(player);
    }

    public void setOwner(EntityPlayer player) {
        if (player != null) {
            this.func_152115_b(player.getUniqueID().toString());
            this.setTamed(true);
        }
    }


    public void openGUI(EntityPlayer playerEntity) {
        if (!this.worldObj.isRemote && (this.riddenByEntity == null || this.riddenByEntity == playerEntity)) {
            playerEntity.openGui(ExampleMod.instance, 5, this.worldObj, this.getEntityId(), 0, 0);
        }
    }

    @SideOnly(Side.CLIENT)
    protected void updateClientControls() {
        Minecraft mc = Minecraft.getMinecraft();
        if (this.isRidingPlayer(mc.thePlayer)) {
            byte previousState = getControlState();
            up(mc.gameSettings.keyBindJump.getIsKeyPressed());
            dismount(mc.gameSettings.keyBindSneak.getIsKeyPressed());
            down(Keyboard.isKeyDown(KEY_DOWN));
            byte controlState = getControlState();
            if (controlState != previousState) {
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageDragonControl(this.getEntityId(), controlState, posX, posY, posZ));
            }
        }
        if (this.riddenByEntity != null && this.riddenByEntity == mc.thePlayer) {
            byte previousState = getControlState();
            dismount(mc.gameSettings.keyBindSneak.getIsKeyPressed());
            down(Keyboard.isKeyDown(KEY_DOWN));
            byte controlState = getControlState();
            if (controlState != previousState) {
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageDragonControl(this.getEntityId(), controlState, posX, posY, posZ));
            }
        }
    }

    public void up(boolean up) {
        setStateField(0, up);
    }

    public void down(boolean down) {
        setStateField(1, down);
    }

    public void dismount(boolean dismount) {
        setStateField(2, dismount);
    }

    public void refreshInventory() {
        ItemStack saddle = this.hippocampusInventory.getStackInSlot(0);
        ItemStack chest = this.hippocampusInventory.getStackInSlot(1);
        this.setSaddled(saddle != null && saddle.getItem() == Items.saddle && saddle != null);
        this.setChested(chest != null && chest.getItem() == Item.getItemFromBlock(Blocks.chest) && chest != null);
        this.setArmor(getIntFromArmor(this.hippocampusInventory.getStackInSlot(2)));
        if (this.worldObj.isRemote) {
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 0, saddle != null && saddle.getItem() == Items.saddle && saddle != null ? 1 : 0));
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 1, chest != null && chest.getItem() == Item.getItemFromBlock(Blocks.chest) && chest != null ? 1 : 0));
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 2, this.getIntFromArmor(this.hippocampusInventory.getStackInSlot(2))));
        }
    }

    @Override
    protected String getLivingSound() {
        return "examplemod:HIPPO_IDLE";
    }

    @Override
    protected String getHurtSound() {
        return "examplemod:HIPPO_HURT";
    }

    @Override
    protected String getDeathSound() {
        return "examplemod:HIPPO_DIE";
    }

//    @Nullable
//    protected ResourceLocation getLootTable() {
//        return LOOT;
//    }

    public void dropArmor() {
        if (hippocampusInventory != null && !this.worldObj.isRemote) {
            for (int i = 0; i < hippocampusInventory.getSizeInventory(); ++i) {
                ItemStack itemstack = hippocampusInventory.getStackInSlot(i);
                if (itemstack != null) {
                    this.entityDropItem(itemstack, 0.0F);
                }
            }
        }
    }

    @Override
    public boolean isNoDespawnRequired() {
        return true;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

//    @Override
//    public boolean canPassengerSteer() {
//        return false;
//    }

    @Override
    public boolean canBeSteered() {
        return true;
    }

    public boolean isRidingPlayer(EntityPlayer player) {
        return getRidingPlayer() != null && player != null && getRidingPlayer().getUniqueID().equals(player.getUniqueID());
    }

    @Nullable
    public EntityPlayer getRidingPlayer() {
        if(this.getControllingPassenger() instanceof EntityPlayer){
            return (EntityPlayer)this.getControllingPassenger();
        }
        return null;
    }

    public double getRideSpeedModifier() {
        return this.isInWater() ? 1.2F : 0.55F;
    }

    class SwimmingMoveHelper extends EntityMoveHelper {
        private final EntityHippocampus hippo = EntityHippocampus.this;

        public SwimmingMoveHelper() {
            super(EntityHippocampus.this);
        }

        @Override
        public void onUpdateMoveHelper() {
            // Ensure that there is a path to follow and the entity is not being ridden
            if (this.hippo.getNavigator() != null && !this.hippo.getNavigator().noPath() && this.hippo.riddenByEntity == null) {

                // Get the final path point. This is a PathPoint, not a Vec3.
                PathPoint targetPoint = this.hippo.getNavigator().getPath().getFinalPathPoint();

                if (targetPoint != null) {
                    // Convert the PathPoint to Vec3 coordinates for easier calculation
                    Vec3 targetVec = Vec3.createVectorHelper(targetPoint.xCoord, targetPoint.yCoord, targetPoint.zCoord);

                    // Calculate the distance between the entity and the target position
                    double distanceX = targetVec.xCoord - this.hippo.posX;
                    double distanceY = targetVec.yCoord - this.hippo.posY;
                    double distanceZ = targetVec.zCoord - this.hippo.posZ;

                    // Calculate the horizontal distance and total distance
                    double horizontalDistance = Math.sqrt(distanceX * distanceX + distanceZ * distanceZ);
                    double totalDistance = Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);

                    // Normalize the Y-axis movement direction
                    double normalizedY = distanceY / totalDistance;

                    // Calculate angle of movement
                    float angle = (float) (Math.atan2(distanceZ, distanceX) * (180D / Math.PI)) - 90.0F;

                    // Apply the angle and limit the rotation
                    this.hippo.rotationYaw = MathHelper.clamp_float(this.hippo.rotationYaw, -30F, 30F);

                    // Set the movement speed
                    this.hippo.setAIMoveSpeed(1.0F);

                    // Apply vertical movement (e.g., for swimming or jumping)
                    this.hippo.motionY += this.hippo.getAIMoveSpeed() * normalizedY * 0.1D;

                    // If the entity is close to the target, we want to stop it from overshooting
                    if (horizontalDistance < Math.max(1.0F, this.hippo.width)) {
                        // Apply the movement in X and Z based on the calculated yaw
                        float f = this.hippo.rotationYaw * 0.017453292F;
                        this.hippo.motionX -= MathHelper.sin(f) * 0.35F;
                        this.hippo.motionZ += MathHelper.cos(f) * 0.35F;
                    }
                }
            } else {
                // If no path is available or the entity is on the ground, stop movement
                this.hippo.setAIMoveSpeed(0.0F);
            }
        }
    }

    public class HippocampusInventory extends InventoryBasic {

        public HippocampusInventory(String inventoryTitle, int slotCount, EntityHippocampus hippocampus) {
            super(inventoryTitle, false, slotCount);

               // this.addInventoryChangeListener(new EntityHippocampus.HippocampusInventoryListener(hippocampus));
        }

        @Override
        public void func_110133_a(String p_110133_1_){
            super.func_110133_a(p_110133_1_);
        }
    }

//    class HippocampusInventoryListener implements IInventoryChangedListener {
//        EntityHippocampus hippocampus;
//
//        public HippocampusInventoryListener(EntityHippocampus hippocampus) {
//            this.hippocampus = hippocampus;
//        }
//
//        @Override
//        public void onInventoryChanged(IInventory invBasic) {
//            hippocampus.refreshInventory();
//        }
//    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int lootingLevel) {

        if (this.rand.nextFloat() < 0.025F) {
            this.entityDropItem(new ItemStack(ExampleMod.hippoFin), 0.0F);
        }

        // Drop 1-10 pieces of leather.
        int leatherCount = this.rand.nextInt(4) + 1; // generates values 1 through 10
        this.entityDropItem(new ItemStack(ExampleMod.shinyScales, leatherCount), 0.0F);

    }

}