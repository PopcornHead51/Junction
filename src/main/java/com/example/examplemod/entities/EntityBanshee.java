package com.example.examplemod.entities;

import com.example.examplemod.client.JParticle;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/*import drzhark.mocreatures.entity.MoCEntityMob;
import drzhark.mocreatures.MoCreatures;

import drzhark.mocreatures.MoCreatures;
import drzhark.mocreatures.entity.MoCEntityMob; */
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;

import net.minecraft.util.DamageSource;

import net.minecraft.pathfinding.PathEntity;
import net.minecraftforge.client.event.sound.SoundEvent;

import java.util.Random;


public class EntityBanshee extends EntityMob {

    protected int spellTicks;
    private boolean isAggressive = false;
    private int attackTimer = 0;
    private PathEntity entitypath;



    public EntityBanshee(World p_i1738_1_) {
        super(p_i1738_1_);
        this.setSize(0.75F, 2.25F);
        this.noClip = true ;

    }

    public boolean attackEntityFrom(DamageSource p_70097_1_, float p_70097_2_) {

        if (p_70097_1_.equals(DamageSource.inWall)) {

            return false ;

        } else {

            return super.attackEntityFrom(p_70097_1_, p_70097_2_) ;

        }


    }

    protected void initEntityAI()
    {
        this.tasks.addTask(0, new EntityAISwimming(this));
       // this.tasks.addTask(2, new AICastingApell());
       // this.tasks.addTask(3, new EntityBanshee.AIUseSpell());
        //this.tasks.addTask(4, new EntityBanshee.AIChargeAttack());
        this.tasks.addTask(5, new EntityAIFleeSun(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.applyEntityAI();
    }

    protected void applyEntityAI()
    {
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true)) ;
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
    }

    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(34.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7.0D);
    }



    public EntityBanshee(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }
    public boolean isSpellcasting() {

        return false ;

    }

    public int getSpellTicks()
    {
        return this.spellTicks;
    }

    protected boolean isBanshee() {
        return true;
    }

    protected String ParticleType() {
        return "spore";
    }


    public boolean isAggressive() {
        return false;
    }

    public int getAttackTimer() {
        return 0;
    }

    public void setAttackTimer(int i) {

    }

    public void onUpdate()
    {
        super.onUpdate();
        this.noClip = false;

        if(this.ticksExisted % 2 == 0 && this.worldObj.isRemote)
         //   ExampleMod.proxy.spawnCustomParticle(this.ParticleType(), this.worldObj, this.posX + (double)(new Random().nextFloat() * this.width * 2.0F) - (double)this.width, this.posY + (double)(new Random().nextFloat() * this.height), this.posZ + (double)(new Random().nextFloat() * this.width * 2.0F) - (double)this.width, 0.0D, 0.0D, 0.0D, 0.20F, 0.21F, 0.23F);

        if(this.isBanshee() && this.getSpellTicks() > 8 && this.getSpellTicks() < 13) {
            this.worldObj.spawnParticle("explostion", this.posX, this.posY + this.height, this.posZ, 0.0D, 1.0D, 0.0D);
        }
    }

    @Override
    public void onLivingUpdate()
    {

        if (this.spellTicks > 0)
        {
            --this.spellTicks;
        }

        if (!worldObj.isRemote)
        {
            if (worldObj.isDaytime())
            {
                float brightness = getBrightness(1.0F);
                if ((brightness > 0.5F) && worldObj.canBlockSeeTheSky(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)) && ((rand.nextFloat() * 30F) < ((brightness - 0.4F) * 2.0F)))
                {
                    //fire = 300;
                    setFire(15);
                }
            }

            if (getEntityToAttack() != null)  //this is a path finding helper to attack other entities when flying
            {

                double xDistance = getEntityToAttack().posX - posX;
                double yDistance = getEntityToAttack().posY - posY;
                double zDistance = getEntityToAttack().posZ - posZ;
                double overallDistanceSquared = xDistance * xDistance + yDistance * yDistance + zDistance * zDistance;

                double flySpeed = getMoveSpeed();


                if (yDistance > 0) //fly up to player
                {
                    motionY += (yDistance / overallDistanceSquared) * 0.3D;
                }

                if (isOnAir() && overallDistanceSquared > 8) //chase player through air
                {
                    faceEntity(getEntityToAttack(), 10F, 10F);

                    motionX = xDistance / overallDistanceSquared * flySpeed;

                    motionZ = zDistance / overallDistanceSquared * flySpeed;
                }
            }
        }
        super.onLivingUpdate();
    }

    protected void updateAITasks()
    {
        super.updateAITasks();
        if(this.getAttackTarget() != null)
        {
            isAggressive = true;
            this.worldObj.setEntityState(this, (byte)11);
        }
        else
        {
            isAggressive = false;
            this.worldObj.setEntityState(this, (byte)34);
        }
    }



    public boolean isOnAir()
    {
        return worldObj.isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY - 0.2D), MathHelper.floor_double(posZ));
    }




    public float getMoveSpeed()
    {
        return 0.8F;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute()
    {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    protected Entity findPlayerToAttack()
    {

        {
            EntityPlayer entityPlayer = worldObj.getClosestVulnerablePlayerToEntity(this, 20D);
            if ((entityPlayer != null) && canEntityBeSeen(entityPlayer))
            {
                return entityPlayer;
            }
            else
            {
                return null;
            }
        }

    }

    @Override
    public void moveEntityWithHeading(float f, float f1)
    {


        if (handleWaterMovement())
        {
            double d = posY;
            moveFlying(f, f1, 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.80000001192092896D;
            motionY *= 0.80000001192092896D;
            motionZ *= 0.80000001192092896D;
        }
        else if (handleLavaMovement())
        {
            double d1 = posY;
            moveFlying(f, f1, 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.5D;
            motionY *= 0.5D;
            motionZ *= 0.5D;
        }
        else
        {
            float f2 = 0.91F;
            if (onGround)
            {
                f2 = 0.5460001F;
                Block block = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ));
                if (block != Blocks.air)
                {
                    f2 = block.slipperiness * 0.91F;
                }
            }
            float f3 = 0.162771F / (f2 * f2 * f2);
            moveFlying(f, f1, onGround ? 0.1F * f3 : 0.02F);
            f2 = 0.91F;
            if (onGround)
            {
                f2 = 0.5460001F;
                Block block = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ));
                if (block != Blocks.air)
                {
                    f2 = block.slipperiness * 0.91F;
                }
            }
            moveEntity(motionX, motionY, motionZ);
            motionX *= f2;
            motionY *= f2;
            motionZ *= f2;
            if (isCollidedHorizontally)
            {
                motionY = 0.20000000000000001D;
            }
            if (entityToAttack != null && entityToAttack.posY < posY && rand.nextInt(30) == 0)
            {
                motionY = -0.25D;
            }
        }
        prevLimbSwingAmount = limbSwingAmount;
        double d2 = posX - prevPosX;
        double d3 = posZ - prevPosZ;
        float f4 = MathHelper.sqrt_double((d2 * d2) + (d3 * d3)) * 4.0F;
        if (f4 > 1.0F)
        {
            f4 = 1.0F;
        }

        limbSwingAmount += (f4 - limbSwingAmount) * 0.4F;
        limbSwing += limbSwingAmount;
    }



    @Override
    protected void updateEntityActionState()
    {


        hasAttacked = false;
        float f = 16F;
        if (entityToAttack == null)
        {
            entityToAttack = findPlayerToAttack();
            if (entityToAttack != null)
            {
                entitypath = worldObj.getPathEntityToEntity(this, entityToAttack, f, true, false, false, true);
            }
        }
        else if (!entityToAttack.isEntityAlive())
        {
            entityToAttack = null;
        }
        else
        {
            float f1 = entityToAttack.getDistanceToEntity(this);
            if (canEntityBeSeen(entityToAttack))
            {
                attackEntity(entityToAttack, f1);
            }
        }
        if (!hasAttacked && (entityToAttack != null) && ((entitypath == null) || (rand.nextInt(10) == 0)))
        {
            entitypath = worldObj.getPathEntityToEntity(this, entityToAttack, f, true, false, false, true);
        }
        else if (((entitypath == null) && (rand.nextInt(80) == 0)) || (rand.nextInt(80) == 0))
        {
            boolean flag = false;
            int j = -1;
            int k = -1;
            int l = -1;
            float f2 = -99999F;
            for (int i1 = 0; i1 < 10; i1++)
            {
                int j1 = MathHelper.floor_double((posX + rand.nextInt(13)) - 6D);
                int k1 = MathHelper.floor_double((posY + rand.nextInt(7)) - 3D);
                int l1 = MathHelper.floor_double((posZ + rand.nextInt(13)) - 6D);
                float f3 = getBlockPathWeight(j1, k1, l1);
                if (f3 > f2)
                {
                    f2 = f3;
                    j = j1;
                    k = k1;
                    l = l1;
                    flag = true;
                }
            }

            if (flag)
            {
                entitypath = worldObj.getEntityPathToXYZ(this, j, k, l, 10F, true, false, false, true);
            }
        }
        int i = MathHelper.floor_double(boundingBox.minY);
        boolean flag1 = handleWaterMovement();
        boolean flag2 = handleLavaMovement();
        rotationPitch = 0.0F;
        if ((entitypath == null) || (rand.nextInt(100) == 0))
        {
            super.updateEntityActionState();
            entitypath = null;
            return;
        }
        //TODO 4FIX test!
        Vec3 vectorThreeDimensional = entitypath.getPosition(this); //client

        //vectorThreeDimensional vectorThreeDimensional = entitypath.getPosition(this); //server
        for (double d = width * 2.0F; (vectorThreeDimensional != null) && (vectorThreeDimensional.squareDistanceTo(posX, vectorThreeDimensional.yCoord, posZ) < (d * d));)
        {
            entitypath.incrementPathIndex();
            if (entitypath.isFinished())
            {
                vectorThreeDimensional = null;
                entitypath = null;
            }
            else
            {
                //vectorThreeDimensional = entitypath.getPosition(this); //server
                //TODO 4FIX test!
                vectorThreeDimensional = entitypath.getPosition(this);
            }
        }

        isJumping = false;
        if (vectorThreeDimensional != null)
        {
            double d1 = vectorThreeDimensional.xCoord - posX;
            double d2 = vectorThreeDimensional.zCoord - posZ;
            double d3 = vectorThreeDimensional.yCoord - i;
            float angleInDegreesToNewLocation = (float) ((Math.atan2(d2, d1) * 180D) / Math.PI) - 90F;
            float amountOfDegreesToChangeRotationYawBy = angleInDegreesToNewLocation - rotationYaw;
            moveForward = (float)getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
            for (; amountOfDegreesToChangeRotationYawBy < -180F; amountOfDegreesToChangeRotationYawBy += 360F)
            {
            }
            for (; amountOfDegreesToChangeRotationYawBy >= 180F; amountOfDegreesToChangeRotationYawBy -= 360F)
            {
            }
            if (amountOfDegreesToChangeRotationYawBy > 30F)
            {
                amountOfDegreesToChangeRotationYawBy = 30F;
            }
            if (amountOfDegreesToChangeRotationYawBy < -30F)
            {
                amountOfDegreesToChangeRotationYawBy = -30F;
            }
            rotationYaw += amountOfDegreesToChangeRotationYawBy;
            if (hasAttacked && (entityToAttack != null))
            {
                double xDistance = entityToAttack.posX - posX;
                double zDistance = entityToAttack.posZ - posZ;
                float previousRotationYaw = rotationYaw;
                rotationYaw = (float) ((Math.atan2(zDistance, xDistance) * 180D) / Math.PI) - 90F;
                float angleInDegreesBetweenPreviousAndNewRotationYaw = (((previousRotationYaw - rotationYaw) + 90F) * (float) Math.PI) / 180F;
                moveStrafing = -MathHelper.sin(angleInDegreesBetweenPreviousAndNewRotationYaw) * moveForward * 1.0F;
                moveForward = MathHelper.cos(angleInDegreesBetweenPreviousAndNewRotationYaw) * moveForward * 1.0F;
            }
            if (d3 > 0.0D)
            {
                isJumping = true;
            }
        }
        if (entityToAttack != null)
        {
            faceEntity(entityToAttack, 30F, 30F);
        }
        if (isCollidedHorizontally)
        {
            isJumping = true;
        }
        if ((rand.nextFloat() < 0.8F) && (flag1 || flag2))
        {
            isJumping = true;
        }
    }

    @Override
    protected void fall(float f)
    {}

    protected String getLivingSound() {
        return "examplemod:Banshee.ambient";
    }


    protected String getHurtSound() {
        return "examplemod:Banshee.hurt";
    }


    protected String getDeathSound() {
        return "examplemod:Banshee.death";
    }


}