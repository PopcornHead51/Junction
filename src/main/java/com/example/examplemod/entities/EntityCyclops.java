package com.example.examplemod.entities;

import com.example.examplemod.enums.EnumSkullType;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockLiquid;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIRestrictSun;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIFleeSun;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.IPlantable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;

import com.example.examplemod.event.GenericGriefEvent;
import com.example.examplemod.entities.ai.CyclopsAIAttackMelee;
import com.example.examplemod.entities.ai.CyclopsAITargetSheepPlayers;
import com.google.common.base.Predicate;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;

import java.util.List;

public class EntityCyclops extends EntityMob implements IAnimatedEntity, IBlacklistedFromStatues, IVillagerFear, IHumanoid {

    public static final Animation NO_ANIMATION = Animation.create(0);

    public static final double DEFAULT_CYCLOPS_ATTACK_STRENGTH = 15.0D;
    public static final double DEFAULT_CYCLOPS_MAX_HEALTH = 150.0D;
    public static final double DEFAULT_CYCLOPS_BITE_STRENGTH = 40.0D;
    public static final boolean CYCLOPS_GRIEFING = true;

    public static Animation ANIMATION_STOMP;
    public static Animation ANIMATION_EATPLAYER;
    public static Animation ANIMATION_KICK;
    public static Animation ANIMATION_ROAR;

    public EntityMultipart eyeEntity;
    private int animationTick;
    private Animation currentAnimation;
    // When switching to the eating (bite) attack, store the cyclops’s facing.
    private float pickupAngle = 0.0F;
    // Flag to delay forced dismount until after updateRiderPosition finishes.
    private boolean forceDismount = false;

    public EntityCyclops(World worldIn) {
        super(worldIn);
        this.setSize(1.4F, 8.0F);
        this.stepHeight = 3.5F;
        // Create and spawn the additional eye entity.
//        eyeEntity = new EntityMultipart(this, 0.2F, 0, 7.4F, 1.2F, 0.5F, 1);
//        if (!worldIn.isRemote) {
//            this.worldObj.spawnEntityInWorld(eyeEntity);
//        }
        // Initialize animations.
        ANIMATION_STOMP = Animation.create(27);
        ANIMATION_EATPLAYER = Animation.create(40);
        ANIMATION_KICK = Animation.create(20);
        ANIMATION_ROAR = Animation.create(30);

        setVariant(this.rand.nextInt(12));

        this.experienceValue = 40;
        initEntityAI();
    }

