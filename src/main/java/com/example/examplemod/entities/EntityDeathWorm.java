package com.example.examplemod.entities;

import astrotibs.villagenames.prismarine.minecraft.IBlockState;
import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.entities.ai.*;
import com.example.examplemod.event.GenericGriefEvent;
import com.example.examplemod.message.MessageDeathWormHitbox;
import com.example.examplemod.message.MessageDragonControl;
import com.example.examplemod.packed.ExampleMod;
import com.example.examplemod.pathfinding.PathNavigateDeathWormLand;
import com.example.examplemod.pathfinding.PathNavigateDeathWormSand;
import com.google.common.base.Predicate;
import com.sun.javafx.geom.Vec3d;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.client.model.tools.ChainBuffer;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.entity.multipart.IMultipartEntity;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.*;

import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.client.event.sound.SoundEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;


import javax.annotation.Nullable;
import java.util.List;

public class EntityDeathWorm extends EntityTameable implements ISyncMount, IBlacklistedFromStatues, IMultipartEntity, IAnimatedEntity, IVillagerFear, IAnimalFear, IPhasesThroughBlock, IGroundMount {

//    public static final ResourceLocation TAN_LOOT = LootTableList.register(new ResourceLocation("iceandfire", "deathworm_tan"));
//    public static final ResourceLocation WHITE_LOOT = LootTableList.register(new ResourceLocation("iceandfire", "deathworm_white"));
//    public static final ResourceLocation RED_LOOT = LootTableList.register(new ResourceLocation("iceandfire", "deathworm_red"));
//    public static final ResourceLocation TAN_GIANT_LOOT = LootTableList.register(new ResourceLocation("iceandfire", "deathworm_tan_giant"));
//    public static final ResourceLocation WHITE_GIANT_LOOT = LootTableList.register(new ResourceLocation("iceandfire", "deathworm_white_giant"));
//    public static final ResourceLocation RED_GIANT_LOOT = LootTableList.register(new ResourceLocation("iceandfire", "deathworm_red_giant"));
//    private static final DataParameter<Integer> VARIANT = EntityDataManager.createKey(EntityDeathWorm.class, DataSerializers.VARINT);
//    private static final DataParameter<Float> SCALE = EntityDataManager.createKey(EntityDeathWorm.class, DataSerializers.FLOAT);
//    private static final DataParameter<Byte> CONTROL_STATE = EntityDataManager.createKey(EntityDeathWorm.class, DataSerializers.BYTE);
//    private static final DataParameter<Integer> WORM_AGE = EntityDataManager.createKey(EntityDeathWorm.class, DataSerializers.VARINT);
//    private static final DataParameter<BlockPos> HOME = EntityDataManager.createKey(EntityDeathWorm.class, DataSerializers.BLOCK_POS);

    private static final int HOME_X = 24 ;
    private static final int HOME_Y = 25 ;
    private static final int HOME_Z = 26 ;
    private static final int VARIANT = 27;  // Example index for the hair color
    private static final int SCALE = 28;  // Example index for the hair color
    private static final int CONTROL_STATE = 29;  // Example index for the hair color
    private static final int WORM_AGE = 30;  // Example index for the hair color

    public static final int KEY_ATTACK = Keyboard.KEY_F;

    private Block spawnableBlock ;

    public int deathWormTargetSearchLength = 64;
    public double deathWormMaxHealth = 10D;
    public double deathWormAttackStrength = 3D;
    public boolean spawnDeathWorm = true;
    public boolean deathWormAttackMonsters = true;
    public int deathWormSpawnRate = 2;
    public int deathWormSpawnCheckChance = 3;

    public static Animation ANIMATION_BITE = Animation.create(10);
    @SideOnly(Side.CLIENT)
    public ChainBuffer tail_buffer;
    private int animationTick;
    private boolean willExplode = false;
    private int ticksTillExplosion = 60;
    private Animation currentAnimation;
    private EntityMultipart[] segments ;
    private boolean isSandNavigator;
    private EntityLookHelper lookHelper;
    private int growthCounter = 0;
    public PathNavigate navigator = new PathNavigate(this,this.worldObj) ;
    private EntityMoveHelper moveHelper = new EntityMoveHelper(this);

