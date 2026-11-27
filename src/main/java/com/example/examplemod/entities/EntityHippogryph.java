package com.example.examplemod.entities;

import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.entities.ai.*;
import com.example.examplemod.enums.EnumHippogryphTypes;
import com.example.examplemod.message.MessageDragonControl;
import com.example.examplemod.message.MessageHippogryphArmor;
import com.example.examplemod.packed.ExampleMod;
import com.google.common.base.Predicate;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

import javax.annotation.Nullable;

public class EntityHippogryph extends EntityTameable implements ISyncMount, IAnimatedEntity, IDropArmor {

    // DataWatcher indices — must be in range 0-31 (1.7.10 DataWatcher hard limit).
    // Parent chain usage: Entity=0,1 | EntityLivingBase=6,7,8,9 | EntityLiving=10,11
    //                     EntityAgeable=12 | EntityTameable=16,17
    // Indices 13,14,15 and 18-31 are free. We use 18-25.
    private static final int VARIANT       = 18;
    private static final int SADDLE        = 19;
    private static final int ARMOR         = 20;
    private static final int CHESTED       = 21;
    private static final int HOVERING      = 22;
    private static final int FLYING        = 23;
    private static final int CONTROL_STATE = 24;
    private static final int COMMAND       = 25;

    private static final int FLIGHT_CHANCE_PER_TICK = 1200;

    public static final int KEY_DOWN = Keyboard.KEY_X;

    public static Animation ANIMATION_EAT;
    public static Animation ANIMATION_SPEAK;
    public static Animation ANIMATION_SCRATCH;
    public static Animation ANIMATION_BITE;

    public HippogryphInventory hippogryphInventory;

    @SideOnly(Side.CLIENT)
    public IFChainBuffer roll_buffer;

    public float sitProgress;
    public float hoverProgress;
    public float flyProgress;
    public int spacebarTicks;
    public BlockPos airTarget;
    public int airBorneCounter;
    public BlockPos homePos;
    public boolean hasHomePosition = false;
    public int feedings = 0;

    private boolean isSitting;
    private boolean isHovering;
    private boolean isFlying;
    private int animationTick;
    private Animation currentAnimation;
    private int flyTicks;
    private int hoverTicks;
    private boolean hasChestVarChanged = false;
    private boolean isOverAir;

    public EntityHippogryph(World worldIn) {
        super(worldIn);
        ANIMATION_EAT     = Animation.create(25);
        ANIMATION_SPEAK   = Animation.create(15);
        ANIMATION_SCRATCH = Animation.create(25);
        ANIMATION_BITE    = Animation.create(20);
        initHippogryphInv();
        if (FMLCommonHandler.instance().getSide().isClient()) {
            roll_buffer = new IFChainBuffer();
        }
        this.setSize(1.7F, 1.6F);
        this.stepHeight = 1;
    }