    public EntityCyclops(World world, double x, float y, double z) {
        this(world);
        setPosition(x, y, z);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        // DataWatcher: index 26 for "blinded" (byte), 17 for "variant" (int)
        this.dataWatcher.addObject(27, (byte)( 0));
        this.dataWatcher.addObject(17, Integer.valueOf(0));

    }




    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIRestrictSun(this));
        this.tasks.addTask(3, new EntityAIFleeSun(this, 1.0D));
        this.tasks.addTask(3, new CyclopsAIAttackMelee(this, 1.0D, false));
        this.tasks.addTask(5, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 30.0F));
        this.tasks.addTask(6, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
//        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 0, true, true, new IEntitySelector() {
//            public boolean isEntityApplicable(Entity entity) {
//                if (!(entity instanceof EntityLivingBase))
//                    return false;
//                EntityLivingBase living = (EntityLivingBase) entity;
//                return !EntityGorgon.isStoneMob(living)
//                        && living.isEntityAlive()
//                        && !(living instanceof EntityWaterMob)
//                        && !(living instanceof EntityPlayer)
//                        && !(living instanceof EntityCyclops)
//                        && !(living instanceof EntityAnimal && !(living instanceof EntityWolf || living instanceof EntityVillager || living instanceof EntityDragonBase))
//                        || living instanceof EntityGorgon
//                        || living instanceof EntityVillager;
//            }
//        }));
//        this.targetTasks.addTask(3, new CyclopsAITargetSheepPlayers(this, EntityPlayer.class, 0, true, new Predicate<Entity>() {
//            public boolean apply(Entity entity) {
//                return true;
//            }
//        }));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, true));

    }

    @Override
    protected void collideWithEntity(Entity entity) {
        entity.applyEntityCollision(this);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int lootingLevel) {
        // 50% chance to drop one stick.
        if (this.rand.nextFloat() < 0.5F) {
            this.entityDropItem(new ItemStack(ExampleMod.CyclopsEye), 0.0F);
        }

        if (this.rand.nextFloat() < 0.8F) {
            this.entityDropItem(new ItemStack(EnumSkullType.CYCLOPS.skull_item), 0.0F);
        }

        if (Loader.isModLoaded("etfuturum")) {

            // Drop 0-10 pieces of raw mutton.
            int muttonCount = this.rand.nextInt(11); // generates values 0 through 10
            if (muttonCount > 0) {
                this.entityDropItem(new ItemStack(ExampleMod.itemMutton, muttonCount), 0.0F);
            }

        }

        // Drop 1-10 pieces of leather.
        int leatherCount = this.rand.nextInt(10) + 1; // generates values 1 through 10
        this.entityDropItem(new ItemStack(net.minecraft.init.Items.leather, leatherCount), 0.0F);

        // Drop 0-5 blocks of wool.
        int woolCount = this.rand.nextInt(6); // generates values 0 through 5
        if (woolCount > 0) {
            this.entityDropItem(new ItemStack(net.minecraft.init.Blocks.wool, woolCount), 0.0F);
        }
    }

    /**
     * Uses random decision logic:
     * 0: Stomp; 1: Eating/mount attack; 2: Kick.
     */
    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (this.getAttackBounds().expand(5,5,5).intersectsWith(entity.boundingBox) && currentAnimation != ANIMATION_EATPLAYER && currentAnimation != ANIMATION_KICK && currentAnimation != ANIMATION_STOMP) {
            int decision = this.rand.nextInt(3);
            if (decision == 0) {
                this.setAnimation(ANIMATION_STOMP);
                return true;
            } else if (decision == 1) {
                if (entity.ridingEntity == null && entity.width < 1.95F && !(entity instanceof EntityDragonBase)) {
                    this.setAnimation(ANIMATION_EATPLAYER);
                    entity.mountEntity(this);
                } else {
                    this.setAnimation(ANIMATION_STOMP);
                }
                return true;
            } else {
                this.setAnimation(ANIMATION_KICK);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(DEFAULT_CYCLOPS_ATTACK_STRENGTH);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(DEFAULT_CYCLOPS_MAX_HEALTH);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1D);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("Blind", this.isBlinded());
        compound.setInteger("Variant", this.getVariant());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.setBlinded(compound.getBoolean("Blind"));
        this.setVariant(compound.getInteger("Variant"));

        if (this.isBlinded()) {
            this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(6F);
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
        }
    }

    public int getVariant() {
        return this.dataWatcher.getWatchableObjectInt(17);
    }

    public void setVariant(int variant) {
        this.dataWatcher.updateObject(17, Integer.valueOf(variant));
    }

    public boolean isBlinded() {
        return this.dataWatcher.getWatchableObjectByte(27) != 0;
    }

    public void setBlinded(boolean blind) {
        this.dataWatcher.updateObject(27, (byte)( (blind ? 1 : 0)));
    }

    // IAnimatedEntity implementations.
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
        if (animation == ANIMATION_EATPLAYER && this.getAnimation() != ANIMATION_EATPLAYER) {
            this.pickupAngle = this.rotationYaw;
        }
        currentAnimation = animation;
        this.animationTick = 0;
    }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{NO_ANIMATION, ANIMATION_STOMP, ANIMATION_EATPLAYER, ANIMATION_KICK, ANIMATION_ROAR};
    }

    /**
     * Returns the attack bounding box.
     */
    public AxisAlignedBB getAttackBounds() {
        return this.boundingBox.expand(1.0D, 1.0D, 1.0D);
    }



    /**
     * updateRiderPosition adapts the positions using your provided trigonometric calculations.
     * Here the rider’s position is forced relative to this entity’s position;
     * when animation tick reaches 32, damage is applied and dismount is scheduled.
     */
    public void updateRiderPosition() {
        super.updateRiderPosition();
        if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase) {
            if (this.getAnimationTick() > 55 || this.getAnimation() == NO_ANIMATION) {
                this.riddenByEntity.attackEntityFrom(DamageSource.causeMobDamage(this),
                        Math.max(((EntityLivingBase) this.riddenByEntity).getMaxHealth(), 100.0F));
                this.onKillEntity((EntityLivingBase) this.riddenByEntity);
            }
            float modTick_1 = 5.0F * MathHelper.sin((float) (Math.PI + this.getAnimationTick() * 0.275F));
            this.rotationYaw = this.renderYawOffset;
            double raiseUp = this.getAnimationTick() < 10 ? 0 : Math.min((this.getAnimationTick() * 3 - 30) * 0.2, 5.2F);
            float pullIn = this.getAnimationTick() < 15 ? 0 : Math.min((this.getAnimationTick() - 15) * 0.15F, 0.75F);
            this.renderYawOffset = this.rotationYaw;
            this.rotationYaw *= 0;
            float radius = -2.75F + pullIn;
            float angle = (0.01745329251F * this.renderYawOffset) + 3.15F;
            double extraX = radius * MathHelper.sin((float) (Math.PI + angle));
            double extraZ = radius * MathHelper.cos(angle);
            double extraY = raiseUp;
            this.riddenByEntity.setPosition(this.posX + extraX, this.posY + 1.3 * extraY, this.posZ + extraZ);
            if (this.getAnimationTick() == 32) {
                this.riddenByEntity.attackEntityFrom(DamageSource.causeMobDamage(this),
                        this.riddenByEntity instanceof EntityPlayer ? (float) DEFAULT_CYCLOPS_BITE_STRENGTH
                                : this.riddenByEntity instanceof EntityLivingBase ? ((EntityLivingBase) this.riddenByEntity).getMaxHealth() * 2F
                                : (float) DEFAULT_CYCLOPS_ATTACK_STRENGTH * 2F);
                // Schedule forced dismount rather than immediate call.
                forceDismount = true;
            }
        }
    }

    /**
     * Override getMountedYOffset so that when the target mounts, they appear at a lower point.
     */
    @Override
    public double getMountedYOffset() {
        return 2.5D;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.getAnimation() == ANIMATION_EATPLAYER) {
            super.moveEntityWithHeading(0, 0);
            return;
        }
        super.moveEntityWithHeading(strafe, forward);
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    /**
     * onLivingUpdate drives the attack sequence. In addition to previous behavior,
     * after updating the rider's position, if forceDismount is set then we dismount now.
     */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL && this.getAttackTarget() instanceof EntityPlayer) {
            this.setAttackTarget(null);
        }
             if (this.isBlinded() && this.getAttackTarget() != null &&
                this.getDistanceSqToEntity(this.getAttackTarget()) > 6) {
            this.setAttackTarget(null);
        }