    public EntityDeathWorm(World worldIn) {
        super(worldIn);
        this.lookHelper = new IAFLookHelper(this);
        this.ignoreFrustumCheck = true;
        this.stepHeight = 1;
        this.setSize(0.8F, 0.8F);
        if (FMLCommonHandler.instance().getSide().isClient()) {
            tail_buffer = new ChainBuffer();
        }
        this.spawnableBlock = Blocks.sand;
        this.switchNavigator(false);
        this.tasks.addTask(0, new EntityGroundAIRide<>(this));
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.5D, true));
        this.tasks.addTask(3, new DeathWormAIFindSandTarget(this, 10));
        this.tasks.addTask(4, new DeathWormAIGetInSand(this, 1.0D));
        this.tasks.addTask(5, new DeathWormAIWander(this, 1));
        this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(3, new DeathwormAITargetItems(this, false, false));
        this.targetTasks.addTask(5, new DeathWormAITarget(this, EntityLivingBase.class, false, new Predicate<EntityLivingBase>() {
            @Override
            public boolean apply(@Nullable EntityLivingBase input) {
                if (EntityDeathWorm.this.riddenByEntity != null) {
                    if (EntityDeathWorm.this.isTamed()) {
                        return input instanceof EntityMob;
                    } else {
                        return (deathWormAttackMonsters ? input != null : (input instanceof EntityAnimal || input instanceof EntityPlayer)) && isAlive(input) && !(input instanceof EntityDragonBase && ((EntityDragonBase) input).isModelDead()) &&  EntityDeathWorm.this.getOwner() != input;
                    }
                } else return false;
            }
        }));
        initSegments(1);
    }

    public EntityDeathWorm(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v,v1,v2);
        this.setVariant(this.getRNG().nextInt(3));
        float size = 0.25F + (float) (Math.random() * 0.35F);
        this.setDeathWormScale(this.getRNG().nextInt(20) == 0 ? size * 4 : size);
        if (isSandBelow() && this.getScaleForAge() != 1) {
            this.motionY = -0.5F;
        }

    }

    public BlockPos getWormHome() {
        return new BlockPos(getWormHome_X(),getWormHome_Y(),getWormHome_Z());
    }

    public static boolean isAlive(EntityLivingBase entity) {
        return (!(entity instanceof IDeadMob) || !((IDeadMob) entity).isMobDead()) && !EntityGorgon.isStoneMob(entity);
    }

    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    public EntityLookHelper getLookHelper() {
        return this.lookHelper;
    }


    @Override
    public boolean getCanSpawnHere() {
        int i = MathHelper.floor_double(this.posX);
        int j = MathHelper.floor_double(this.boundingBox.minY);
        int k = MathHelper.floor_double(this.posZ);

        Block blockBelow = this.worldObj.getBlock(i, j - 1, k);

        return blockBelow == this.spawnableBlock
                && this.getRNG().nextInt(1 + deathWormSpawnCheckChance) == 0
                && this.worldObj.getBlockLightValue(i, j, k) > 8
                && super.getCanSpawnHere();
    }


    public void onUpdateParts() {
        for (Entity entity : segments) {
            if (entity != null) {
                entity.onUpdate();
            }
        }
    }

    protected int getExperiencePoints(EntityPlayer player) {
        return this.getScaleForAge() > 3 ? 20 : 10;
    }

    public void initSegments(float scale) {
        this.setScaleForAge(false);
        segments = new EntityMultipart[6];
        for (int i = 0; i < segments.length; i++) {
            segments[i] = new EntityMultipart(this, (-0.8F - (i * 0.8F)) * scale, 0, 0, 0.7F * scale, 0.7F * scale, 1);
            worldObj.spawnEntityInWorld(segments[i]);

        }
    }

    private void clearSegments() {
        for (Entity entity : segments) {
            if (entity != null) {
                entity.setDead();
                worldObj.removePlayerEntityDangerously(entity);
            }
        }
    }

    public void setExplosive(boolean explosive) {
        this.willExplode = true;
        this.ticksTillExplosion = 60;
    }

    public boolean attackEntityAsMob(Entity entityIn) {
        if (this.getAnimation() != ANIMATION_BITE) {
            this.setAnimation(ANIMATION_BITE);
            this.playSound(this.getScaleForAge() > 3 ? "examplemod:DEATHWORM_GIANT_ATTACK" : "examplemod:DEATHWORM_ATTACK", 1, 1);
        }
        if (this.getRNG().nextInt(3) == 0 && this.getScaleForAge() > 1 && this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            if (!MinecraftForge.EVENT_BUS.post(new GenericGriefEvent(this, entityIn.posX, entityIn.posY, entityIn.posZ))) {
                BlockLaunchExplosion explosion = new BlockLaunchExplosion(worldObj, this, entityIn.posX, entityIn.posY, entityIn.posZ, this.getScaleForAge());
                explosion.doExplosionA();
                explosion.doExplosionB(true);
            }
        }
        return false;
    }

    public void onDeath(DamageSource cause) {
        if (net.minecraftforge.common.ForgeHooks.onLivingDeath(this, cause)) return;
        clearSegments();
        if (!this.dead) {
            Entity entity = cause.getSourceOfDamage();
            EntityLivingBase entitylivingbase = this.func_94060_bK();

            if (this.scoreValue >= 0 && entitylivingbase != null) {
                // entitylivingbase.awardKillScore(this, this.scoreValue, cause);
            }

            if (entity != null && !(entity instanceof IProjectile)) {
                entity.onKillEntity(this);
            }

            this.dead = true;
            //this.getCombatTracker().reset();

            if (!this.worldObj.isRemote) {
                //int i = net.minecraftforge.common.ForgeHooks.getLootingLevel(this, entity, cause);
                int i = 0;

                captureDrops = true;
                capturedDrops.clear();

                if ( this.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
                    boolean flag = this.recentlyHit > 0;
                    this.dropFewItems(flag, i);
                }

                captureDrops = false;

                if (!net.minecraftforge.common.ForgeHooks.onLivingDrops(this, cause, capturedDrops, i, recentlyHit > 0,0)) {
                    for (EntityItem item : capturedDrops) {
                        worldObj.spawnEntityInWorld(item);
                        item.posY = this.getSurface((int) item.posX, (int) item.posY, (int) item.posZ);
                    }
                }
            }

            this.worldObj.setEntityState(this, (byte) 3);
        }
    }

    public void fall(float distance, float damageMultiplier) {
    }

    @Nullable
    private EntityItem dropItemAt(ItemStack stack, double x, double y, double z) {
        EntityItem entityitem = new EntityItem(this.worldObj, x, y, z, stack);
        entityitem.delayBeforeCanPickup = 10;  // Default pickup delay
        if (captureDrops)
            this.capturedDrops.add(entityitem);
        else
            this.worldObj.spawnEntityInWorld(entityitem);
        return entityitem;
    }