    // -----------------------------------------------------------------------
    // Entity init / AI
    // -----------------------------------------------------------------------

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(VARIANT,       0);
        this.dataWatcher.addObject(ARMOR,         0);
        this.dataWatcher.addObject(SADDLE,        (byte) 0);
        this.dataWatcher.addObject(CHESTED,       (byte) 0);
        this.dataWatcher.addObject(HOVERING,      (byte) 0);
        this.dataWatcher.addObject(FLYING,        (byte) 0);
        this.dataWatcher.addObject(CONTROL_STATE, (byte) 0);
        this.dataWatcher.addObject(COMMAND,       0);
    }

    // In 1.7.10, tasks must be registered after super() in the constructor.
    // We override this method as a hook called from our constructor.
    private void initAI() {
        this.tasks.addTask(0, new HippogryphAIRide(this));
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, this.aiSit = new EntityAISit(this));
        this.tasks.addTask(3, new HippogryphAIAttackMelee(this, 1.5D, true));
        this.tasks.addTask(4, new HippogryphAIMate(this, 1.0D));
        this.tasks.addTask(5, new HippogryphAIAirTarget(this));
        this.tasks.addTask(6, new HippogryphAIWander(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityLivingBase.class, 6.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(4, new HippogryphAITarget(this, EntityLivingBase.class, false,
                new Predicate<Entity>() {
                    @Override
                    public boolean apply(Entity entity) {
                        return entity instanceof EntityLivingBase
                                && isAlive((EntityLivingBase) entity);
                    }
                }));
    }

    /** Simple alive check (replaces Ice & Fire's DragonUtils.isAlive which has mod-specific dependencies) */
    private static boolean isAlive(EntityLivingBase entity) {
        return entity != null && entity.isEntityAlive();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40.0D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    // -----------------------------------------------------------------------
    // Inventory
    // -----------------------------------------------------------------------

    private void initHippogryphInv() {
        HippogryphInventory old = this.hippogryphInventory;
        this.hippogryphInventory = new HippogryphInventory("hippogryphInventory", 18, this);
        this.hippogryphInventory.func_110133_a(this.getCommandSenderName());
        if (old != null) {
            int size = Math.min(old.getSizeInventory(), this.hippogryphInventory.getSizeInventory());
            for (int j = 0; j < size; ++j) {
                ItemStack stack = old.getStackInSlot(j);
                if (stack != null) {
                    this.hippogryphInventory.setInventorySlotContents(j, stack.copy());
                }
            }
            if (worldObj.isRemote) {
                ItemStack saddle = old.getStackInSlot(0);
                ItemStack chest  = old.getStackInSlot(1);
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 0,
                        saddle != null && saddle.getItem() == Items.saddle ? 1 : 0));
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 1,
                        chest != null && chest.getItem() == Item.getItemFromBlock(Blocks.chest) ? 1 : 0));
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 2,
                        this.getIntFromArmor(old.getStackInSlot(2))));
            }
        }
    }

    public void refreshInventory() {
        ItemStack saddle = this.hippogryphInventory.getStackInSlot(0);
        ItemStack chest  = this.hippogryphInventory.getStackInSlot(1);
        this.setSaddled(saddle != null && saddle.getItem() == Items.saddle);
        this.setChested(chest != null && chest.getItem() == Item.getItemFromBlock(Blocks.chest));
        this.setArmor(getIntFromArmor(this.hippogryphInventory.getStackInSlot(2)));
        if (this.worldObj.isRemote) {
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 0,
                    saddle != null && saddle.getItem() == Items.saddle ? 1 : 0));
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 1,
                    chest != null && chest.getItem() == Item.getItemFromBlock(Blocks.chest) ? 1 : 0));
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageHippogryphArmor(this.getEntityId(), 2,
                    this.getIntFromArmor(this.hippogryphInventory.getStackInSlot(2))));
        }
    }

    public int getIntFromArmor(ItemStack stack) {
        if (stack != null && stack.getItem() == Items.iron_horse_armor)    return 1;
        if (stack != null && stack.getItem() == Items.golden_horse_armor)  return 2;
        if (stack != null && stack.getItem() == Items.diamond_horse_armor) return 3;
        return 0;
    }

    public boolean replaceItemInInventory(int inventorySlot, ItemStack itemStackIn) {
        int j = inventorySlot - 500 + 2;
        if (j >= 0 && j < this.hippogryphInventory.getSizeInventory()) {
            this.hippogryphInventory.setInventorySlotContents(j, itemStackIn);
            return true;
        }
        return false;
    }

    // -----------------------------------------------------------------------
    // Interaction
    // -----------------------------------------------------------------------

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack itemstack = player.getHeldItem();

        if (!this.isTamed()) {
            // Taming: right-click with any meat item.
            // Each feeding has a 1-in-3 chance to tame, matching wolf taming feel.
            if (itemstack != null && isTamingItem(itemstack)) {
                if (!player.capabilities.isCreativeMode) {
                    itemstack.stackSize--;
                    if (itemstack.stackSize <= 0) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                    }
                }
                this.playSound("random.eat", 1.0F, 1.0F);
                this.feedings++;
                this.heal(2);
                // Spawn eat particles
                for (int i = 0; i < 3; i++) {
                    this.worldObj.spawnParticle("iconcrack_" + net.minecraft.item.Item.getIdFromItem(itemstack.getItem()),
                            this.posX + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                            this.posY + (this.rand.nextFloat() * this.height),
                            this.posZ + (this.rand.nextFloat() * this.width * 2.0F) - this.width,
                            0.0D, 0.0D, 0.0D);
                }
                boolean tame = this.feedings > 7 || (this.feedings > 3 && this.rand.nextInt(3) == 0);
                if (tame) {
                    this.func_152115_b(player.getUniqueID().toString());
                    this.setTamed(true);
                    this.setAttackTarget(null);
                    this.setCommand(1);
                    this.setSitting(true);
                    this.worldObj.setEntityState(this, (byte) 7); // heart particles (tame success)
                } else {
                    this.worldObj.setEntityState(this, (byte) 6); // smoke particles (tame fail)
                }
                return true;
            }
            return super.interact(player);
        }

        // Tamed owner interactions
        if (this.getOwner() == player) {
            // Breeding trigger — rabbit stew specifically (matches IaF original intent)
            if (itemstack != null && ExampleMod.rabbitStew != null
                    && itemstack.getItem() == ExampleMod.rabbitStew
                    && this.getGrowingAge() == 0 && !isInLove()) {
                this.func_146082_f(player);
                this.playSound("random.eat", 1.0F, 1.0F);
                if (!player.capabilities.isCreativeMode) {
                    itemstack.stackSize--;
                    if (itemstack.stackSize <= 0) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                    }
                }
                return true;
            }
            // Heal with meat when not used for breeding
            if (itemstack != null && isTamingItem(itemstack)
                    && this.getHealth() < this.getMaxHealth()) {
                this.heal(5);
                this.playSound("random.eat", 1.0F, 1.0F);
                if (!player.capabilities.isCreativeMode) {
                    itemstack.stackSize--;
                    if (itemstack.stackSize <= 0) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                    }
                }
                return true;
            }
            // Stick: toggle sit/stand, or sneak+click to set/clear home
            if (itemstack != null && itemstack.getItem() == Items.stick) {
                if (player.isSneaking()) {
                    if (this.hasHomePosition) {
                        this.hasHomePosition = false;
                        player.addChatMessage(new net.minecraft.util.ChatComponentText("Home position removed."));
                    } else {
                        this.homePos = new BlockPos((int) this.posX, (int) this.posY, (int) this.posZ);
                        this.hasHomePosition = true;
                        player.addChatMessage(new net.minecraft.util.ChatComponentText(
                                "Home set at " + homePos.getX() + ", " + homePos.getY() + ", " + homePos.getZ()));
                    }
                } else {
                    this.setCommand(this.getCommand() + 1);
                    if (this.getCommand() > 1) this.setCommand(0);
                    player.addChatMessage(new net.minecraft.util.ChatComponentText(
                            "Hippogryph: " + (this.getCommand() == 1 ? "sit" : "stand")));
                }
                return true;
            }
            // Empty hand: open GUI (sneak) or mount (normal)
            if (itemstack == null) {
                if (player.isSneaking()) {
                    this.openGUI(player);
                    return true;
                } else if (this.isSaddled() && !this.isChild() && !player.isRiding()) {
                    player.mountEntity(this);
                    return true;
                }
            }
        }
        return super.interact(player);
    }

    /** Items that tame, heal, and trigger breeding. Covers vanilla meat plus EtFuturum rabbit. */
    private boolean isTamingItem(ItemStack stack) {
        if (stack == null) return false;
        // Vanilla: raw/cooked pork, beef, chicken
        if (stack.getItem() instanceof ItemFood
                && ((ItemFood) stack.getItem()).isWolfsFavoriteMeat()) return true;
        // EtFuturum rabbit (null-safe — field is null if mod absent)
        if (ExampleMod.rabbit != null && stack.getItem() == ExampleMod.rabbit) return true;
        return false;
    }

    public void openGUI(EntityPlayer player) {
        if (!this.worldObj.isRemote && (this.riddenByEntity == null || this.riddenByEntity == player)) {
            player.openGui(ExampleMod.instance, 4, this.worldObj, this.getEntityId(), 0, 0);
        }
    }

    // -----------------------------------------------------------------------
    // Riding / passenger
    // -----------------------------------------------------------------------

    @Override
    public void updateRiderPosition() {
        super.updateRiderPosition();
        if (this.riddenByEntity != null) {
            renderYawOffset = rotationYaw;
            this.rotationYaw = riddenByEntity.rotationYaw;
            riddenByEntity.setPosition(this.posX, this.posY + 2.8F, this.posZ);
        }
    }

    @Override
    public boolean canBeSteered() {
        return true;
    }

    @Nullable
    public Entity getControllingPassenger() {
        // Match hippocampus: any EntityPlayer passenger who isn't the attack target
        if (riddenByEntity instanceof EntityPlayer && this.getAttackTarget() != riddenByEntity) {
            return (EntityPlayer) riddenByEntity;
        }
        return null;
    }

    public boolean isRidingPlayer(EntityPlayer player) {
        return getRidingPlayer() != null && player != null
                && getRidingPlayer().getUniqueID().equals(player.getUniqueID());
    }

    @Nullable
    public EntityPlayer getRidingPlayer() {
        if (getControllingPassenger() instanceof EntityPlayer) {
            return (EntityPlayer) getControllingPassenger();
        }
        return null;
    }

    public boolean shouldDismountInWater(Entity rider) {
        return true;
    }

    // -----------------------------------------------------------------------
    // Control state (packed bitfield synced via dataWatcher)
    // -----------------------------------------------------------------------

    public boolean up() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) & 1) == 1;
    }

    public boolean down() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) >> 1 & 1) == 1;
    }

    public boolean attack() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) >> 2 & 1) == 1;
    }

    public boolean dismount() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) >> 3 & 1) == 1;
    }

    public void up(boolean up)           { setStateField(0, up); }
    public void down(boolean down)       { setStateField(1, down); }
    public void attack(boolean attack)   { setStateField(2, attack); }
    public void dismount(boolean dis)    { setStateField(3, dis); }

    private void setStateField(int i, boolean newState) {
        byte prev = dataWatcher.getWatchableObjectByte(CONTROL_STATE);
        if (newState) {
            dataWatcher.updateObject(CONTROL_STATE, (byte) (prev | (1 << i)));
        } else {
            dataWatcher.updateObject(CONTROL_STATE, (byte) (prev & ~(1 << i)));
        }
    }

    public byte getControlState() {
        return dataWatcher.getWatchableObjectByte(CONTROL_STATE);
    }

    public void setControlState(byte state) {
        dataWatcher.updateObject(CONTROL_STATE, state);
    }

    // -----------------------------------------------------------------------
    // DataWatcher accessors
    // -----------------------------------------------------------------------

    public int getVariant() {
        return this.dataWatcher.getWatchableObjectInt(VARIANT);
    }

    public void setVariant(int variant) {
        this.dataWatcher.updateObject(VARIANT, variant);
    }

    public EnumHippogryphTypes getEnumVariant() {
        int idx = MathHelper.clamp_int(getVariant(), 0, EnumHippogryphTypes.values().length - 1);
        return EnumHippogryphTypes.values()[idx];
    }

    public void setEnumVariant(EnumHippogryphTypes variant) {
        setVariant(variant.ordinal());
    }

    public boolean isSaddled() {
        return this.dataWatcher.getWatchableObjectByte(SADDLE) == 1;
    }

    public void setSaddled(boolean saddle) {
        this.dataWatcher.updateObject(SADDLE, (byte) (saddle ? 1 : 0));
    }

    public boolean isChested() {
        return this.dataWatcher.getWatchableObjectByte(CHESTED) == 1;
    }

    public void setChested(boolean chested) {
        this.dataWatcher.updateObject(CHESTED, (byte) (chested ? 1 : 0));
        this.hasChestVarChanged = true;
    }

    public boolean isHovering() {
        if (worldObj.isRemote) {
            this.isHovering = this.dataWatcher.getWatchableObjectByte(HOVERING) == 1;
        }
        return isHovering;
    }

    public void setHovering(boolean hovering) {
        this.dataWatcher.updateObject(HOVERING, (byte) (hovering ? 1 : 0));
        if (!worldObj.isRemote) this.isHovering = hovering;
    }

    public boolean isFlying() {
        if (worldObj.isRemote) {
            this.isFlying = this.dataWatcher.getWatchableObjectByte(FLYING) == 1;
        }
        return isFlying;
    }

    public void setFlying(boolean flying) {
        this.dataWatcher.updateObject(FLYING, (byte) (flying ? 1 : 0));
        if (!worldObj.isRemote) this.isFlying = flying;
    }

    public int getArmor() {
        return this.dataWatcher.getWatchableObjectInt(ARMOR);
    }

    public void setArmor(int armorType) {
        this.dataWatcher.updateObject(ARMOR, armorType);
        // No SharedMonsterAttributes.armor in 1.7.10 — armor is cosmetic only here
    }

    public int getCommand() {
        return this.dataWatcher.getWatchableObjectInt(COMMAND);
    }

    public void setCommand(int command) {
        this.dataWatcher.updateObject(COMMAND, command);
        this.setSitting(command == 1);
    }

    // -----------------------------------------------------------------------
    // Sitting — in 1.7.10 EntityTameable stores tamed/sitting in DataWatcher index 16.
    // There is no static TAMED constant in 1.7.10 — we access index 16 directly.
    // Bit 0 of that byte = sitting (same encoding as 1.12).
    // -----------------------------------------------------------------------

    private static final int DW_TAMED = 16; // EntityTameable's watcher index in 1.7.10

    @Override
    public boolean isSitting() {
        if (worldObj.isRemote) {
            this.isSitting = (this.dataWatcher.getWatchableObjectByte(DW_TAMED) & 1) != 0;
            return this.isSitting;
        }
        return isSitting;
    }

    @Override
    public void setSitting(boolean sitting) {
        if (!worldObj.isRemote) this.isSitting = sitting;
        byte b0 = this.dataWatcher.getWatchableObjectByte(DW_TAMED);
        if (sitting) {
            this.dataWatcher.updateObject(DW_TAMED, (byte) (b0 | 1));
        } else {
            this.dataWatcher.updateObject(DW_TAMED, (byte) (b0 & -2));
        }
    }

    // -----------------------------------------------------------------------
    // canMove
    // -----------------------------------------------------------------------

    public boolean canMove() {
        // Sitting blocks autonomous movement; riding does NOT block it
        // (rider steering is additive on top of base movement)
        return !this.isSitting() && sitProgress == 0;
    }

    // -----------------------------------------------------------------------
    // Navigation helpers
    // -----------------------------------------------------------------------

    protected boolean isOverAir() {
        return isOverAir;
    }

    private boolean isOverAirLogic() {
        return worldObj.isAirBlock(
                (int) this.posX,
                (int) (this.boundingBox.minY - 1),
                (int) this.posZ);
    }

    public boolean isTargetBlocked(Vec3 target) {
        if (target != null) {
            MovingObjectPosition ray = worldObj.rayTraceBlocks(
                    Vec3.createVectorHelper(posX, posY, posZ), target, false);
            if (ray != null && ray.hitVec != null) {
                int bx = (int) ray.hitVec.xCoord;
                int by = (int) ray.hitVec.yCoord;
                int bz = (int) ray.hitVec.zCoord;
                return !worldObj.isAirBlock(bx, by, bz);
            }
        }
        return false;
    }

    public float getDistanceSquaredVec(Vec3 vec) {
        float fx = (float)(this.posX - vec.xCoord);
        float fy = (float)(this.posY - vec.yCoord);
        float fz = (float)(this.posZ - vec.zCoord);
        return fx * fx + fy * fy + fz * fz;
    }

    // -----------------------------------------------------------------------
    // Flying behaviour (translated directly from 1.12 entity)
    // -----------------------------------------------------------------------

    public boolean doesWantToLand() {
        // While ridden, only land if flyTicks exceeds hard limit — X key controls descent, not landing
        if (riddenByEntity != null) {
            return this.flyTicks > 2000;
        }
        return this.flyTicks > 2000 || down() || flyTicks > 40 && this.flyProgress == 0;
    }

    public void flyAround() {
        if (airTarget != null && this.isFlying()) {
            if (!isTargetInAir() || flyTicks > 6000 || !this.isFlying()) {
                airTarget = null;
            }
            flyTowardsTarget();
        }
    }

    public void flyTowardsTarget() {
        if (airTarget != null && isTargetInAir() && this.isFlying()
                && distSqFromBlockXZ(airTarget) > 3) {
            double tx = airTarget.getX() + 0.5D - posX;
            double ty = Math.min(airTarget.getY(), 256) + 1D - posY;
            double tz = airTarget.getZ() + 0.5D - posZ;
            motionX += (Math.signum(tx) * 0.5D - motionX) * 0.100000000372529D * 2;
            motionY += (Math.signum(ty) * 0.5D - motionY) * 0.100000000372529D * 2;
            motionZ += (Math.signum(tz) * 0.5D - motionZ) * 0.100000000372529D * 2;
            float angle = (float)(Math.atan2(motionZ, motionX) * 180.0D / Math.PI) - 90.0F;
            float rotation = MathHelper.wrapAngleTo180_float(angle - rotationYaw);
            moveForward = 0.5F;
            prevRotationYaw = rotationYaw;
            rotationYaw += rotation;
            if (!this.isFlying()) this.setFlying(true);
        } else {
            this.airTarget = null;
        }
        if (airTarget != null && this.isFlying() && this.doesWantToLand()) {
            this.setFlying(false);
            this.setHovering(false);
        }
    }

    private double distSqFromBlockXZ(BlockPos pos) {
        double dx = this.posX - (pos.getX() + 0.5D);
        double dz = this.posZ - (pos.getZ() + 0.5D);
        return dx * dx + dz * dz;
    }

    protected boolean isTargetInAir() {
        return airTarget != null
                && worldObj.getBlock(airTarget.getX(), airTarget.getY(), airTarget.getZ())
                .getMaterial() == Material.air;
    }

    /** Compute a random nearby air target for autonomous flight, mirroring DragonUtils.getBlockInViewHippogryph */
    public BlockPos getBlockInViewHippogryph() {
        float radius = 0.75F * (0.7F * 8) * -3 - this.rand.nextInt(48);
        float neg = this.rand.nextBoolean() ? 1 : -1;
        float angle = (0.01745329251F * this.renderYawOffset) + 3.15F + (this.rand.nextFloat() * neg);
        double extraX = radius * MathHelper.sin((float)(Math.PI + angle));
        double extraZ = radius * MathHelper.cos(angle);

        if (hasHomePosition && homePos != null) {
            for (int i = 0; i < 10; i++) {
                int wx = homePos.getX() + this.rand.nextInt(64) - 32;
                int wz = homePos.getZ() + this.rand.nextInt(128) - 64;
                int groundY = worldObj.getHeightValue(wx, wz);
                int distFromGround = (int) posY - groundY;
                int wy = distFromGround > 16
                        ? (int) Math.min(200, posY + this.rand.nextInt(16) - 8)
                        : (int) posY + this.rand.nextInt(16) + 1;
                BlockPos pos = new BlockPos(wx, wy, wz);
                Vec3 posVec = Vec3.createVectorHelper(wx + 0.5, wy + 0.5, wz + 0.5);
                if (!isTargetBlocked(posVec) && getDistanceSqToEntity_approx(pos) > 6) {
                    return pos;
                }
            }
        }

        int rx = (int)(posX + extraX);
        int rz = (int)(posZ + extraZ);
        int groundY = worldObj.getHeightValue(rx, rz);
        int distFromGround = (int) posY - groundY;
        int ry = distFromGround > 16
                ? (int) Math.min(200, posY + this.rand.nextInt(16) - 8)
                : (int) posY + this.rand.nextInt(16) + 1;
        BlockPos newPos = new BlockPos(rx, ry, rz);
        Vec3 posVec = Vec3.createVectorHelper(rx + 0.5, ry + 0.5, rz + 0.5);
        if (!isTargetBlocked(posVec) && getDistanceSqToEntity_approx(newPos) > 6) {
            return newPos;
        }
        return null;
    }

    private double getDistanceSqToEntity_approx(BlockPos pos) {
        double dx = this.posX - pos.getX();
        double dy = this.posY - pos.getY();
        double dz = this.posZ - pos.getZ();
        return dx * dx + dy * dy + dz * dz;
    }

    // -----------------------------------------------------------------------
    // Client controls
    // -----------------------------------------------------------------------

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
                ExampleMod.NETWORK_WRAPPER.sendToServer(
                        new MessageDragonControl(this.getEntityId(), controlState, posX, posY, posZ));
            }
        }
        if (this.riddenByEntity != null && this.riddenByEntity == mc.thePlayer) {
            byte previousState = getControlState();
            dismount(mc.gameSettings.keyBindSneak.getIsKeyPressed());
            down(Keyboard.isKeyDown(KEY_DOWN));
            byte controlState = getControlState();
            if (controlState != previousState) {
                ExampleMod.NETWORK_WRAPPER.sendToServer(
                        new MessageDragonControl(this.getEntityId(), controlState, posX, posY, posZ));
            }
        }
    }

    // -----------------------------------------------------------------------
    // Update
    // -----------------------------------------------------------------------

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.worldObj.isRemote) {
            // Sync sitting with command (only when not ridden)
            if (this.isSitting() && (this.getCommand() != 1 || riddenByEntity != null)) {
                this.setSitting(false);
            }
            if (!this.isSitting() && this.getCommand() == 1 && riddenByEntity == null) {
                this.setSitting(true);
            }
            if (this.isSitting()) {
                this.getNavigator().clearPathEntity();
            }
            if (this.rand.nextInt(900) == 0 && this.deathTime == 0) {
                this.heal(1.0F);
            }
        }

        // ---- WASD rider steering — identical to hippocampus ----
        if (riddenByEntity != null && riddenByEntity instanceof EntityLivingBase && this.canBeSteered()) {
            EntityLivingBase rider = (EntityLivingBase) riddenByEntity;
            float forward = rider.moveForward;
            float strafe  = rider.moveStrafing;

            this.rotationYaw = rider.rotationYaw;
            this.prevRotationYaw = this.rotationYaw;

            float speed = (float)(this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                    .getAttributeValue() * getRideSpeedModifier());

            this.motionX += (-MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F) * forward
                    + MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F) * strafe) * speed;
            this.motionZ += (MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F) * forward
                    + MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F) * strafe) * speed;
        }

        AnimationHandler.INSTANCE.updateAnimations(this);

        // Track airborne time
        if (!this.onGround) {
            airBorneCounter++;
        } else {
            airBorneCounter = 0;
        }

        // ---- Client controls — called here like hippocampus ----
        if (worldObj.isRemote) {
            this.updateClientControls();
        }

        // ---- Vertical control — mirrors hippocampus up()/down() block ----
        if (riddenByEntity != null) {
            if (this.up()) {
                if (isFlying() || isHovering() || !this.onGround) {
                    // Already airborne: rise
                    this.motionY += 0.04D;
                } else {
                    // On the ground: accumulate for takeoff
                    spacebarTicks += 2;
                }
            }
            if (this.down()) {
                this.motionY -= 0.04D;
            } else if (isFlying() || isHovering()) {
                // Float: counteract gravity when X not held
                if (this.motionY < 0) {
                    this.motionY *= 0.6D;
                    if (this.motionY > -0.02D) this.motionY = 0;
                }
            }
        }

        // Takeoff trigger
        if (spacebarTicks > 0) spacebarTicks--;
        if (spacebarTicks > 4 && riddenByEntity != null && !isFlying() && !isHovering()) {
            setHovering(true);
            hoverTicks = 0;
            flyTicks = 0;
        }

        // Dismount sneaking rider
        if (riddenByEntity != null && riddenByEntity.isSneaking()) {
            riddenByEntity.mountEntity(null);
        }

        // ---- Animation-driven melee damage (troll pattern: getEntityToAttack) ----
        if (this.getAnimation() == ANIMATION_BITE && this.getEntityToAttack() != null
                && this.getAnimationTick() == 6) {
            if (this.getDistanceSqToEntity(this.getEntityToAttack()) < 8) {
                this.getEntityToAttack().attackEntityFrom(
                        DamageSource.causeMobDamage(this),
                        (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
            }
        }
        if (this.getAnimation() == ANIMATION_SCRATCH && this.getEntityToAttack() != null
                && this.getAnimationTick() == 6) {
            if (this.getDistanceSqToEntity(this.getEntityToAttack()) < 8) {
                Entity target = this.getEntityToAttack();
                target.attackEntityFrom(DamageSource.causeMobDamage(this),
                        (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
                target.isAirBorne = true;
                float f = MathHelper.sqrt_float(0.5f * 0.5f + 0.5f * 0.5f);
                target.motionX /= 2.0D;
                target.motionZ /= 2.0D;
                target.motionX -= 0.5D / f * 4;
                target.motionZ -= 0.5D / f * 4;
                if (target.onGround) {
                    target.motionY /= 2.0D;
                    target.motionY += 4;
                    if (target.motionY > 0.4D) target.motionY = 0.4D;
                }
            }
        }

        // Trigger hover to reach high target
        if (!worldObj.isRemote && !isOverAir() && this.getNavigator().noPath()
                && this.getEntityToAttack() != null
                && this.getEntityToAttack().posY - 3 > this.posY
                && this.rand.nextInt(15) == 0
                && canMove() && !isHovering() && !isFlying()) {
            setHovering(true);
            hoverTicks = 0;
            flyTicks = 0;
        }

        // Drop chest contents when chest removed
        if (hasChestVarChanged && hippogryphInventory != null && !this.isChested()) {
            for (int i = 3; i < 18; i++) {
                ItemStack s = hippogryphInventory.getStackInSlot(i);
                if (s != null) {
                    if (!worldObj.isRemote) entityDropItem(s, 1);
                    hippogryphInventory.setInventorySlotContents(i, null);
                }
            }
            hasChestVarChanged = false;
        }

        // When over air with a valid air target, switch to flying
        if (isOverAir() && airTarget != null) setFlying(true);

        // Prevent flying while sitting
        if ((isHovering() || isFlying()) && isSitting()) {
            setFlying(false);
            setHovering(false);
        }

        // Land when reaching ground
        if (!isOverAir() && doesWantToLand() && (isFlying() || isHovering())) {
            setFlying(false);
            setHovering(false);
        }

        // Hovering logic
        if (isHovering()) {
            if (isSitting()) {
                setHovering(false);
            } else {
                hoverTicks++;
                if (doesWantToLand()) {
                    motionY -= 0.15D;
                } else {
                    motionY += 0.06D;
                    if (hoverTicks > 40) {
                        if (!this.isChild()) setFlying(true);
                        setHovering(false);
                        hoverTicks = 0;
                        flyTicks = 0;
                    }
                }
            }
        }

        if (isSitting()) getNavigator().clearPathEntity();

        // Clear air target once grounded
        if (!isFlying() && !isHovering() && airTarget != null && !isOverAir()) {
            airTarget = null;
        }
        if (isFlying() && airTarget == null && !isOverAir() && riddenByEntity == null) {
            setFlying(false);
        }

        // AI autonomous flight
        if (isFlying() && this.getEntityToAttack() == null) {
            flyAround();
        } else if (this.getEntityToAttack() != null) {
            flyTowardsTarget();
        }

        if (!isOverAir() && flyTicks != 0) flyTicks = 0;

        if (isFlying() && doesWantToLand() && riddenByEntity == null) {
            setFlying(false);
            setHovering(false);
            if (!isOverAir()) flyTicks = 0;
        }

        if (isFlying()) flyTicks++;

        // Flap sound
        if ((isFlying() || isHovering()) && ticksExisted % 20 == 0 && isOverAir()) {
            this.playSound("mob.enderdragon.wings", 0.5F, 0.6F + rand.nextFloat() * 0.3F);
        }

        // Random autonomous takeoff
        if (!worldObj.isRemote
                && rand.nextInt(FLIGHT_CHANCE_PER_TICK) == 0
                && !isSitting() && !isFlying()
                && riddenByEntity == null
                && !isChild() && !isHovering() && canMove() && !isOverAir()
                || this.posY < -1) {
            setHovering(true);
            hoverTicks = 0;
            flyTicks = 0;
        }

        if (isSitting()) getNavigator().clearPathEntity();

        // Smooth animation progress floats
        boolean sitting = isSitting() && !isHovering() && !isFlying();
        if (sitting && sitProgress < 20.0F)       sitProgress += 0.5F;
        else if (!sitting && sitProgress > 0.0F)  sitProgress -= 0.5F;

        boolean hov = isHovering();
        if (hov && hoverProgress < 20.0F)         hoverProgress += 0.5F;
        else if (!hov && hoverProgress > 0.0F)    hoverProgress -= 0.5F;

        boolean fly = isFlying() || (!isHovering() && airBorneCounter > 10);
        if (fly && flyProgress < 20.0F)           flyProgress += 0.5F;
        else if (!fly && flyProgress > 0.0F)      flyProgress -= 0.5F;
    }

    public double getRideSpeedModifier() {
        return 0.55D;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        isOverAir = isOverAirLogic();

        if (worldObj.isRemote) {
            roll_buffer.calculateChainFlapBuffer(35, 8, 6, this);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (this.getAnimation() != ANIMATION_SCRATCH && this.getAnimation() != ANIMATION_BITE) {
            setAnimation(rand.nextBoolean() ? ANIMATION_SCRATCH : ANIMATION_BITE);
            return false;
        }
        return true;
    }

    // -----------------------------------------------------------------------
    // Fall / damage overrides
    // -----------------------------------------------------------------------

    @Override
    public void fall(float distance) {
        // No fall damage
    }

    @Override
    protected void updateFallState(double y, boolean onGround) {
        // Suppress fall damage
    }

    @Override
    public boolean attackEntityFrom(DamageSource dmg, float damage) {
        // Never take damage from our own rider's attacks
        if (riddenByEntity != null && dmg.getSourceOfDamage() != null
                && dmg.getSourceOfDamage() == riddenByEntity) {
            return false;
        }
        boolean result = super.attackEntityFrom(dmg, damage);
        if (result && !worldObj.isRemote && dmg.getEntity() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) dmg.getEntity();
            if (this.getEntityToAttack() == null && attacker != this.getOwner()) {
                // Set both systems so AI tasks and animation damage both see the target
                this.setTarget(attacker);
                this.setAttackTarget(attacker);
            }
        }
        return result;
    }

    // -----------------------------------------------------------------------
    // Spawn / child
    // -----------------------------------------------------------------------

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingdata) {
        livingdata = super.onSpawnWithEgg(livingdata);
        this.setEnumVariant(EnumHippogryphTypes.getBiomeType(
                worldObj.getBiomeGenForCoords((int) posX, (int) posZ)));
        return livingdata;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable ageable) {
        return null; // breeding handled via HippogryphAIMate which spawns an egg
    }

    public EntityItem createEgg(EntityHippogryph partner) {
        int i = MathHelper.floor_double(posX);
        int j = MathHelper.floor_double(posY);
        int k = MathHelper.floor_double(posZ);
        ItemStack stack = new ItemStack(ExampleMod.hippogryphEgg, 1,
                rand.nextBoolean() ? this.getVariant() : partner.getVariant());
        return new EntityItem(this.worldObj, i, j, k, stack);
    }

    /** Convenience owner check — mirrors EntityTameable.func_152114_e but takes EntityPlayer */
    public boolean isOwner(EntityPlayer player) {
        return player != null && player == this.getOwner();
    }

    // -----------------------------------------------------------------------
    // Blinking
    // -----------------------------------------------------------------------

    public boolean isBlinking() {
        return ticksExisted % 50 > 43;
    }

    // -----------------------------------------------------------------------
    // Sounds
    // -----------------------------------------------------------------------

    @Override
    protected String getLivingSound() {
        return "examplemod:HIPPOGRYPH_IDLE";
    }

    @Override
    protected String getHurtSound() {
        return "examplemod:HIPPOGRYPH_HURT";
    }

    @Override
    protected String getDeathSound() {
        return "examplemod:HIPPOGRYPH_DIE";
    }

    @Override
    protected float getSoundVolume() {
        return 1.0F;
    }

    // -----------------------------------------------------------------------
    // NBT
    // -----------------------------------------------------------------------

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Variant", getVariant());
        compound.setBoolean("Chested", isChested());
        compound.setBoolean("Saddled", isSaddled());
        compound.setBoolean("Hovering", isHovering());
        compound.setBoolean("Flying", isFlying());
        compound.setInteger("Armor", getArmor());
        compound.setInteger("Feedings", feedings);
        compound.setInteger("Command", getCommand());
        compound.setBoolean("HasHomePosition", hasHomePosition);
        if (homePos != null && hasHomePosition) {
            compound.setInteger("HomeAreaX", homePos.getX());
            compound.setInteger("HomeAreaY", homePos.getY());
            compound.setInteger("HomeAreaZ", homePos.getZ());
        }
        if (this.getOwner() != null) {
            compound.setString("OwnerUUID", this.getOwner().getUniqueID().toString());
        }
        if (hippogryphInventory != null) {
            NBTTagList list = new NBTTagList();
            for (int i = 0; i < hippogryphInventory.getSizeInventory(); ++i) {
                ItemStack stack = hippogryphInventory.getStackInSlot(i);
                if (stack != null) {
                    NBTTagCompound tag = new NBTTagCompound();
                    tag.setByte("Slot", (byte) i);
                    stack.writeToNBT(tag);
                    list.appendTag(tag);
                }
            }
            compound.setTag("Items", list);
        }
        if (getCustomNameTag() != null && !getCustomNameTag().isEmpty()) {
            compound.setString("CustomName", getCustomNameTag());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setVariant(compound.getInteger("Variant"));
        setChested(compound.getBoolean("Chested"));
        setSaddled(compound.getBoolean("Saddled"));
        setHovering(compound.getBoolean("Hovering"));
        setFlying(compound.getBoolean("Flying"));
        setArmor(compound.getInteger("Armor"));
        feedings = compound.getInteger("Feedings");
        setCommand(compound.getInteger("Command"));
        hasHomePosition = compound.getBoolean("HasHomePosition");
        if (hasHomePosition) {
            int hx = compound.getInteger("HomeAreaX");
            int hy = compound.getInteger("HomeAreaY");
            int hz = compound.getInteger("HomeAreaZ");
            if (hx != 0 || hy != 0 || hz != 0) {
                homePos = new BlockPos(hx, hy, hz);
            }
        }
        if (compound.hasKey("OwnerUUID")) {
            String uuid = compound.getString("OwnerUUID");
            if (!uuid.isEmpty()) {
                this.func_152115_b(uuid);
                this.setTamed(true);
            }
        }
        initHippogryphInv();
        if (hippogryphInventory != null) {
            NBTTagList list = compound.getTagList("Items", 10);
            for (int i = 0; i < list.tagCount(); ++i) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                int slot = tag.getByte("Slot") & 255;
                hippogryphInventory.setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(tag));
            }
        }
    }

    // -----------------------------------------------------------------------
    // Misc
    // -----------------------------------------------------------------------

    @Override
    public boolean isNoDespawnRequired() { return true; }

    @Override
    protected boolean canDespawn() { return false; }

    @Override
    protected int getExperiencePoints(EntityPlayer player) { return 10; }

    @Override
    public void onDeath(DamageSource cause) {
        super.onDeath(cause);
        if (hippogryphInventory != null && !this.worldObj.isRemote) {
            for (int i = 0; i < hippogryphInventory.getSizeInventory(); ++i) {
                ItemStack stack = hippogryphInventory.getStackInSlot(i);
                if (stack != null) entityDropItem(stack, 0.0F);
            }
        }
    }

    @Override
    public void dropArmor() {
        if (hippogryphInventory != null && !this.worldObj.isRemote) {
            for (int i = 0; i < hippogryphInventory.getSizeInventory(); ++i) {
                ItemStack stack = hippogryphInventory.getStackInSlot(i);
                if (stack != null) entityDropItem(stack, 0.0F);
            }
        }
    }

    // -----------------------------------------------------------------------
    // IAnimatedEntity
    // -----------------------------------------------------------------------

    @Override
    public int getAnimationTick() { return animationTick; }

    @Override
    public void setAnimationTick(int tick) { animationTick = tick; }

    @Override
    public Animation getAnimation() { return currentAnimation; }

    @Override
    public void setAnimation(Animation animation) { currentAnimation = animation; }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{
                IAnimatedEntity.NO_ANIMATION,
                ANIMATION_EAT, ANIMATION_BITE,
                ANIMATION_SPEAK, ANIMATION_SCRATCH
        };
    }

    // -----------------------------------------------------------------------
    // Inner inventory class
    // -----------------------------------------------------------------------

    public class HippogryphInventory extends InventoryBasic {

        public HippogryphInventory(String title, int slotCount, EntityHippogryph hippogryph) {
            super(title, false, slotCount);
            // In 1.7.10, InventoryBasic has no addInventoryChangeListener —
            // refreshInventory() is called manually from ContainerHippogryph slot onChange.
        }

        @Override
        public void func_110133_a(String name) {
            super.func_110133_a(name);
        }
    }
}
