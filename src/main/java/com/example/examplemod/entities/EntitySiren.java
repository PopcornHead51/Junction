package com.example.examplemod.entities;

import com.example.examplemod.entities.ai.*;
import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.message.MessageSirenSong;
import com.example.examplemod.packed.ExampleMod;
import com.example.examplemod.particle.SirenParticle;
import com.google.common.base.Predicate;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.client.model.tools.ChainBuffer;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import net.minecraft.pathfinding.PathPoint;

import net.minecraft.util.*;

import net.minecraft.world.World;


import javax.annotation.Nullable;
import java.util.List;

public class EntitySiren extends EntityMob implements IAnimatedEntity, IVillagerFear {

    public static final int SEARCH_RANGE = 32;
    // Forge 1.7.10 does not support LootTableList, so you need to manually handle loot registration.
    public static final ResourceLocation LOOT = new ResourceLocation("iceandfire", "siren");
    public static final Predicate<Entity> SIREN_PREY = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity p_apply_1_) {
            return (p_apply_1_ instanceof EntityPlayer && !((EntityPlayer) p_apply_1_).capabilities.isCreativeMode
                    )
                    || p_apply_1_ instanceof EntityVillager
                    || p_apply_1_ instanceof IHearsSiren;
        }
    };
   // private DataWatcher dataWatcher = new DataWatcher(this);
    private static final int HAIR_COLOR = 25;  // Example index for the hair color
    private static final int AGGRESSIVE = 26;  // Example index for aggression
    private static final int SING_POSE = 27;  // Example index for singing pose
    private static final int SINGING = 28;    // Example index for singing state
    private static final int SWIMMING = 29;    // Example index for singing state
    private static final int CHARMED  = 30;    // Example index for singing state
    private static final int CLIMBING   = 31;    // Example index for singing state



    public static Animation ANIMATION_BITE = Animation.create(20);
    public static Animation ANIMATION_PULL = Animation.create(20);
    @SideOnly(Side.CLIENT)
    public ChainBuffer tail_buffer;
    public float singProgress;
    public float swimProgress;
    public int singCooldown;
    private int animationTick;
    private Animation currentAnimation;
    private boolean isSinging;
    private boolean isSwimming;
    private boolean isLandNavigator;
    private int ticksAgressive;
    public EntityLookHelper lookHelper;
    public EntityMoveHelper moveHelper;
    public PathNavigateSwimmerJ navigator;




    public EntitySiren(World worldIn) {
        super(worldIn);
        this.setSize(1.6F, 0.9F);
       // this.switchNavigator(true);
        this.stepHeight = 2;
        this.tasks.addTask(0, new SirenAIFindWaterTarget(this));
        this.tasks.addTask(1, new AquaticAIGetInWater(this, 1.0D));
        this.tasks.addTask(1, new AquaticAIGetOutOfWater(this, 1.0D));
        this.tasks.addTask(2, new SirenAIWander(this, 1));
        this.tasks.addTask(3, new EntityAILookIdle(this));
        this.tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, false));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F, 1.0F));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(4, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(4, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
        this.setHairColor(this.rand.nextInt(3));
        this.setSingingPose(this.rand.nextInt(3));
        if (FMLCommonHandler.instance().getSide().isClient()) {
            tail_buffer = new ChainBuffer();
        }
    }


    public EntitySiren(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v,v1,v2);
    }

    public static boolean isWearingEarplugs(EntityLivingBase entity) {
        ItemStack helmet = entity.getEquipmentInSlot(4); // Slot 4 is the head slot in Forge 1.7.10
        return helmet != null && (helmet.getItem() == ExampleMod.earplugs || helmet.getItem().getUnlocalizedName().contains("earmuff"));
    }

    public static boolean isDrawnToSong(Entity entity) {
        return entity instanceof EntityPlayer && !((EntityPlayer) entity).capabilities.isCreativeMode || entity instanceof EntityVillager || entity instanceof IHearsSiren;
    }

    protected int getExperiencePoints(EntityPlayer player) {
        return 8;
    }

    @Nullable
    protected ResourceLocation getLootTable() {
        return LOOT;
    }

    public float getBlockPathWeight(BlockPos pos) {
        return worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ()).getMaterial() == Material.water ? 10F : super.getBlockPathWeight(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (this.getRNG().nextInt(2) == 0) {
            if (this.getAnimation() != ANIMATION_PULL) {
                this.setAnimation(ANIMATION_PULL);
                this.playSound("examplemod:NAGA_ATTACK", 1, 1);
            }
        } else {
            if (this.getAnimation() != ANIMATION_BITE) {
                this.setAnimation(ANIMATION_BITE);
                this.playSound("examplemod:NAGA_ATTACK", 1, 1);
            }
        }
        return true;
    }