//    @Nullable
//    protected ResourceLocation getLootTable() {
//        switch (this.getVariant()) {
//            case 0:
//                return this.getScaleForAge() > 3 ? TAN_GIANT_LOOT : TAN_LOOT;
//            case 1:
//                return this.getScaleForAge() > 3 ? WHITE_GIANT_LOOT : WHITE_LOOT;
//            case 2:
//                return this.getScaleForAge() > 3 ? RED_GIANT_LOOT : RED_LOOT;
//        }
//        return null;
//    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable ageable) {
        return null;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        if (this.dataWatcher == null) {
            this.dataWatcher = new DataWatcher(this);
        }
        this.dataWatcher.addObject(VARIANT, 0);        // Integer for hair color
        this.dataWatcher.addObject(SCALE, Float.valueOf(1F));
        this.dataWatcher.addObject(CONTROL_STATE, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(WORM_AGE, Integer.valueOf(10));
        this.dataWatcher.addObject(HOME_X, BlockPos.ORIGIN.getX());
        this.dataWatcher.addObject(HOME_Y, BlockPos.ORIGIN.getY());
        this.dataWatcher.addObject(HOME_Z, BlockPos.ORIGIN.getZ());
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Variant", this.getVariant());
        compound.setInteger("GrowthCounter", this.growthCounter);
        compound.setFloat("Scale", this.getScale());
        compound.setInteger("WormAge", this.getWormAge());
        compound.setInteger("WormHome_X", this.getWormHome_X());
        compound.setInteger("WormHome_Y", this.getWormHome_Y());
        compound.setInteger("WormHome_Z", this.getWormHome_Z());

        compound.setBoolean("WillExplode", this.willExplode);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.setVariant(compound.getInteger("Variant"));
        this.growthCounter = compound.getInteger("GrowthCounter");
        this.setDeathWormScale(compound.getFloat("Scale"));
        this.setWormAge(compound.getInteger("WormAge"));
        this.setWormHome_X(compound.getInteger("WormHome_X"));
        this.setWormHome_Y(compound.getInteger("WormHome_Y"));
        this.setWormHome_Z(compound.getInteger("WormHome_Z"));

        this.willExplode = compound.getBoolean("WillExplode");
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
        return Byte.valueOf(dataWatcher.getWatchableObjectByte(CONTROL_STATE));
    }

    public void setControlState(byte state) {
        dataWatcher.updateObject(CONTROL_STATE, Byte.valueOf(state));
    }

    public int getVariant() {
        return Integer.valueOf(this.dataWatcher.getWatchableObjectInt(VARIANT));
    }

    public void setVariant(int variant) {
        this.dataWatcher.updateObject(VARIANT, Integer.valueOf(variant));
    }

    public int getWormHome_X() {
        return this.dataWatcher.getWatchableObjectInt(HOME_X);
    }
    public int getWormHome_Y() {
        return this.dataWatcher.getWatchableObjectInt(HOME_Y);
    }
    public int getWormHome_Z() {
        return this.dataWatcher.getWatchableObjectInt(HOME_Z);
    }

    public void setWormHome_X(int home_x) {
        this.dataWatcher.updateObject(HOME_X, home_x);
    }
    public void setWormHome_Y(int home_y) {
        this.dataWatcher.updateObject(HOME_Y, home_y);
    }
    public void setWormHome_Z(int home_z) {
        this.dataWatcher.updateObject(HOME_Z, home_z);
    }

    public int getWormAge() {
        return Math.max(1, Integer.valueOf(dataWatcher.getWatchableObjectInt(WORM_AGE)));
    }

    public void setWormAge(int age) {
        this.dataWatcher.updateObject(WORM_AGE, Integer.valueOf(age));
    }

    public float getScale() {
        return Float.valueOf(this.dataWatcher.getWatchableObjectFloat(SCALE));
    }

    public float getScaleForAge() {
        return this.getScale() * (this.getWormAge() / 5F);
    }

    @Override
    public void setScaleForAge(boolean baby) {
        this.setScale(Math.min(this.getScaleForAge(), 7F));
    }

    public void setDeathWormScale(float scale) {
        this.dataWatcher.updateObject(SCALE, Float.valueOf(scale));
        this.updateAttributes();
        clearSegments();
        if (!this.worldObj.isRemote) {
            initSegments(scale * (this.getWormAge() / 5F));
            ExampleMod.NETWORK_WRAPPER.sendToAll(new MessageDeathWormHitbox(this.getEntityId(), scale * (this.getWormAge() / 5F)));
        }
    }

    @Override
    @Nullable
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingdata) {
        livingdata = super.onSpawnWithEgg(livingdata);
        this.setVariant(this.getRNG().nextInt(3));
        float size = 0.25F + (float) (Math.random() * 0.35F);
        this.setDeathWormScale(this.getRNG().nextInt(20) == 0 ? size * 4 : size);
        if (isSandBelow() && this.getScaleForAge() != 1) {
            this.motionY = -0.5F;
        }
        return livingdata;
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(deathWormAttackStrength);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(deathWormMaxHealth);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(Math.min(2048, deathWormTargetSearchLength));
        //this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(3.0D);
    }

    public boolean isDirectPathBetweenPoints(Vec3 vec1, Vec3 vec2) {
        MovingObjectPosition movingobjectposition = this.worldObj.func_147447_a(vec1, Vec3.createVectorHelper(vec2.xCoord, vec2.yCoord + (double)this.height * 0.5, vec2.zCoord), false, true, false);
        return movingobjectposition == null || movingobjectposition.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
    }

    private void swimAround() {
        if (this.getEntityToAttack() != null) {
            if (!this.isDirectPathBetweenPoints(Vec3.createVectorHelper(this.posX, this.posY, this.posZ), Vec3.createVectorHelper((double)this.getEntityToAttack().posX, (double)this.getEntityToAttack().posY, (double)this.getEntityToAttack().posZ))) {
                //  this.entityToAttack = null;
            }

            if (!this.isTargetInWater() || this.getDistance((double)this.getEntityToAttack().posX, (double)this.getEntityToAttack().posY, (double)this.getEntityToAttack().posZ) < 1.7799999713897705) {
                //    this.entityToAttack = null;
            }

            this.swimTowardsTarget();
        }

    }

    protected boolean isTargetInWater() {
        return this.getEntityToAttack() != null && this.worldObj.getBlock((int) this.getEntityToAttack().posX, (int) this.getEntityToAttack().posY -1, (int) this.getEntityToAttack().posZ).getMaterial() == Material.sand && this.worldObj.getBlock((int) this.getEntityToAttack().posX, (int) (this.getEntityToAttack().posY-1), (int) this.getEntityToAttack().posZ).getMaterial() == Material.sand;
    }

    private boolean isPathOnHighGround() {
        if (this.navigator != null && this.navigator.getPath() != null && this.navigator.getPath().getFinalPathPoint() != null) {
            BlockPos target = new BlockPos(this.navigator.getPath().getFinalPathPoint().xCoord, this.navigator.getPath().getFinalPathPoint().yCoord, this.navigator.getPath().getFinalPathPoint().zCoord);
            BlockPos siren = new BlockPos(this);
            return worldObj.isAirBlock(siren.up().getX(),siren.up().getY(),siren.up().getZ()) && worldObj.isAirBlock(target.up().getX(),target.up().getY(),target.up().getZ()) && target.getY() >= siren.getY();
        }
        return false;
    }

    public void swimTowardsTarget() {
        if (this.getEntityToAttack() != null  && this.isInSand()) {
            double targetX = (double)this.getEntityToAttack().posX + 0.5 - this.posX;
            double targetY = (double)this.getEntityToAttack().posY + 1.0 - this.posY;
            double targetZ = (double)this.getEntityToAttack().posZ + 0.5 - this.posZ;
            this.motionX += (Math.signum(targetX) * 0.5 - this.motionX) * 0.100000000372529 * 4.0 * (double)((false) ? 1.0F : 0.75F);
            this.motionY += (Math.signum(targetY) * 0.5 - this.motionY) * 0.100000000372529 * 4.0;
            this.motionZ += (Math.signum(targetZ) * 0.5 - this.motionZ) * 0.100000000372529 * 4.0 * (double)((false) ? 1.0F : 0.75F);
            float angle = (float)(Math.atan2(this.motionZ, this.motionX) * 180.0 / Math.PI) - 90.0F;
            float rotation = MathHelper.wrapAngleTo180_float(angle - this.rotationYaw);
            this.moveForward = 0.5F;
            this.rotationYaw += rotation;
        }

    }


    @Override
    public void updateRiderPosition() {
        super.updateRiderPosition();
        if (this.riddenByEntity != null) {
            Entity passenger = this.riddenByEntity;
            renderYawOffset = rotationYaw;
            this.rotationYaw = passenger.rotationYaw;
            float radius = -0.5F * this.getScaleForAge();
            float angle = (0.01745329251F * this.renderYawOffset);
            double extraX = radius * MathHelper.sin((float) (Math.PI + angle));
            double extraZ = radius * MathHelper.cos(angle);
            passenger.setPosition(this.posX + extraX, this.posY + this.getEyeHeight() - 0.55F+1.5, this.posZ + extraZ);
        }
    }

    @Nullable
    public Entity getControllingPassenger() {
        Entity passenger = this.riddenByEntity; {
            if (passenger instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) passenger;
                return player;
            }
        }
        return null;
    }

    public boolean interact(EntityPlayer player) {
        if (player.getHeldItem() != null && player.getHeldItem().interactWithEntity(player, this)) {
            return true;
        }
        if (this.getWormAge() > 4 && !player.isRiding() && player.getHeldItem() != null && player.getHeldItem().getItem() == Items.fishing_rod && player.getHeldItem().getItem() == Items.fishing_rod && !this.worldObj.isRemote) {
            player.mountEntity(this);
            return true;
        }
        return super.interact(player);
    }

    private void switchNavigator(boolean inSand) {
        if (inSand) {
            this.moveHelper = new EntityDeathWorm.SandMoveHelper();
            this.navigator = new PathNavigateDeathWormSand(this, worldObj);
            this.isSandNavigator = true;
        } else {
            this.moveHelper = new EntityMoveHelper(this);
            this.navigator = new PathNavigateDeathWormLand(this, worldObj);
            this.isSandNavigator = false;
        }
    }

    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.inWall || source == DamageSource.fallingBlock) {
            return false;
        }
        if (this.riddenByEntity != null && source.getSourceOfDamage() != null && this.getControllingPassenger() != null && source.getSourceOfDamage() == this.getControllingPassenger()) {
            return false;
        }

        if (source.getEntity() != this && source.getEntity() != null) {
            setEntityToAttack(source.getEntity());
        }

        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int lootingLevel) {
        switch (this.getVariant()) {
            case 2: {
                int muttonCount = this.rand.nextInt(3); // generates values 0 through 10
                if (muttonCount > 0) {
                    this.entityDropItem(new ItemStack(ExampleMod.itemDeathwormChitenW, muttonCount), 0.0F);
                }
                break;
            }
            case 1: {
                int muttonCount = this.rand.nextInt(3); // generates values 0 through 10
                if (muttonCount > 0) {
                    this.entityDropItem(new ItemStack(ExampleMod.itemDeathwormChitenR, muttonCount), 0.0F);
                }
                break;
            }
            default: {
                int muttonCount = this.rand.nextInt(3); // generates values 0 through 10
                if (muttonCount > 0) {
                    this.entityDropItem(new ItemStack(ExampleMod.itemDeathwormChitenY, muttonCount), 0.0F);
                }
                break;
            }


        }
        int muttonCount = this.rand.nextInt(3); // generates values 0 through 10
        if (muttonCount > 0) {
            this.entityDropItem(new ItemStack(Items.rotten_flesh, muttonCount), 0.0F);
        }

        ItemStack egg = new ItemStack(ExampleMod.itemDeathwormEgg) ;

        if (this.rand.nextFloat() < 0.333F) {
            int dam = 0;
            if (this.getScale() > 3) {
                dam = 1;
            }
            egg.setItemDamage(dam);

            this.entityDropItem(egg, 0.0F);
        }
    }

    @Override
    public void knockBack(Entity attacker, float strength, double ratioX, double ratioZ) {
        if (this.getScale() > 3) {
            return;
        } else {
            super.knockBack(attacker,strength,ratioX,ratioZ);
        }
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.riddenByEntity != null && this.canBeSteered()) {
            EntityLivingBase rider = (EntityLivingBase) this.getControllingPassenger();
            if (rider != null) {
                // Sync rotation with rider
                this.prevRotationYaw = this.rotationYaw;
                this.rotationYaw = rider.rotationYaw;
                this.rotationPitch = rider.rotationPitch;
                this.setRotation(this.rotationYaw, this.rotationPitch);

                // Calculate direction vector from rider's yaw
                float yawRad = this.rotationYaw * (float)Math.PI / 180.0F;
                double lookX = -MathHelper.sin(yawRad);
                double lookZ = MathHelper.cos(yawRad);

                double speed = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * this.getScaleForAge() *1.2;
                this.motionX = lookX * speed;
                this.motionZ = lookZ * speed;

                double d0 = this.posY;
                this.prevLimbSwingAmount = this.limbSwingAmount;
                d0 = this.posX - this.prevPosX;
                double d1 = this.posZ - this.prevPosZ;
                float f6 = MathHelper.sqrt_double(d0 * d0 + d1 * d1) * 4.0F;

                if (f6 > 1.0F) {
                    f6 = 1.0F;
                }
                this.limbSwingAmount += (float) ((f6 - this.limbSwingAmount) * 0.4F * speed);
                this.limbSwing += this.limbSwingAmount;

                // Slight Y motion correction when not on ground
                if (!this.onGround) {
                    this.motionY -= 0.08D;
                }

                this.moveEntity(this.motionX, this.motionY, this.motionZ);

                this.motionX *= 0.91D;
                this.motionY *= 0.98D;
                this.motionZ *= 0.91D;
                return;
            }
        }

        // Default behavior if not being ridden
        if (this.isInSand()) {
            this.moveEntityWithHeadingWater(strafe, forward);
        } else {
            super.moveEntityWithHeading(strafe, forward);
        }
    }


    public void moveEntityWithHeadingWater(float x, float z) {
        double d0;
        if (!this.worldObj.isRemote) {
            float f4;
            float f5;
            if (this.isInSand()) {
                d0 = this.posY;
                f4 = 0.8F;
                f5 = 0.02F;
                this.moveEntity(this.motionX, this.motionY, this.motionZ);
                this.motionX *= (double)f4;
                this.motionX *= 0.900000011920929;
                this.motionY *= 0.900000011920929;
                this.motionZ *= 0.900000011920929;
                this.motionZ *= (double)f4;
            } else {
                float f2 = 0.91F;
                if (this.onGround && this.isInSand()) {
                    this.jump();
                }

                if (this.onGround && !this.isInSand()) {
                    f2 = this.worldObj.getBlock(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ)).slipperiness * 0.91F;
                }

                float f3 = 0.16277136F / (f2 * f2 * f2);
                if (this.onGround && !this.isInSand()) {
                    f4 = this.getAIMoveSpeed() * f3;
                } else {
                    f4 = this.jumpMovementFactor;
                }

                this.moveFlying(x, z, f4);
                f2 = 0.91F;
                if (this.onGround && !this.isInSand()) {
                    f2 = this.worldObj.getBlock(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ)).slipperiness * 0.91F;
                }

                if (this.isOnLadder()) {
                    f5 = 0.15F;
                    this.motionX = MathHelper.clamp_double(this.motionX, (double)(-f5), (double)f5);
                    this.motionZ = MathHelper.clamp_double(this.motionZ, (double)(-f5), (double)f5);
                    this.fallDistance = 0.0F;
                    if (this.motionY < -0.15) {
                        this.motionY = -0.15;
                    }
                }

                this.moveEntity(this.motionX, this.motionY, this.motionZ);
                if (this.isCollidedHorizontally && this.isOnLadder()) {
                    this.motionY = 0.2;
                }

                if ((!this.worldObj.isRemote || this.worldObj.blockExists((int)this.posX, 0, (int)this.posZ)) && this.worldObj.getChunkFromBlockCoords((int)this.posX, (int)this.posZ).isChunkLoaded) {
                    this.motionY -= 0.08;
                } else if (this.posY > 0.0) {
                    this.motionY = -0.1;
                } else {
                    this.motionY = 0.0;
                }

                this.motionY *= 0.9800000190734863;
                this.motionX *= (double)f2;
                this.motionZ *= (double)f2;
            }
        }

        this.prevLimbSwingAmount = this.limbSwingAmount;
        d0 = this.posX - this.prevPosX;
        double d1 = this.posZ - this.prevPosZ;
        float f6 = MathHelper.sqrt_double(d0 * d0 + d1 * d1) * 4.0F;
        if (f6 > 1.0F) {
            f6 = 1.0F;
        }

        this.limbSwingAmount += (f6 - this.limbSwingAmount) * 0.4F;
        this.limbSwing += this.limbSwingAmount;
    }


    public boolean checkBlockCollision(AxisAlignedBB bb) {
        int minX = MathHelper.floor_double(bb.minX);
        int maxX = MathHelper.ceiling_double_int(bb.maxX);
        int minY = MathHelper.floor_double(bb.minY);
        int maxY = MathHelper.ceiling_double_int(bb.maxY);
        int minZ = MathHelper.floor_double(bb.minZ);
        int maxZ = MathHelper.ceiling_double_int(bb.maxZ);

        for (int x = minX; x < maxX; ++x) {
            for (int y = minY; y < maxY; ++y) {
                for (int z = minZ; z < maxZ; ++z) {
                    Block block = this.worldObj.getBlock(x, y, z);
                    if (block.getMaterial() != Material.air && block.getMaterial() != Material.sand) {
                        return true;
                    }
                }
            }
        }

        return false;
    }


    @Override
    public boolean isEntityInsideOpaqueBlock() {
        for (int i = 0; i < 8; ++i) {
            int x = MathHelper.floor_double(
                    this.posX + (((i >> 1) & 1) - 0.5F) * this.width * 0.8F);
            int y = MathHelper.floor_double(
                    this.posY + (((i >> 0) & 1) - 0.5F) * 0.1F + this.getEyeHeight());
            int z = MathHelper.floor_double(
                    this.posZ + (((i >> 2) & 1) - 0.5F) * this.width * 0.8F);

            Block block = this.worldObj.getBlock(x, y, z);
            if (block.isOpaqueCube() && block.getMaterial() != Material.sand) {
                return true;
            }
        }
        return false;
    }



    protected boolean pushOutOfBlocks(double x, double y, double z) {
        int bx = MathHelper.floor_double(x);
        int by = MathHelper.floor_double(y);
        int bz = MathHelper.floor_double(z);
        double dx = x - bx;
        double dy = y - by;
        double dz = z - bz;

        AxisAlignedBB aabb = this.boundingBox;
        if (this.worldObj.getCollidingBoundingBoxes(this, aabb).isEmpty()) {
            return false;
        } else {
            double minOffset = Double.MAX_VALUE;
            int pushDirection = -1; // 0 = X-, 1 = X+, 2 = Z-, 3 = Z+, 4 = Y+

            if (!isBlockFullCube(bx - 1, by, bz) && dx < minOffset) {
                minOffset = dx;
                pushDirection = 0;
            }
            if (!isBlockFullCube(bx + 1, by, bz) && 1.0D - dx < minOffset) {
                minOffset = 1.0D - dx;
                pushDirection = 1;
            }
            if (!isBlockFullCube(bx, by, bz - 1) && dz < minOffset) {
                minOffset = dz;
                pushDirection = 2;
            }
            if (!isBlockFullCube(bx, by, bz + 1) && 1.0D - dz < minOffset) {
                minOffset = 1.0D - dz;
                pushDirection = 3;
            }
            if (!isBlockFullCube(bx, by + 1, bz) && 1.0D - dy < minOffset) {
                minOffset = 1.0D - dy;
                pushDirection = 4;
            }

            float f = this.rand.nextFloat() * 0.2F + 0.1F;

            switch (pushDirection) {
                case 0: // X-
                    this.motionX = -f;
                    this.motionY *= 0.75D;
                    this.motionZ *= 0.75D;
                    break;
                case 1: // X+
                    this.motionX = f;
                    this.motionY *= 0.75D;
                    this.motionZ *= 0.75D;
                    break;
                case 2: // Z-
                    this.motionX *= 0.75D;
                    this.motionY *= 0.75D;
                    this.motionZ = -f;
                    break;
                case 3: // Z+
                    this.motionX *= 0.75D;
                    this.motionY *= 0.75D;
                    this.motionZ = f;
                    break;
                case 4: // Y+
                    this.motionX *= 0.75D;
                    this.motionY = f;
                    this.motionZ *= 0.75D;
                    break;
                default:
                    return false;
            }

            return true;
        }
    }

    private boolean isBlockFullCube(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y, z);
        if (block.getMaterial() == Material.sand) {
            return false;
        }

        AxisAlignedBB aabb = block.getCollisionBoundingBoxFromPool(worldObj, x, y, z);
        return aabb != null && (aabb.maxX - aabb.minX) >= 1.0D &&
                (aabb.maxY - aabb.minY) >= 1.0D &&
                (aabb.maxZ - aabb.minZ) >= 1.0D;
    }

    private void updateAttributes() {
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(Math.min(0.2D, 0.15D * this.getScaleForAge()));
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(Math.max(1, deathWormAttackStrength * this.getScaleForAge()));
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(Math.max(6, deathWormMaxHealth * this.getScaleForAge()));
        this.setHealth((float) this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue());
    }

    public void onKillEntity(EntityLivingBase entityLivingIn) {
        if (this.isTamed()) {
            this.heal(14);
        }
    }

    public void setEntityToAttack(Entity entity) {
        this.entityToAttack = entity;
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (isInSand()) {
            this.fallDistance = 0;
        }

        if (!isInSandStrict() && isSandBelow() && this.getEntityToAttack() == null && this.riddenByEntity == null && this.getOwner() == null) {
            this.posY = this.posY -0.5;
        }

        if (isInSand()) {
            this.noClip = true;
        }

        if (this.riddenByEntity == null && this.getEntityToAttack() == null) {

            double range = 10.0D;
            // Create an AABB around the wearer. (1.7.10 uses AxisAlignedBB.getBoundingBox)
            AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                    this.posX - range, this.posY - range, this.posZ - range,
                    this.posX + range, this.posY + range, this.posZ + range
            );
            List<EntityLivingBase> entities = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
            for (EntityLivingBase entity : entities) {
                if (!isOnSameTeam(entity) && entity != this.riddenByEntity && !(entity instanceof EntityDeathWorm)) {
                    if (this.getOwner() == null) {
                        if (!(entity instanceof EntityPlayer)) {
                            this.setEntityToAttack(entity);
                        } else if (!((EntityPlayer) entity).capabilities.isCreativeMode) {
                            this.setEntityToAttack(entity);
                        }
                    } else if (entity instanceof EntityMob) {
                        this.setEntityToAttack(entity);
                    }
                }
            }

        }

        this.swimAround();
        if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL && this.getEntityToAttack() instanceof EntityPlayer) {
            this.entityToAttack = null;
        }
        if (this.willExplode) {
            if (this.ticksTillExplosion == 0) {
                boolean b = !MinecraftForge.EVENT_BUS.post(new GenericGriefEvent(this, posX, posY, posZ));
                worldObj.newExplosion(null, this.posX, this.posY, this.posZ, 2.5F * this.getScaleForAge(), false, this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") && b);
            } else {
                this.ticksTillExplosion--;
            }
        }
        if (this.ticksExisted == 1) {
            initSegments(this.getScaleForAge());
        }
        if (growthCounter > 1000 && this.getWormAge() < 5) {
            growthCounter = 0;
            this.setWormAge(Math.min(5, this.getWormAge() + 1));
            this.clearSegments();
            this.heal(15);
            this.setDeathWormScale(this.getScale());
            if (worldObj.isRemote) {
                for (int i = 0; i < 10 * this.getScaleForAge(); i++) {
                    this.worldObj.spawnParticle("happyVillager", this.posX + (double) (this.rand.nextFloat() * this.width * 2.0F) - (double) this.width, this.getSurface((int) Math.floor(this.posX), (int) Math.floor(this.posY), (int) Math.floor(this.posZ)) + 0.5F, this.posZ + (double) (this.rand.nextFloat() * this.width * 2.0F) - (double) this.width, this.rand.nextGaussian() * 0.02D, this.rand.nextGaussian() * 0.02D, this.rand.nextGaussian() * 0.02D);
                    for (int j = 0; j < segments.length; j++) {
                        this.worldObj.spawnParticle("happyVillager", segments[j].posX + (double) (this.rand.nextFloat() * segments[j].width * 2.0F) - (double) segments[j].width, this.getSurface((int) Math.floor(segments[j].posX), (int) Math.floor(segments[j].posY), (int) Math.floor(segments[j].posZ)) + 0.5F, segments[j].posZ + (double) (this.rand.nextFloat() * segments[j].width * 2.0F) - (double) segments[j].width, this.rand.nextGaussian() * 0.02D, this.rand.nextGaussian() * 0.02D, this.rand.nextGaussian() * 0.02D);
                    }
                }
            }
        }
        if (this.getWormAge() < 5) {
            growthCounter++;
        }
        if (this.getControllingPassenger() != null) {
            if (this.isEntityInsideOpaqueBlock()) {
                this.motionY = 2;
                this.noClip = true;
            } else {
                this.noClip = false;
            }

        }
        if (this.getControllingPassenger() != null && this.getEntityToAttack() != null) {
            this.getNavigator().clearPathEntity();
            this.entityToAttack = (null);
        }
        if (this.getEntityToAttack() == null) {
            this.rotationPitch = 0;
        } else {
            this.faceEntity(this.getEntityToAttack(), 10.0F, 10.0F);
            double dist = this.getDistanceSqToEntity(this.getEntityToAttack());
            if (dist >= 0.0D * getScaleForAge() && dist <= 16.0D * getScaleForAge() && (this.isInSand() || this.onGround) && this.rand.nextFloat() < 0.333F) {
                double d0 = this.getEntityToAttack().posX - this.posX;
                double d1 = this.getEntityToAttack().posZ - this.posZ;
                float leap = MathHelper.sqrt_double(d0 * d0 + d1 * d1);
                if ((double) leap >= 1.0E-4D) {
                    this.motionX += d0 / (double) leap * 0.800000011920929D + this.motionX * 0.20000000298023224D;
                    this.motionZ += d1 / (double) leap * 0.800000011920929D + this.motionZ * 0.20000000298023224D;
                }
                this.motionY = 0.5F;
                this.setAnimation(ANIMATION_BITE);
            }
            if (dist < Math.min(4, 4D * getScaleForAge()) && this.getAnimation() == ANIMATION_BITE) {
                float f = (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
                this.getEntityToAttack().attackEntityFrom(DamageSource.causeMobDamage(this), f);
                this.motionY /= 2.0D;
                this.motionY -= 0.4;
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partialTicks) {
        int x = MathHelper.floor_double(this.posX);
        int z = MathHelper.floor_double(this.posZ);
        int y = MathHelper.floor_double(this.posY + this.getEyeHeight());

        Block block = worldObj.getBlock(x, y, z);
        if (block.getMaterial() == Material.sand || this.isEntityInsideOpaqueBlock()) {
            y = worldObj.getHeightValue(x, z);
        }

        return worldObj.getLightBrightnessForSkyBlocks(x, y, z, 0);
    }


    public int getSurface(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        while (!worldObj.isAirBlock(pos.getX(),pos.getY(),pos.getZ())) {
            pos = pos.up();
        }
        return pos.getY();
    }

    @Nullable
    protected String getLivingSound() {
        return this.getScaleForAge() > 3 ? "examplemod:DEATHWORM_GIANT_IDLE" : "examplemod:DEATHWORM_IDLE";
    }


    @Override
    protected String getHurtSound() {
        return this.getScaleForAge() > 3 ? "examplemod:DEATHWORM_GIANT_HURT" : "examplemod:DEATHWORM_HURT";
    }

    @Nullable
    protected String getDeathSound() {
        return this.getScaleForAge() > 3 ? "examplemod:DEATHWORM_GIANT_DIE" : "examplemod:DEATHWORM_DIE";
    }

    public Entity getLowestRidingEntity(Entity entity) {
        while (entity.ridingEntity != null) {
            entity = entity.ridingEntity;
        }
        return entity;
    }

    public boolean onSameTeam(Entity entity1, Entity entity2) {
        Entity owner1 = null;
        Entity owner2 = null;

        // Manual fallback team check (since isOnSameTeam doesn't exist in 1.7.10)
        boolean def = false;
        if (((EntityLivingBase) entity1).getTeam() != null && ((EntityLivingBase) entity2).getTeam() != null) {
            def = ((EntityLivingBase) entity1).getTeam().isSameTeam(((EntityLivingBase) entity2).getTeam());
        }

        if (entity1 instanceof EntityTameable) {
            owner1 = ((EntityTameable) entity1).getOwner();
        }
        if (entity2 instanceof EntityTameable) {
            owner2 = ((EntityTameable) entity2).getOwner();
        }

        if (entity1 instanceof EntityMultipart) {
            Entity parent = ((EntityMultipart) entity1).getParent();
            if (parent instanceof EntityTameable) {
                owner1 = ((EntityTameable) parent).getOwner();
            }
        }

        if (entity2 instanceof EntityMultipart) {
            Entity parent = ((EntityMultipart) entity2).getParent();
            if (parent instanceof EntityTameable) {
                owner2 = ((EntityTameable) parent).getOwner();
            }
        }

        if (owner1 != null && owner2 != null) {
            return owner1.isEntityEqual(owner2);
        }

        return def;
    }



    public EntityLivingBase riderLookingAtEntity(final EntityLivingBase dragon, final EntityLivingBase rider, double dist) {
        Vec3 eyePos = Vec3.createVectorHelper(
                rider.posX,
                rider.posY + (double) rider.getEyeHeight(),
                rider.posZ
        );
        Vec3 lookVec = rider.getLook(1.0F);
        Vec3 endVec = eyePos.addVector(lookVec.xCoord * dist, lookVec.yCoord * dist, lookVec.zCoord * dist);

        Entity pointedEntity = null;
        double closest = dist;

        List<Entity> list = rider.worldObj.getEntitiesWithinAABBExcludingEntity(
                rider,
                rider.boundingBox.expand(lookVec.xCoord * dist, lookVec.yCoord * dist, lookVec.zCoord * dist).expand(1.0D, 1.0D, 1.0D)
        );

        for (Entity entity : list) {
            if (entity == null || !entity.canBeCollidedWith()) continue;
            if (!(entity instanceof EntityLivingBase)) continue;
            if (entity.isEntityEqual(dragon)) continue;
            if (((EntityLivingBase) entity).getTeam() != null && ((EntityLivingBase) entity).getTeam().isSameTeam(dragon.getTeam())) continue;
            if (entity instanceof IDeadMob && ((IDeadMob) entity).isMobDead()) continue;
            if (onSameTeam(dragon, entity)) continue;

            float border = entity.getCollisionBorderSize();
            AxisAlignedBB aabb = entity.boundingBox.expand(border + 2.0F, border + 2.0F, border + 2.0F);
            MovingObjectPosition mop = aabb.calculateIntercept(eyePos, endVec);

            if (aabb.isVecInside(eyePos)) {
                if (closest >= 0.0D) {
                    pointedEntity = entity;
                    closest = 0.0D;
                }
            } else if (mop != null) {
                double hitDist = eyePos.distanceTo(mop.hitVec);
                if (hitDist < closest || closest == 0.0D) {
                    if (getLowestRidingEntity(entity) == getLowestRidingEntity(rider) && !rider.canRiderInteract()) {
                        if (closest == 0.0D) {
                            pointedEntity = entity;
                        }
                    } else {
                        pointedEntity = entity;
                        closest = hitDist;
                    }
                }
            }
        }

        return (EntityLivingBase) pointedEntity;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return this.boundingBox;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        onUpdateParts();
        if (this.attack() && this.getControllingPassenger() != null && this.getControllingPassenger() instanceof EntityPlayer) {
            EntityLivingBase target = riderLookingAtEntity(this, (EntityPlayer) this.getControllingPassenger(), 3);
            if (this.getAnimation() != ANIMATION_BITE) {
                this.setAnimation(ANIMATION_BITE);
                this.playSound(this.getScaleForAge() > 3 ? "examplemod:DEATHWORM_GIANT_ATTACK" : "examplemod:DEATHWORM_ATTACK", 1, 1);
                if (this.getRNG().nextInt(3) == 0 && this.getScaleForAge() > 1) {
                    float radius = 1.5F * this.getScaleForAge();
                    float angle = (0.01745329251F * this.renderYawOffset);
                    double extraX = radius * MathHelper.sin((float) (Math.PI + angle));
                    double extraZ = radius * MathHelper.cos(angle);
                    BlockLaunchExplosion explosion = new BlockLaunchExplosion(worldObj, this, this.posX + extraX, this.posY - this.getEyeHeight(), this.posZ + extraZ, this.getScaleForAge() * 0.75F);
                    explosion.doExplosionA();
                    explosion.doExplosionB(true);
                }
            }
            if (target != null) {
                target.attackEntityFrom(DamageSource.causeMobDamage(this), ((int) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue()));
            }
        }
        if (!this.isInSand()) {
            this.noClip = false;
        } else {
            int sx = MathHelper.floor_double(this.posX);
            int sy = this.getSurface(sx, MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)) - 1;
            int sz = MathHelper.floor_double(this.posZ);
            Block block = this.worldObj.getBlock(sx, sy, sz);
            int blockId = Block.getIdFromBlock(block);

            if (block.isOpaqueCube()) {
                if (worldObj.isRemote) {
                    this.spawnCrackParticles(sx, sy, sz, blockId, block);
                }
            }

            if (this.ticksExisted % 10 == 0) {
                this.playSound("step.sand", 1, 0.5F); // Replacing SoundEvents.BLOCK_SAND_BREAK
            }

        }
        if (this.up() && this.onGround) {
            this.jump();
        }
        if (isInSand() && !this.isSandNavigator) {
            switchNavigator(true);
        }
        if (!isInSandStrict() && this.isSandNavigator) {
            switchNavigator(false);
        }
        if (worldObj.isRemote) {
            tail_buffer.calculateChainSwingBuffer(90, 20, 5F, this);
        }
        if (this.getControllingPassenger() != null) {
            this.noClip = false;
            this.pushOutOfBlocks(this.posX, (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0D, this.posZ);
            if (isSandBelow()) {
                if (worldObj.isRemote) {
                    this.spawnCrackParticles(MathHelper.floor_double(this.posX),
                            this.getSurface(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)),
                            MathHelper.floor_double(this.posZ),
                            Block.getIdFromBlock(Blocks.sand),
                            this.worldObj.getBlock(MathHelper.floor_double(this.posX),
                                    this.getSurface(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)),
                                    MathHelper.floor_double(this.posZ)));
                }
            }
        }
        if (worldObj.isRemote) {
            this.updateClientControls();
        }
        AnimationHandler.INSTANCE.updateAnimations(this);
    }
    private void spawnCrackParticles(int x, int y, int z, int blockId, Block block) {
        double px = this.posX + (this.rand.nextFloat() * this.width * 2.0F) - this.width;
        double py = y + 0.5F;
        double pz = this.posZ + (this.rand.nextFloat() * this.width * 2.0F) - this.width;
        int meta = block.getDamageValue(worldObj, x, y, z); // or 0 if fixed

        this.worldObj.spawnParticle("blockcrack_" + blockId + "_" + meta, px, py, pz,
                this.rand.nextGaussian() * 0.02D,
                this.rand.nextGaussian() * 0.02D,
                this.rand.nextGaussian() * 0.02D);

        for (int i = 0; i < this.segments.length; i++) {
            double sx = this.segments[i].prevPosX + (this.rand.nextFloat() * this.segments[i].width * 2.0F) - this.segments[i].width;
            double sy = this.getSurface((int) this.segments[i].prevPosX, (int) this.segments[i].prevPosY, (int) this.segments[i].prevPosZ) + 0.5F;
            double sz = this.segments[i].prevPosZ + (this.rand.nextFloat() * this.segments[i].width * 2.0F) - this.segments[i].width;

            this.worldObj.spawnParticle("blockcrack_" + blockId + "_" + meta, sx, sy, sz,
                    this.rand.nextGaussian() * 0.02D,
                    this.rand.nextGaussian() * 0.02D,
                    this.rand.nextGaussian() * 0.02D);
        }
    }



    @SideOnly(Side.CLIENT)
    protected void updateClientControls() {
        Minecraft mc = Minecraft.getMinecraft();
        if (this.isRidingPlayer(mc.thePlayer)) {
            byte previousState = getControlState();
            up(mc.gameSettings.keyBindJump.getIsKeyPressed());
            dismount(mc.gameSettings.keyBindSneak.getIsKeyPressed());
            attack(Keyboard.isKeyDown(KEY_ATTACK));
            byte controlState = getControlState();
            if (controlState != previousState) {
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageDragonControl(this.getEntityId(), controlState, posX, posY, posZ));
            }
        }
        if (this.riddenByEntity != null && this.riddenByEntity == mc.thePlayer) {
            byte previousState = getControlState();
            dismount(mc.gameSettings.keyBindSneak.getIsKeyPressed());
            byte controlState = getControlState();
            if (controlState != previousState) {
                ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageDragonControl(this.getEntityId(), controlState, posX, posY, posZ));
            }
        }
    }

    public boolean up() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) & 1) == 1;
    }

    public boolean dismount() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) >> 1 & 1) == 1;
    }

    public boolean attack() {
        return (dataWatcher.getWatchableObjectByte(CONTROL_STATE) >> 2 & 1) == 1;
    }

    public void up(boolean up) {
        setStateField(0, up);
    }

    public void dismount(boolean dismount) {
        setStateField(1, dismount);
    }

    public void attack(boolean attack) {
        setStateField(2, attack);
    }

    public boolean isSandBelow() {
        int i = MathHelper.floor_double(this.posX);
        int j = MathHelper.floor_double(this.posY - 1.0D);
        int k = MathHelper.floor_double(this.posZ);
        return this.worldObj.getBlock(i, j, k).getMaterial() == Material.sand;
    }


    public boolean isInSand() {
        return this.getControllingPassenger() == null && this.getBoundingBox() != null && this.worldObj.isMaterialInBB(this.getBoundingBox().expand(0.25D, 0.25D, 0.25D), Material.sand);
    }

    public boolean isInSandStrict() {
        return this.getControllingPassenger() == null
                && this.boundingBox != null
                && this.worldObj.isMaterialInBB(this.boundingBox, Material.sand);    }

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
        return new Animation[]{ANIMATION_BITE};
    }

    public Entity[] getWormParts() {
        return segments;
    }

    public int getHorizontalFaceSpeed() {
        return 10;
    }