//        if (this.ticksExisted == 1 ) {
//            eyeEntity = new EntityCyclopsEye(this, 0.2F, 0, 7.4F, 1.2F, 0.5F, 1);
//            if (true) {
//                this.worldObj.spawnEntityInWorld(eyeEntity);
//            }        }

        if (!worldObj.isRemote && ticksExisted%120 == 0) {
            System.out.println("Cyclops blind = " + isBlinded());
        }

//         if (
//                 this.getEntityToAttack() != null &&
//                         this.getEntityToAttack() instanceof EntityPlayer &&
//
//                         ((EntityPlayer)this.getEntityToAttack()).isSneaking() &&
//
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[0] != null &&
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[2] != null &&
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[3] != null &&
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[4] != null &&
//
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[0].getItem() == ExampleMod.sheepDisguiseBoots &&
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[1].getItem() == ExampleMod.sheepDisguiseLeggings &&
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[2].getItem() == ExampleMod.sheepDisguiseChestplate &&
//                         ((EntityPlayer) this.getEntityToAttack()).inventory.armorInventory[3].getItem() == ExampleMod.sheepDisguiseHelmet
//
//         )  {
//             this.entityToAttack = null;
//         }

        if (this.getAnimation() == ANIMATION_ROAR && this.getAnimationTick() == 5) {
            this.worldObj.playSound(this.posX, this.posY, this.posZ, "examplemod:CYCLOPS_BLINDED", 5.0F, 1, false);
        }
        if (this.getAnimation() == ANIMATION_EATPLAYER && this.getAnimationTick() == 25) {
            this.worldObj.playSound(this.posX, this.posY, this.posZ, "examplemod:CYCLOPS_BITE", 1.0F, 1, false);
        }
        if (this.getAnimation() == ANIMATION_STOMP && this.getAnimationTick() == 14 ) {
            this.worldObj.playSound(this.posX, this.posY, this.posZ, "examplemod:CYCLOPS_SWIPE", 3.0F, 1, false);
            this.setAttackTarget(this.findNearbyTarget(ANIMATION_STOMP));
            if (this.getAttackTarget() != null &&
                    this.getDistanceSqToEntity(this.getAttackTarget()) < 12D ) {
                this.getAttackTarget().attackEntityFrom(DamageSource.causeMobDamage(this),
                        (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
            }
        }
        if (this.getAnimation() == ANIMATION_KICK && this.getAnimationTick() == 14 ) {
            this.worldObj.playSound(this.posX, this.posY, this.posZ, "examplemod:CYCLOPS_SWIPE", 3.0F, 1, false);
            this.setAttackTarget(this.findNearbyTarget(ANIMATION_KICK));
            if (this.getAttackTarget() != null &&
                    this.getDistanceSqToEntity(this.getAttackTarget()) < 12D ) {
                this.getAttackTarget().attackEntityFrom(DamageSource.causeMobDamage(this),
                        (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
                //this.knockbackEntity(this.getAttackTarget(), 2.0F, 0.1F);
                this.getAttackTarget().knockBack(this, 2, 1, 1);
            }
        }
        Entity target = this.getAttackTarget();
        if (target != null && this.getAttackBounds().expand(4,4,4).intersectsWith(target.boundingBox)) {
            this.attackEntityAsMob(target);
        }
        if (this.riddenByEntity != null) {
            this.updateRiderPosition();
        }
        // If forceDismount flag is set, dismount now and clear the flag.
        if (forceDismount && this.riddenByEntity != null) {
            this.riddenByEntity.mountEntity(null);
            forceDismount = false;
        }
        if (this.getAnimation() != ANIMATION_KICK && this.getAnimation() != ANIMATION_STOMP && this.getAnimation() != ANIMATION_EATPLAYER && this.getAnimation() != ANIMATION_ROAR  && this.getRNG().nextInt(100) == 0 && this.entityToAttack != null) {
            this.setAnimation(ANIMATION_ROAR);
        }
        // Handle block breaking.
        if (this.getAnimation() == ANIMATION_STOMP && this.getAnimationTick() == 14) {
            for (int i = 0; i < 20; i++) {
                double motionX = this.rand.nextGaussian() * 0.07D;
                double motionY = this.rand.nextGaussian() * 0.07D;
                double motionZ = this.rand.nextGaussian() * 0.07D;
                float rad = 0.75F * -2F;
                float ang = ((float) Math.toRadians(this.renderYawOffset)) + i;
                double extraX = rad * MathHelper.sin((float) (Math.PI + ang));
                double extraY = 0.8F;
                double extraZ = rad * MathHelper.cos(ang);
                int a = MathHelper.floor_double(this.posX + extraX);
                int b = MathHelper.floor_double(this.posY + extraY) - 1;
                int c = MathHelper.floor_double(this.posZ + extraZ);
                Block block = this.worldObj.getBlock(a, b, c);
                if (block != Blocks.air && !(block instanceof BlockBush) && !(block instanceof BlockLiquid)
                        && block != Blocks.bedrock
                        && (block.isLeaves(this.worldObj, a, b, c)
                        || block.canSustainPlant(this.worldObj, a, b, c, ForgeDirection.UP, (IPlantable) Blocks.sapling))) {
                    this.motionX *= 0.6D;
                    this.motionZ *= 0.6D;
                    if (MinecraftForge.EVENT_BUS.post(new GenericGriefEvent(this, a, b, c))) {
                        continue;
                    }
                    if (block != Blocks.air && !this.worldObj.isRemote) {
                        this.worldObj.setBlockToAir(a, b, c);
                    }
                    if (this.worldObj.isRemote) {
                        int meta = this.worldObj.getBlockMetadata(a, b, c);
                        this.worldObj.spawnParticle("tilecrack_" + Block.getIdFromBlock(block) + "_" + meta,
                                this.posX + extraX, this.posY + extraY, this.posZ + extraZ,
                                motionX, motionY, motionZ);
                    }
                }
            }
        }
        AnimationHandler.INSTANCE.updateAnimations(this);
        breakBlock();
    }



    public static void knockBackMob(Entity entity, double xMotion, double yMotion, double zMotion) {
        entity.isAirBorne = true;
        float f1 = MathHelper.sqrt_double(xMotion * xMotion + zMotion * zMotion);
        entity.motionX /= 2.0;
        entity.motionY /= 2.0;
        entity.motionZ /= 2.0;
        entity.motionX -= xMotion / (double)f1;
        entity.motionY += yMotion;
        entity.motionZ -= zMotion / (double)f1;
    }


    private EntityLivingBase findNearbyTarget(Animation anim) {
        if (anim == this.currentAnimation) {
            // Expand the bounding box by 3 blocks in each direction to search for a candidate.
            AxisAlignedBB searchBox = this.boundingBox.expand(3.5D, 3.5D, 3.5D);
            List<EntityLivingBase> list = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, searchBox);
            for (EntityLivingBase candidate : list) {
                if (candidate != this && candidate.isEntityAlive() && !(candidate instanceof EntityCyclops)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
//        if (eyeEntity == null){
//            eyeEntity = new EntityCyclopsEye(this, 0.2F, 0, 7.4F, 1.2F, 0.5F, 1);
//            if (true) {
//                this.worldObj.spawnEntityInWorld(eyeEntity);
//            }
//        }

        data = super.onSpawnWithEgg(data);
        this.setVariant(this.rand.nextInt(12));
        return data;
    }

    public void breakBlock() {
        if (CYCLOPS_GRIEFING) {
            int minX = MathHelper.floor_double(this.boundingBox.minX) - 1;
            int maxX = MathHelper.floor_double(this.boundingBox.maxX) + 1;
            int minY = MathHelper.floor_double(this.boundingBox.minY) + 1;
            int maxY = MathHelper.floor_double(this.boundingBox.maxY) + 2;
            int minZ = MathHelper.floor_double(this.boundingBox.minZ) - 1;
            int maxZ = MathHelper.floor_double(this.boundingBox.maxZ) + 1;
            for (int a = minX; a <= maxX; a++) {
                for (int b = minY; b <= Math.min(maxY, 127); b++) {
                    for (int c = minZ; c <= maxZ; c++) {
                        Block block = this.worldObj.getBlock(a, b, c);
                        if (block != Blocks.air && !(block instanceof BlockBush) && !(block instanceof BlockLiquid)
                                && block != Blocks.bedrock
                                && (block.isLeaves(this.worldObj, a, b, c)
                                || block.canSustainPlant(this.worldObj, a, b, c, ForgeDirection.UP, (IPlantable) Blocks.sapling))) {
                            this.motionX *= 0.6D;
                            this.motionZ *= 0.6D;
                            if (MinecraftForge.EVENT_BUS.post(new GenericGriefEvent(this, a, b, c))) {
                                continue;
                            }
                            if (block != Blocks.air && !this.worldObj.isRemote) {
                                this.worldObj.setBlockToAir(a, b, c);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void setDead() {
        if (eyeEntity != null) {
            this.worldObj.removeEntity(eyeEntity);
        }
        super.setDead();
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return this.boundingBox;
    }

    @Override
    public boolean canBeTurnedToStone() {
        return !this.isBlinded();
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    public boolean isBlinking() {
        return this.ticksExisted % 50 > 40 && !this.isBlinded();
    }

    public void onHitEye(DamageSource source, float damage) {
        if (!this.worldObj.isRemote && !this.isBlinded()) {
            this.setBlinded(true);
            this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(6F);
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
            this.setAnimation(ANIMATION_ROAR);
            this.attackEntityFrom(source, damage * 3);
        }
    }

    @Override
    protected String getLivingSound() {
        return "examplemod:CYCLOPS_IDLE";
    }

    @Override
    protected String getHurtSound() {
        return "examplemod:CYCLOPS_HURT";
    }

    @Override
    protected String getDeathSound() {
        return "examplemod:CYCLOPS_DIE";
    }

    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

}