//    public boolean isDirectPathBetweenPoints(Vec3 vec1, Vec3 vec2) {
//        // No need to create Vec3 objects from Vec3d, as we're already using Vec3
//        Vec3 vec1Converted = Vec3.createVectorHelper(vec1.xCoord, vec1.yCoord, vec1.zCoord);
//        Vec3 vec2Converted = Vec3.createVectorHelper(vec2.xCoord, vec2.yCoord, vec2.zCoord);
//
//        // Use rayTraceBlocks with Vec3
//        MovingObjectPosition movingobjectposition = this.worldObj.rayTraceBlocks(vec1Converted, vec2Converted);
//
//        return movingobjectposition == null || movingobjectposition.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
//    }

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

    public void swimTowardsTarget() {
        if (this.getEntityToAttack() != null  && this.inWater) {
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
    protected boolean isTargetInWater() {
        return this.getEntityToAttack() != null && this.worldObj.getBlock((int) this.getEntityToAttack().posX, (int) this.getEntityToAttack().posY, (int) this.getEntityToAttack().posZ).getMaterial() == Material.water && this.worldObj.getBlock((int) this.getEntityToAttack().posX, (int) (this.getEntityToAttack().posY), (int) this.getEntityToAttack().posZ).getMaterial() == Material.water;
    }



//    public float getPathPriority(PathNodeType nodeType) {
//        return nodeType == PathNodeType.WATER ? 0F : super.getPathPriority(nodeType);
//    }

//    private void switchNavigator(boolean onLand) {
//        if (onLand) {
//            this.moveHelper = new EntityMoveHelper(this);
//            //this.navigator = new PathNavigateAmphibious(this, worldObj);
//            this.navigator =  (new PathNavigateSwimmerJ( this, worldObj));
//            this.isLandNavigator = true;
//        } else {
//            this.moveHelper = new EntitySiren.SwimmingMoveHelper();
//            this.navigator =  (new PathNavigateSwimmerJ( this, worldObj));
//            this.isLandNavigator = false;
//        }
//    }

    private boolean isPathOnHighGround() {
        if (this.navigator != null && this.navigator.getPath() != null && this.navigator.getPath().getFinalPathPoint() != null) {
            BlockPos target = new BlockPos(this.navigator.getPath().getFinalPathPoint().xCoord, this.navigator.getPath().getFinalPathPoint().yCoord, this.navigator.getPath().getFinalPathPoint().zCoord);
            BlockPos siren = new BlockPos(this);
            return worldObj.isAirBlock(siren.up().getX(),siren.up().getY(),siren.up().getZ()) && worldObj.isAirBlock(target.up().getX(),target.up().getY(),target.up().getZ()) && target.getY() >= siren.getY();
        }
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isInWater() {
        return super.isInWater() || this.isInsideOfMaterial(Material.water );
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.swimAround();


        if (this.isAgressive()) {
            this.setSinging(false);
        }

        if (this.getEntityToAttack() != null && this.boundingBox.intersectsWith(this.getEntityToAttack().boundingBox)) {
            this.attackEntityAsMob(this.getEntityToAttack());
        }

        if (this.getAttackTarget() != null && this.boundingBox.intersectsWith(this.getAttackTarget().boundingBox)) {
            this.attackEntityAsMob(this.getAttackTarget());
        }

            if (singCooldown > 0) {
            singCooldown--;
            this.setSinging(false);
        }
        if (!worldObj.isRemote && this.getEntityToAttack() == null && !this.isAgressive()) {
            this.setSinging(true);
        }
        if (this.getAnimation() == ANIMATION_BITE && this.getEntityToAttack() != null && this.getAnimationTick() == 5) {
            this.getEntityToAttack().attackEntityFrom(DamageSource.causeMobDamage(this), (float)this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.attackDamage).getAttributeValue());
        }
        if (this.getAnimation() == ANIMATION_PULL && this.getEntityToAttack() != null && this.getAnimationTick() == 5) {
            this.getEntityToAttack().attackEntityFrom(DamageSource.causeMobDamage(this), (float)this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.attackDamage).getAttributeValue());
            this.getEntityToAttack().motionX += (Math.signum(this.posX - this.getEntityToAttack().posX) * 0.5D - this.getEntityToAttack().motionX) * 0.100000000372529 * 5;
            this.getEntityToAttack().motionY += (Math.signum(this.posY - this.getEntityToAttack().posY + 1) * 0.5D - this.getEntityToAttack().motionY) * 0.100000000372529 * 5;
            this.getEntityToAttack().motionZ += (Math.signum(this.posZ - this.getEntityToAttack().posZ) * 0.5D - this.getEntityToAttack().motionZ) * 0.100000000372529 * 5;
            //entity.moveForward = 0.5F;
            double d0 = this.posX - this.getEntityToAttack().posX;
            double d2 = this.posZ - this.getEntityToAttack().posZ;
            double d1 = this.posY - 1 - this.getEntityToAttack().posY;
            double d3 = MathHelper.sqrt_double(d0 * d0 + d2 * d2);
            float f = (float) (Math.atan2(d2, d0) * (180D / Math.PI)) - 90.0F;
            float f1 = (float) (-(Math.atan2(d1, d3) * (180D / Math.PI)));
            this.getEntityToAttack().rotationPitch = MathHelper.clamp_float(this.getEntityToAttack().rotationPitch + f1, -30F, 30F);
            this.getEntityToAttack().rotationYaw = MathHelper.clamp_float(this.getEntityToAttack().rotationYaw + f, -30F, 30F);
        }
        if (worldObj.isRemote) {
            tail_buffer.calculateChainSwingBuffer(40, 10, 2.5F, this);
        }
        if (this.isAgressive()) {
            ticksAgressive++;
        } else {
            ticksAgressive = 0;
        }
        if (ticksAgressive > 300 && this.isAgressive() && this.getEntityToAttack() == null && !worldObj.isRemote) {
            this.setAggressive(false);
            this.ticksAgressive = 0;
            this.setSinging(false);
        }

        if (this.isInWater() && !this.isSwimming()) {
            this.setSwimming(true);
        }
        if (!this.isInWater() && this.isSwimming()) {
            this.setSwimming(false);
        }
        boolean pathOnHighGround = this.isPathOnHighGround() || this.getEntityToAttack() != null && !this.getEntityToAttack().isInWater() && !this.getEntityToAttack().isInWater();
        if (this.getEntityToAttack() == null || !this.getEntityToAttack().isInWater() && !this.getEntityToAttack().isInWater()) {
            if (pathOnHighGround && this.isInWater()) {
                jump();
                this.worldObj.playSoundAtEntity(this, "random.splash", 1.0F, 1.0F);
            }
        }
        if ((this.isInWater() && !pathOnHighGround) && this.isLandNavigator) {
          //  switchNavigator(false);
        }
        if ((!this.isInWater() || pathOnHighGround) && !this.isLandNavigator) {
          //  switchNavigator(true);
        }
        if (this.getEntityToAttack() != null && this.getEntityToAttack() instanceof EntityPlayer && ((EntityPlayer) this.getEntityToAttack()).capabilities.isCreativeMode) {
            this.entityToAttack = (null);
            this.setAggressive(false);
        }
//        if (this.getEntityToAttack() != null && !this.isAgressive()) {
//            this.setAggressive(true);
//        }
        boolean singing = isActuallySinging() && !this.isAgressive() && !this.isInWater() && onGround;
        if (singing && singProgress < 20.0F) {
            singProgress += 1F;
        } else if (!singing && singProgress > 0.0F) {
            singProgress -= 1F;
        }
        boolean swimming = isSwimming();
        if (swimming && swimProgress < 20.0F) {
            swimProgress += 1F;
        } else if (!swimming && swimProgress > 0.0F) {
            swimProgress -= 0.5F;
        }
        if (!worldObj.isRemote && !EntityGorgon.isStoneMob(this) && this.isActuallySinging()) {
            checkForPrey();
            updateLure();
        }
        if (!worldObj.isRemote && EntityGorgon.isStoneMob(this) && this.isSinging()) {
            this.setSinging(false);
        }
        if (singing && !this.isInWater()) {
            if (this.getRNG().nextInt(3) == 0) {
                this.renderYawOffset = 0;
                renderYawOffset = rotationYaw;
                if (this.worldObj.isRemote) {
                    float radius = -0.9F;
                    float angle = (0.01745329251F * this.renderYawOffset) - 3F;
                    double extraX = radius * MathHelper.sin((float) (Math.PI + angle));
                    double extraY = 1.2F;
                    double extraZ = radius * MathHelper.cos(angle);
                    ExampleMod.proxy.spawnParticle("siren_music", this.posX + extraX + this.rand.nextFloat() - 0.5, this.posY + extraY + this.rand.nextFloat() - 0.5, this.posZ + extraZ + this.rand.nextFloat() - 0.5, 0, 0, 0);
                }
            }
        }
        if (singing && !this.isInWater() && this.ticksExisted % 200 == 0) {
            this.playSound("examplemod:SIREN_SONG", 2, 1);
        }

        if (singing) {

            double range = 40.0D;
            // Create an AABB around the wearer. (1.7.10 uses AxisAlignedBB.getBoundingBox)
            AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                    this.posX - range, this.posY - range, this.posZ - range,
                    this.posX + range, this.posY + range, this.posZ + range
            );

            List<EntitySiren> sirens = this.worldObj.getEntitiesWithinAABB(EntitySiren.class, aabb);
            for (EntitySiren siren : sirens) {
                if (siren != null && siren.isAgressive()) {
                    this.setSinging(false);
                }
//                if (siren != null && siren.isSinging) {
//                    this.setSinging(false);
//                }
            }
            // Get all living entities in range.
            List<EntityPlayer> entities = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, aabb);
            for (EntityPlayer entity : entities) {


                // Don't affect self, and only apply if the entity isn’t on the same team.
                // Also, only affect mobs that are hostile (either targeting the wearer or an instance of IMob).
                if (!isWearingEarplugs(entity) && !entity.capabilities.isCreativeMode && !this.isAgressive()) {

                    if (this.worldObj.isRemote && entity == Minecraft.getMinecraft().thePlayer && this.ticksExisted % 75 == 0){
                            Minecraft.getMinecraft().effectRenderer.addEffect(new SirenParticle(worldObj, entity.posX, entity.posY, entity.posZ, (EntityClientPlayerMP) entity));

                    }

                    entity.motionX += (Math.signum(this.posX - entity.posX) * 0.5D - entity.motionX) * 0.100000000372529;
                    entity.motionZ += (Math.signum(this.posZ - entity.posZ) * 0.5D - entity.motionZ) * 0.100000000372529;
                    if (entity.isInWater()) {
                        entity.motionY += (Math.signum(this.posY - entity.posY + 1) * 0.5D - entity.motionY) * 0.100000000372529;
                    }

                    if (entity.ridingEntity != null) {
                        entity.ridingEntity = null;
                    }

                    double d0 = this.posX - entity.posX;
                    double d2 = this.posZ - entity.posZ;
                    double d1 = this.posY - 1 - entity.posY;
                    double d3 = MathHelper.sqrt_double(d0 * d0 + d2 * d2);

                    float f  = (float)(Math.atan2(d2, d0) * (180D/Math.PI)) - 90.0F;
                    float f1 = (float)(-Math.atan2(d1, d3) * (180D/Math.PI));

                    entity.rotationPitch = updateRotation(entity.rotationPitch, f1, 30F);
                    entity.rotationYaw = updateRotation(entity.rotationYaw, f, 30F);

                    if (this.getDistanceToEntity(entity) < 2) {
                        this.setAggressive(true);
                        this.setSinging(false);
                        this.entityToAttack = entity;
                    }

                }
            }
        }
        AnimationHandler.INSTANCE.updateAnimations(this);
    }


    private void checkForPrey() {
        this.setSinging(true);
    }

    public void singingMethod(){

    }

    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getEntity() instanceof EntityLivingBase) {
            this.triggerOtherSirens((EntityLivingBase) source.getEntity());
        }
        return super.attackEntityFrom(source, amount);
    }

    public void triggerOtherSirens(EntityLivingBase aggressor) {
        AxisAlignedBB searchBox = this.boundingBox.expand(12D, 12D, 12D);
        List<EntityLivingBase> list = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, searchBox);
        for (Entity entity : list) {
            if (entity instanceof EntitySiren) {
                ((EntitySiren) entity).entityToAttack = (aggressor);
                ((EntitySiren) entity).setAggressive(true);
                ((EntitySiren) entity).setSinging(false);

            }
        }
    }

    private float updateRotation(float p_70663_1_, float p_70663_2_, float p_70663_3_) {
        float f3 = MathHelper.wrapAngleTo180_float(p_70663_2_ - p_70663_1_);

        if (f3 > p_70663_3_) {
            f3 = p_70663_3_;
        }

        if (f3 < -p_70663_3_) {
            f3 = -p_70663_3_;
        }

        return p_70663_1_ + f3;
    }

    public void updateLure() {
        if (this.ticksExisted % 20 == 0) {
            AxisAlignedBB searchBox = this.boundingBox.expand(50D, 12D, 50D);
            List<EntityLivingBase> list = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, searchBox);
            for (EntityLivingBase entity : list) {
                if (entity == null) {
                    continue;  // Skip null entities if any
                }

                // Retrieve the SirenEntityProperties safely
                SirenEntityProperties sirenProps = EntityPropertiesHandler.INSTANCE.getProperties(entity, SirenEntityProperties.class);

                // Log if properties are not found
                if (sirenProps == null) {
                   // System.out.println("SirenEntityProperties not found for entity: " + entity.getEntityId());
                    continue;
                }

                // Check if the entity is not wearing earplugs and update the properties
                if (!isWearingEarplugs(entity) && (sirenProps.isCharmed == false || sirenProps.getSiren(worldObj) == null)) {
                    sirenProps.isCharmed = true;
                    sirenProps.sirenID = this.getEntityId();  // Update siren ID
                }
            }
        }
    }


    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("HairColor", this.getHairColor());
        tag.setBoolean("Aggressive", this.isAgressive());
        tag.setInteger("SingingPose", this.getSingingPose());
        tag.setBoolean("Singing", this.isSinging());
        tag.setBoolean("Swimming", this.isSwimming());
        tag.setBoolean("Passive", this.isCharmed());

    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setHairColor(tag.getInteger("HairColor"));
        this.setAggressive(tag.getBoolean("Aggressive"));
        this.setSingingPose(tag.getInteger("SingingPose"));
        this.setSinging(tag.getBoolean("Singing"));
        this.setSwimming(tag.getBoolean("Swimming"));
        this.setCharmed(tag.getBoolean("Passive"));

    }



    public boolean wantsToSing() {
        return this.isSinging() && this.isInWater() && !this.isAgressive();
    }

    public boolean isActuallySinging() {
        return isSinging() && !wantsToSing() && !this.isInWater() && this.onGround;
    }



    public boolean isCharmed() {
        // Accessing the "CHARMED" value, assuming it was added correctly with an integer type
        return this.dataWatcher.getWatchableObjectByte(CHARMED) == 1; // If 1 is 'true', 0 is 'false'
    }
    public void setCharmed(boolean aggressive) {
        byte agroByte = 0;
        if (aggressive) {
            agroByte = 1;
        } else {
            agroByte = 0;
        }
        this.dataWatcher.updateObject(CHARMED, agroByte);
    }


    public int getSingingPose() {
        // Accessing the "SING_POSE" value, which is an integer
        return this.dataWatcher.getWatchableObjectInt(SING_POSE); // Returns the integer value of SING_POSE
    }
    public void setSingingPose(int pose) {
        this.dataWatcher.updateObject(SING_POSE, MathHelper.clamp_int(pose, 0, 2));
        this.dataWatcher.updateObject(SING_POSE, MathHelper.clamp_int(pose, 0, 2));
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(50D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();

        // Initialize the DataWatcher
        if (this.dataWatcher == null) {
            this.dataWatcher = new DataWatcher(this);
        }

        // Add objects to the DataWatcher with the correct types
        this.dataWatcher.addObject(HAIR_COLOR, 0);        // Integer for hair color
        this.dataWatcher.addObject(SING_POSE, 0);         // Integer for singing pose
        this.dataWatcher.addObject(AGGRESSIVE, (byte) 0);  // Byte for aggressive (0 = false, 1 = true)
        this.dataWatcher.addObject(SINGING, (byte) 0);     // Byte for singing (0 = false, 1 = true)
        this.dataWatcher.addObject(SWIMMING, (byte) 0);    // Byte for swimming (0 = false, 1 = true)
        this.dataWatcher.addObject(CHARMED, (byte) 0);     // Byte for charmed (0 = false, 1 = true)
        this.dataWatcher.addObject(CLIMBING, (byte) 0);    // Byte for climbing (0 = false, 1 = true)
    }


    // Example of using DataWatcher in a getter
    public boolean isSinging() {
        if (worldObj.isRemote) {
            return this.dataWatcher.getWatchableObjectByte(SINGING) == 1;
        }
        return isSinging;
    }

    public void setSinging(boolean singing) {
        this.dataWatcher.updateObject(SINGING, (byte) (singing ? 1 : 0)); // Update singing state
        if (!worldObj.isRemote) {
            this.isSinging = singing;
            ExampleMod.NETWORK_WRAPPER.sendToAll(new MessageSirenSong(this.getEntityId(), singing));
        }
    }

    public boolean isAgressive() {
        return this.dataWatcher.getWatchableObjectByte(AGGRESSIVE) == 1; // 1 = aggressive, 0 = not aggressive
    }

    public void setAggressive(boolean aggressive) {
        this.dataWatcher.updateObject(AGGRESSIVE, (byte) (aggressive ? 1 : 0)); // Update aggressive state
    }

    // Example of how DataWatcher can be used to set/get custom attributes
    public int getHairColor() {
        return this.dataWatcher.getWatchableObjectInt(HAIR_COLOR); // Example for hair color
    }

    public void setHairColor(int hairColor) {
        this.dataWatcher.updateObject(HAIR_COLOR, hairColor);
        this.dataWatcher.updateObject(HAIR_COLOR, hairColor);
    }

    public boolean isSwimming() {
        if (worldObj.isRemote) {
            return this.dataWatcher.getWatchableObjectByte(SWIMMING) == 1;
        }
        return isSwimming;
    }

    public void setSwimming(boolean swimming) {
        this.dataWatcher.updateObject(SWIMMING, (byte) (swimming ? 1 : 0)); // Update swimming state
        if (!worldObj.isRemote) {
            this.isSwimming = swimming;
        }
    }





    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingdata) {
        livingdata = super.onSpawnWithEgg(livingdata);
        this.setHairColor(this.getRNG().nextInt(3));
        this.setSingingPose(this.getRNG().nextInt(3));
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
        return new Animation[]{NO_ANIMATION, ANIMATION_BITE, ANIMATION_PULL};
    }

    @Override
    protected String getLivingSound() {
        return this.isAgressive() ? "examplemod:NAGA_IDLE" : "examplemod:MERMAID_IDLE";
    }

    @Override
    protected String getHurtSound() {
        return this.isAgressive() ? "examplemod:NAGA_HURT" : "examplemod:MERMAID_HURT";
    }

    @Override
    protected String getDeathSound() {
        return this.isAgressive() ? "examplemod:NAGA_DIE" : "examplemod:MERMAID_DIE";
    }


    @Override
    public void moveEntityWithHeading(float x, float z) {
            if (this.isInWater()) {
                this.moveEntityWithHeadingWater(x, z);
            } else {
                super.moveEntityWithHeading(x, z);
            }

    }

    public void moveEntityWithHeadingWater(float x, float z) {
        double d0;
        if (!this.worldObj.isRemote) {
            float f4;
            float f5;
            if (this.isInWater()) {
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
                if (this.onGround && this.isInWater()) {
                    this.jump();
                }

                if (this.onGround && !this.isInWater()) {
                    f2 = this.worldObj.getBlock(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ)).slipperiness * 0.91F;
                }

                float f3 = 0.16277136F / (f2 * f2 * f2);
                if (this.onGround && !this.isInWater()) {
                    f4 = this.getAIMoveSpeed() * f3;
                } else {
                    f4 = this.jumpMovementFactor;
                }

                this.moveFlying(x, z, f4);
                f2 = 0.91F;
                if (this.onGround && !this.isInWater()) {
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




    @Override
    protected void dropFewItems(boolean recentlyHit, int lootingLevel) {
        if (Loader.isModLoaded("etfuturum")) {
            // Drop 0-10 pieces of raw mutton.
            int shardcount = this.rand.nextInt(4); // generates values 0 through 10
            if (shardcount > 0) {
                this.entityDropItem(new ItemStack(ExampleMod.prismarineCrystal, shardcount), 0.0F);
            }

            int crystalcount = this.rand.nextInt(6); // generates values 0 through 10
            if (crystalcount > 0) {
                this.entityDropItem(new ItemStack(ExampleMod.prismarineShard, crystalcount), 0.0F);
            }


        }
        int scalecount = this.rand.nextInt(6); // generates values 0 through 10
        if (scalecount > 0) {
            this.entityDropItem(new ItemStack(ExampleMod.shinyScales, scalecount), 0.0F);
        }

        float tearchance = 100 * this.rand.nextFloat(); // generates values 0 through 10
        if (tearchance > 2.5) {
            this.entityDropItem(new ItemStack(ExampleMod.prismarineCrystal, 1), 0.0F);
        }
    }
    //  @Override
    public void moveEntitys(double strafe, double forward, double vertical) {
        if (!worldObj.isRemote) {
            float f4;
            if (this.isInWater()) {
                this.moveEntity(strafe, forward, vertical);  // Replace with appropriate method
                f4 = 0.8F;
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
                this.moveEntity(strafe, forward, vertical);  // Replace with direct movement handling
                this.motionX *= f4;
                this.motionX *= 0.900000011920929D;
                this.motionY *= 0.900000011920929D;
                this.motionY *= f4;
                this.motionZ *= 0.900000011920929D;
                this.motionZ *= f4;
            } else {
                super.moveEntity(strafe, forward, vertical);
            }
        }
        this.prevLimbSwingAmount = this.limbSwingAmount;
        double deltaX = this.posX - this.prevPosX;
        double deltaZ = this.posZ - this.prevPosZ;
        float delta = MathHelper.sqrt_double(deltaX * deltaX + deltaZ * deltaZ) * 4.0F;
        if (delta > 1.0F) {
            delta = 1.0F;
        }
        this.limbSwingAmount += (delta - this.limbSwingAmount) * 0.4F;
        this.limbSwing += this.limbSwingAmount;
    }

    @Override
    public boolean isNoDespawnRequired() {
        return true;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean shouldFear() {
        return isAgressive();
    }

    class SwimmingMoveHelper extends EntityMoveHelper {
        private final EntitySiren siren = EntitySiren.this;

        public SwimmingMoveHelper() {
            super(EntitySiren.this);
        }

        @Override
        public void onUpdateMoveHelper() {
            // Ensure that there is a path to follow and the entity is not being ridden
            if (this.siren.getNavigator() != null && !this.siren.getNavigator().noPath() && this.siren.riddenByEntity == null) {

                // Get the final path point. This is a PathPoint, not a Vec3.
                PathPoint targetPoint = this.siren.getNavigator().getPath().getFinalPathPoint();

                if (targetPoint != null) {
                    // Convert the PathPoint to Vec3 coordinates for easier calculation
                    Vec3 targetVec = Vec3.createVectorHelper(targetPoint.xCoord, targetPoint.yCoord, targetPoint.zCoord);

                    // Calculate the distance between the entity and the target position
                    double distanceX = targetVec.xCoord - this.siren.posX;
                    double distanceY = targetVec.yCoord - this.siren.posY;
                    double distanceZ = targetVec.zCoord - this.siren.posZ;

                    // Calculate the horizontal distance and total distance
                    double horizontalDistance = Math.sqrt(distanceX * distanceX + distanceZ * distanceZ);
                    double totalDistance = Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);

                    // Normalize the Y-axis movement direction
                    double normalizedY = distanceY / totalDistance;

                    // Calculate angle of movement
                    float angle = (float) (Math.atan2(distanceZ, distanceX) * (180D / Math.PI)) - 90.0F;

                    // Apply the angle and limit the rotation
                    this.siren.rotationYaw = MathHelper.clamp_float(this.siren.rotationYaw, -30F, 30F);

                    // Set the movement speed
                    this.siren.setAIMoveSpeed(1.0F);

                    // Apply vertical movement (e.g., for swimming or jumping)
                    this.siren.motionY += this.siren.getAIMoveSpeed() * normalizedY * 0.1D;

                    // If the entity is close to the target, we want to stop it from overshooting
                    if (horizontalDistance < Math.max(1.0F, this.siren.width)) {
                        // Apply the movement in X and Z based on the calculated yaw
                        float f = this.siren.rotationYaw * 0.017453292F;
                        this.siren.motionX -= MathHelper.sin(f) * 0.35F;
                        this.siren.motionZ += MathHelper.cos(f) * 0.35F;
                    }
                }
            } else {
                // If no path is available or the entity is on the ground, stop movement
                this.siren.setAIMoveSpeed(0.0F);
            }
        }

    }
}