//    @Override
//    public boolean canPassengerSteer() {
//        return false;
//    }

    @Override
    public boolean canBeSteered() {
        return true;
    }


//    @Override
//    public void moveEntityWithHeading(float strafe, float forward) {
//        float f4;
//
//        if (this.riddenByEntity != null && this.canBeSteered()) {
//            EntityLivingBase controller = (EntityLivingBase) this.getControllingPassenger();
//            if (controller != null) {
//                if (this.getEntityToAttack() != null) {
//                    this.entityToAttack = (null);
//                    this.getNavigator().clearPathEntity();
//                }
//                super.moveEntityWithHeading(strafe, forward);
//                return;
//            }
//        }
//
//        if (!this.worldObj.isRemote) {
//            if (this.isInSandStrict()) {
//                this.moveFlying(strafe, forward, 0.1F);
//                f4 = 0.8F;
//// No Depth Strider in 1.7.10 — hardcoded movement handling
//                if (!this.onGround) {
//                    f4 *= 0.5F;
//                }
//
//                this.moveEntity(this.motionX, this.motionY, this.motionZ);
//
//                this.motionX *= f4;
//                this.motionY *= 0.9D;
//                this.motionZ *= f4;
//
//            } else {
//                super.moveEntityWithHeading(strafe, forward);
//            }
//        }
//
//        this.prevLimbSwingAmount = this.limbSwingAmount;
//        double dx = this.posX - this.prevPosX;
//        double dy = this.posY - this.prevPosY;
//        double dz = this.posZ - this.prevPosZ;
//        float dist = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz) * 4.0F;
//
//        if (dist > 1.0F) {
//            dist = 1.0F;
//        }
//
//        this.limbSwingAmount += (dist - this.limbSwingAmount) * 0.4F;
//        this.limbSwing += this.limbSwingAmount;
//    }


    @Override
    public boolean shouldAnimalsFear(Entity entity) {
        return true;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }

    public boolean canBeTurnedToStone() {
        return false;
    }

    public boolean canPhaseThroughBlock(World world, int x, int y, int z) {
        return world.getBlock(x, y, z).getMaterial() == Material.sand;
    }

    public boolean canExplosionDestroyBlock(Explosion explosion, World world, int x, int y, int z, float power) {
        Block block = world.getBlock(x, y, z);
        float hardness = block.getBlockHardness(world, x, y, z);
        return hardness != -1.0F && hardness < 1.5F;
    }

    @Override
    public boolean isNoDespawnRequired() {
        return true;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    public boolean isRidingPlayer(EntityPlayer player) {
        return getRidingPlayer() != null && player != null && getRidingPlayer().getUniqueID().equals(player.getUniqueID());
    }

    @Nullable
    public EntityPlayer getRidingPlayer() {
        if (this.getControllingPassenger() instanceof EntityPlayer) {
            return (EntityPlayer) this.getControllingPassenger();
        }
        return null;
    }

    @Override
    public double getRideSpeedModifier() {
        return 1;
    }

    @Override
    public boolean shouldFear() {
        return IVillagerFear.super.shouldFear();
    }

    public class SandMoveHelper extends EntityMoveHelper {
        private EntityDeathWorm worm = EntityDeathWorm.this;

        public SandMoveHelper() {
            super(EntityDeathWorm.this);
        }
        @Override
        public void onUpdateMoveHelper() {
            // Ensure that there is a path to follow and the entity is not being ridden
            if (this.worm.getNavigator() != null && !this.worm.getNavigator().noPath() && this.worm.riddenByEntity == null) {

                // Get the final path point. This is a PathPoint, not a Vec3.
                PathPoint targetPoint = this.worm.getNavigator().getPath().getFinalPathPoint();

                if (targetPoint != null) {
                    // Convert the PathPoint to Vec3 coordinates for easier calculation
                    Vec3 targetVec = Vec3.createVectorHelper(targetPoint.xCoord, targetPoint.yCoord, targetPoint.zCoord);

                    // Calculate the distance between the entity and the target position
                    double distanceX = targetVec.xCoord - this.worm.posX;
                    double distanceY = targetVec.yCoord - this.worm.posY;
                    double distanceZ = targetVec.zCoord - this.worm.posZ;

                    // Calculate the horizontal distance and total distance
                    double horizontalDistance = Math.sqrt(distanceX * distanceX + distanceZ * distanceZ);
                    double totalDistance = Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);

                    // Normalize the Y-axis movement direction
                    double normalizedY = distanceY / totalDistance;

                    // Calculate angle of movement
                    float angle = (float) (Math.atan2(distanceZ, distanceX) * (180D / Math.PI)) - 90.0F;

                    // Apply the angle and limit the rotation
                    this.worm.rotationYaw = MathHelper.clamp_float(this.worm.rotationYaw, -30F, 30F);

                    // Set the movement speed
                    this.worm.setAIMoveSpeed(1.0F);

                    // Apply vertical movement (e.g., for swimming or jumping)
                    this.worm.motionY += this.worm.getAIMoveSpeed() * normalizedY * 0.1D;

                    // If the entity is close to the target, we want to stop it from overshooting
                    if (horizontalDistance < Math.max(1.0F, this.worm.width)) {
                        // Apply the movement in X and Z based on the calculated yaw
                        float f = this.worm.rotationYaw * 0.017453292F;
                        this.worm.motionX -= MathHelper.sin(f) * 0.35F;
                        this.worm.motionZ += MathHelper.cos(f) * 0.35F;
                    }
                }
            } else {
                // If no path is available or the entity is on the ground, stop movement
                this.worm.setAIMoveSpeed(0.0F);
            }
        }

//        @Override
//        public void onUpdateMoveHelper() {
//            if (this.action == EntityMoveHelper.Action.MOVE_TO && !this.worm.getNavigator().noPath() && !this.worm.isBeingRidden()) {
//                double distanceX = this.posX - this.worm.posX;
//                double distanceY = this.posY - this.worm.posY;
//                double distanceZ = this.posZ - this.worm.posZ;
//                double distance = Math.abs(distanceX * distanceX + distanceZ * distanceZ);
//                double distanceWithY = MathHelper.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);
//                distanceY = distanceY / distanceWithY;
//                float angle = (float) (Math.atan2(distanceZ, distanceX) * 180.0D / Math.PI) - 90.0F;
//                this.worm.rotationYaw = this.limitAngle(this.worm.rotationYaw, angle, 30.0F);
//                this.worm.setAIMoveSpeed(1F);
//                this.worm.motionY += (double) this.worm.getAIMoveSpeed() * distanceY * 0.1D;
//                if (distance < (double) Math.max(1.0F, this.entity.width)) {
//                    float f = this.worm.rotationYaw * 0.017453292F;
//                    this.worm.motionX -= MathHelper.sin(f) * 0.35F;
//                    this.worm.motionZ += MathHelper.cos(f) * 0.35F;
//                }
//            } else if (this.action == EntityMoveHelper.Action.JUMPING) {
//                this.entity.setAIMoveSpeed((float) (this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue()));
//            } else {
//                this.worm.setAIMoveSpeed(0.0F);
//            }
//        }
    }
}