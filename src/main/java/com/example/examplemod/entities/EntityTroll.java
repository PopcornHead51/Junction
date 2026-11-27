package com.example.examplemod.entities;

import astrotibs.villagenames.prismarine.minecraft.IBlockState;
import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.entities.ai.StatueCreator;
import com.example.examplemod.entities.ai.TrollAIFleeSun;
import com.example.examplemod.enums.EnumSkullType;
import com.example.examplemod.enums.EnumTroll;
import com.example.examplemod.event.GenericGriefEvent;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.Loader;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.AnimationHandler;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import javax.annotation.Nullable;

public class EntityTroll extends EntityMob implements IAnimatedEntity, IVillagerFear, IHumanoid {

    public static final boolean trollsDropWeapon = true;
    public static final double trollAttackStrength = 10;
    public static final double trollMaxHealth = 50;
    public static final int trollSpawnCheckChance = 1;

    public static final Animation ANIMATION_STRIKE_HORIZONTAL = Animation.create(20);
    public static final Animation ANIMATION_STRIKE_VERTICAL   = Animation.create(20);
    public static final Animation ANIMATION_SPEAK             = Animation.create(10);
    public static final Animation ANIMATION_ROAR              = Animation.create(25);

    public static final int VARIANT = 27;
    public static final int WEAPON  = 28;

    /** 0–20 float driven by StoneEntityProperties.isStone; used by ModelTroll.animateStatue. */
    public float stoneProgress;
    private int animationTick;
    private Animation currentAnimation;
    private boolean avoidSun = true;

    public EntityTroll(World worldIn) {
        super(worldIn);
        this.setSize(1.2F, 3.5F);
        initEntityAI();
        this.setType(EnumTroll.getBiomeType(worldObj.getBiomeGenForCoords((int) this.posX, (int) this.posY)));
        this.setWeapon(this.getVariant());
    }

    public EntityTroll(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v, v1, v2);
    }

    // ── Sun avoidance ─────────────────────────────────────────────────

    private void setAvoidSun(boolean day) {
        if (day && !avoidSun) {
            ((PathNavigate) this.getNavigator()).setAvoidSun(true);
            avoidSun = true;
        }
        if (!day && avoidSun) {
            ((PathNavigate) this.getNavigator()).setAvoidSun(false);
            avoidSun = false;
        }
    }

    // ── Spawn ─────────────────────────────────────────────────────────

    public boolean getCanSpawnHere() {
        BlockPos pos = new BlockPos(this);
        return this.getRNG().nextInt(trollSpawnCheckChance) == 0
                && !this.worldObj.canBlockSeeTheSky((int) this.posX, (int) (this.posY + 1), (int) this.posZ)
                && super.getCanSpawnHere();
    }

    // ── AI ────────────────────────────────────────────────────────────

    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new TrollAIFleeSun(this, 1.0D));
        this.tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        this.tasks.addTask(4, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F, 1.0F));
        this.tasks.addTask(5, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false));
        setAvoidSun(true);
    }

    // ── Attributes ────────────────────────────────────────────────────

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(trollAttackStrength);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(trollMaxHealth);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1D);
    }

    // ── Combat ────────────────────────────────────────────────────────

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (this.getRNG().nextBoolean()) {
            this.setAnimation(ANIMATION_STRIKE_VERTICAL);
        } else {
            this.setAnimation(ANIMATION_STRIKE_HORIZONTAL);
        }
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (source.getDamageType().contains("arrow")) return false;
        return super.attackEntityFrom(source, damage);
    }

    // ── DataWatcher ───────────────────────────────────────────────────

    @Override
    protected void entityInit() {
        super.entityInit();
        if (this.dataWatcher == null) this.dataWatcher = new DataWatcher(this);
        this.dataWatcher.addObject(VARIANT, 0);
        this.dataWatcher.addObject(WEAPON, 0);
    }

    private int getVariant() { return this.dataWatcher.getWatchableObjectInt(VARIANT); }
    private void setVariant(int variant) { this.dataWatcher.updateObject(VARIANT, variant); }

    public EnumTroll getType() { return EnumTroll.values()[getVariant()]; }
    public void setType(EnumTroll variant) { this.setVariant(variant.ordinal()); }

    private int getWeapon() { return this.dataWatcher.getWatchableObjectInt(WEAPON); }
    private void setWeapon(int variant) { this.dataWatcher.updateObject(WEAPON, variant); }

    public EnumTroll.Weapon getWeaponType() { return EnumTroll.Weapon.values()[getWeapon()]; }
    public void setWeaponType(EnumTroll.Weapon variant) { this.setWeapon(variant.ordinal()); }

    // ── NBT ───────────────────────────────────────────────────────────

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Variant", this.getVariant());
        compound.setInteger("Weapon", this.getWeapon());
        compound.setFloat("StoneProgress", stoneProgress);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.setVariant(compound.getInteger("Variant"));
        this.setWeapon(compound.getInteger("Weapon"));
        this.stoneProgress = compound.getFloat("StoneProgress");
    }

    @Override
    @Nullable
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingdata) {
        livingdata = super.onSpawnWithEgg(livingdata);
        this.setType(EnumTroll.getBiomeType(worldObj.getBiomeGenForCoords((int) this.posX, (int) this.posY)));
        this.setWeaponType(EnumTroll.getWeaponForType(this.getType()));
        return livingdata;
    }

    // ── Update ────────────────────────────────────────────────────────

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL
                && this.getAttackTarget() instanceof EntityPlayer) {
            this.setAttackTarget(null);
        }

        // ── stoneProgress: tick toward 20 when stone, back to 0 otherwise ──
        boolean stone = EntityGorgon.isStoneMob(this);
        if (stone && stoneProgress < 20.0F) {
            stoneProgress += 2F;
        } else if (!stone && stoneProgress > 0.0F) {
            stoneProgress -= 2F;
        }

        // ── Idle roar ─────────────────────────────────────────────────
        if (!stone && this.getAnimation() == NO_ANIMATION
                && this.getEntityToAttack() != null
                && this.getRNG().nextInt(100) == 0) {
            this.setAnimation(ANIMATION_ROAR);
        }
        if (this.getAnimation() == ANIMATION_ROAR && this.getAnimationTick() == 5) {
            this.playSound("examplemod:TROLL_ROAR", 1, 1);
        }

        // ── Passive regeneration ──────────────────────────────────────
        if (!stone && this.getHealth() < this.getMaxHealth() && this.ticksExisted % 30 == 0) {
            this.addPotionEffect(new PotionEffect(Potion.regeneration.id, 30, 1));
        }

        // ── Sun petrification ─────────────────────────────────────────
        setAvoidSun(this.worldObj.isDaytime());
        if (this.worldObj.isDaytime() && !this.worldObj.isRemote) {
            float f = this.getBrightness(0);
            BlockPos blockpos = this.ridingEntity instanceof EntityBoat
                    ? (new BlockPos(this.posX, (double) Math.round(this.posY), this.posZ)).up()
                    : new BlockPos(this.posX, (double) Math.round(this.posY), this.posZ);
            if (f > 0.5F && this.worldObj.canBlockSeeTheSky(
                    blockpos.getX(), blockpos.getY(), blockpos.getZ())) {

                StoneEntityProperties properties = EntityPropertiesHandler.INSTANCE
                        .getProperties(this, StoneEntityProperties.class);

                if (properties != null && !properties.isStone) {
                    // Start the transition: freeze and play sound.
                    // ModelTroll.animateStatue will lerp stoneProgress 0→20.
                    properties.isStone = true;
                    this.motionX = 0;
                    this.motionY = 0;
                    this.motionZ = 0;
                    this.setAnimation(NO_ANIMATION);
                    this.playSound("examplemod:GORGON_TURN_STONE", 1, 1);
                    // Sync to clients so stoneProgress animates on their end too
                    ExampleMod.NETWORK_WRAPPER.sendToAll(
                            new com.example.examplemod.message.MessageStoneStatue(
                                    this.getEntityId(), true));

                } else if (properties != null && properties.isStone && stoneProgress >= 20.0F) {
                    // Transition complete — spawn EntityStoneStatue, remove the troll
                    new StatueCreator(this);
                }
            }
        }

        // ── Attack animations ─────────────────────────────────────────
        if (this.getAnimation() == ANIMATION_STRIKE_VERTICAL && this.getAnimationTick() == 10) {
            float weaponX = (float) (posX + 1.9F * Math.cos((renderYawOffset + 90) * Math.PI / 180));
            float weaponZ = (float) (posZ + 1.9F * Math.sin((renderYawOffset + 90) * Math.PI / 180));
            float weaponY = (float) (posY + (0.2F));
            Block block = worldObj.getBlock((int) this.posX, (int) this.posY, (int) this.posZ);
            int meta = worldObj.getBlockMetadata((int) this.posX, (int) this.posY, (int) this.posZ);
            for (int i = 0; i < 20; i++) {
                double motionX = getRNG().nextGaussian() * 0.07D;
                double motionY = getRNG().nextGaussian() * 0.07D;
                double motionZ = getRNG().nextGaussian() * 0.07D;
                if (block.getMaterial().isSolid() && worldObj.isRemote) {
                    this.worldObj.spawnParticle("blockcrack_" + Block.getIdFromBlock(block) + "_" + meta,
                            weaponX + (this.getRNG().nextFloat() - 0.5F),
                            weaponY + (this.getRNG().nextFloat() - 0.5F),
                            weaponZ + (this.getRNG().nextFloat() - 0.5F),
                            motionX, motionY, motionZ);
                }
            }
        }

        if (this.getAnimation() == ANIMATION_STRIKE_VERTICAL
                && this.getEntityToAttack() != null
                && this.getDistanceSqToEntity(this.getEntityToAttack()) < 4D
                && this.getAnimationTick() == 10 && this.deathTime <= 0) {
            this.getEntityToAttack().attackEntityFrom(DamageSource.causeMobDamage(this),
                    (float) this.getAttributeMap()
                            .getAttributeInstance(SharedMonsterAttributes.attackDamage)
                            .getAttributeValue());
        }

        if (this.getAnimation() == ANIMATION_STRIKE_HORIZONTAL
                && this.getEntityToAttack() != null
                && this.getDistanceSqToEntity(this.getEntityToAttack()) < 4D
                && this.getAnimationTick() == 10 && this.deathTime <= 0) {
            this.getEntityToAttack().attackEntityFrom(DamageSource.causeMobDamage(this),
                    (float) this.getAttributeMap()
                            .getAttributeInstance(SharedMonsterAttributes.attackDamage)
                            .getAttributeValue());
            float f1 = 0.5F, f2 = ((EntityLivingBase)(this.getEntityToAttack())).moveForward;
            float f3 = 0.6F, f4 = MathHelper.sqrt_float(f2 * f2 + f3 * f3);
            if (f4 < 1.0F) f4 = 1.0F;
            f4 = f1 / f4; f2 *= f4; f3 *= f4;
            float f5 = MathHelper.sin(this.rotationYaw * 0.017453292F);
            float f6 = MathHelper.cos(this.rotationYaw * 0.017453292F);
            this.getEntityToAttack().motionX = f5;
            this.getEntityToAttack().motionZ = f6;
            this.getEntityToAttack().motionY = 0.4F;
        }

        // ── Block destruction when stuck ──────────────────────────────
        if (this.getNavigator().noPath()
                && this.getEntityToAttack() != null
                && this.getDistanceSqToEntity(this.getEntityToAttack()) > 3
                && this.getDistanceSqToEntity(this.getEntityToAttack()) < 30
                && this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            this.faceEntity(this.getEntityToAttack(), 30, 30);
            if (this.getAnimation() == NO_ANIMATION && this.rand.nextInt(15) == 0) {
                this.setAnimation(ANIMATION_STRIKE_VERTICAL);
            }
            if (this.getAnimation() == ANIMATION_STRIKE_VERTICAL && this.getAnimationTick() == 10) {
                float weaponX = (float) (posX + 1.9F * Math.cos((renderYawOffset + 90) * Math.PI / 180));
                float weaponZ = (float) (posZ + 1.9F * Math.sin((renderYawOffset + 90) * Math.PI / 180));
                float weaponY = (float) (posY + (this.getEyeHeight() / 2));
                BlockBreakExplosion explosion = new BlockBreakExplosion(
                        worldObj, this, weaponX, weaponY, weaponZ,
                        1F + this.getRNG().nextFloat());
                if (!MinecraftForge.EVENT_BUS.post(
                        new GenericGriefEvent(this, weaponX, weaponY, weaponZ))) {
                    explosion.doExplosionA();
                    explosion.doExplosionB(true);
                }
                this.playSound("random.explode", 1.0F, 1.0F);
            }
        }

        if (this.getAnimation() == ANIMATION_STRIKE_VERTICAL && this.getAnimationTick() == 10) {
            this.playSound("examplemod:ENTITY_PLAYER_ATTACK_SWEEP", 2.5F, 0.5F);
        }
        if (this.getAnimation() == ANIMATION_STRIKE_HORIZONTAL && this.getAnimationTick() == 10) {
            this.playSound("examplemod:ENTITY_PLAYER_ATTACK_SWEEP", 2.5F, 0.5F);
        }

        AnimationHandler.INSTANCE.updateAnimations(this);
    }

    // ── Death drops ───────────────────────────────────────────────────

    @Override
    protected void onDeathUpdate() {
        super.onDeathUpdate();
        if (this.deathTime == 20 && !this.worldObj.isRemote) {
            if (trollsDropWeapon) {
                if (this.getRNG().nextInt(3) == 0) {
                    ItemStack weaponStack = new ItemStack(this.getWeaponType().item, 1, 0);
                    weaponStack.attemptDamageItem(this.getRNG().nextInt(250), this.getRNG());
                    dropItemAt(weaponStack, this.posX, this.posY, this.posZ);
                } else {
                    ItemStack d1 = new ItemStack(Blocks.stonebrick, this.getRNG().nextInt(2) + 1, 0);
                    ItemStack d2 = new ItemStack(Blocks.stonebrick, this.getRNG().nextInt(2) + 1, 0);
                    if (this.getWeaponType() == EnumTroll.Weapon.AXE) {
                        d1 = new ItemStack(Items.stick,       this.getRNG().nextInt(2) + 1, 0);
                        d2 = new ItemStack(Blocks.cobblestone, this.getRNG().nextInt(2) + 1, 0);
                    } else if (this.getWeaponType() == EnumTroll.Weapon.COLUMN) {
                        d1 = new ItemStack(Blocks.stonebrick, this.getRNG().nextInt(2) + 1, 2);
                        d2 = new ItemStack(Blocks.stonebrick, this.getRNG().nextInt(2) + 1, 2);
                    } else if (this.getWeaponType() == EnumTroll.Weapon.COLUMN_FOREST) {
                        d1 = new ItemStack(Blocks.stonebrick, this.getRNG().nextInt(2) + 1, 1);
                        d2 = new ItemStack(Blocks.stonebrick, this.getRNG().nextInt(2) + 1, 2);
                    } else if (this.getWeaponType() == EnumTroll.Weapon.COLUMN_FROST) {
                        d1 = new ItemStack(Blocks.stonebrick, this.getRNG().nextInt(2) + 1, 0);
                        d2 = new ItemStack(Items.snowball,    this.getRNG().nextInt(4) + 1);
                    } else if (this.getWeaponType() == EnumTroll.Weapon.HAMMER) {
                        d1 = new ItemStack(Items.bone,         this.getRNG().nextInt(2) + 1, 0);
                        d2 = new ItemStack(Blocks.cobblestone, this.getRNG().nextInt(2) + 1, 0);
                    } else if (this.getWeaponType() == EnumTroll.Weapon.TRUNK) {
                        d1 = new ItemStack(Blocks.log, this.getRNG().nextInt(2) + 1, 0);
                        d2 = new ItemStack(Blocks.log, this.getRNG().nextInt(2) + 1, 0);
                    } else if (this.getWeaponType() == EnumTroll.Weapon.TRUNK_FROST) {
                        d1 = new ItemStack(Blocks.log,     this.getRNG().nextInt(4) + 1, 1);
                        d2 = new ItemStack(Items.snowball, this.getRNG().nextInt(4) + 1);
                    }
                    dropItemAt(d1, this.posX, this.posY, this.posZ);
                    dropItemAt(d2, this.posX, this.posY, this.posZ);
                }
            }
        }
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int lootingLevel) {
        if (this.rand.nextFloat() < 0.025F) {
            this.entityDropItem(new ItemStack(EnumSkullType.TROLL.skull_item), 0.0F);
        }
        if (this.rand.nextFloat() < 0.5F) {
            this.entityDropItem(new ItemStack(ExampleMod.trollTusk), 0.0F);
        }
        int leatherCount = this.rand.nextInt(4) + 1;
        this.entityDropItem(new ItemStack(this.getType().leather, leatherCount), 0.0F);
        int shroomCount = this.rand.nextInt(2) + 1;
        if (shroomCount > 0) {
            if (this.getType() == EnumTroll.FOREST)
                this.entityDropItem(new ItemStack(Blocks.brown_mushroom, shroomCount), 0.0F);
            else if (this.getType() == EnumTroll.FROST)
                this.entityDropItem(new ItemStack(Items.snowball, shroomCount), 0.0F);
            else if (this.getType() == EnumTroll.MOUNTAIN)
                this.entityDropItem(new ItemStack(Items.emerald, shroomCount), 0.0F);
        }
    }

    @Nullable
    private EntityItem dropItemAt(ItemStack stack, double x, double y, double z) {
        if (stack.stackSize > 0) {
            EntityItem item = new EntityItem(this.worldObj, x, y, z, stack);
            item.delayBeforeCanPickup = 10;
            if (captureDrops) this.capturedDrops.add(item);
            else this.worldObj.spawnEntityInWorld(item);
            return item;
        }
        return null;
    }

    // ── Sounds / misc ─────────────────────────────────────────────────

    @Override
    public void playLivingSound() {
        if (this.getAnimation() == IAnimatedEntity.NO_ANIMATION) this.setAnimation(ANIMATION_SPEAK);
        super.playLivingSound();
    }

    //@Override
    protected void playHurtSound(DamageSource source) {
        if (this.getAnimation() == IAnimatedEntity.NO_ANIMATION) this.setAnimation(ANIMATION_SPEAK);
    }

    @Override public int getAnimationTick() { return animationTick; }
    @Override public void setAnimationTick(int tick) { animationTick = tick; }
    @Override public Animation getAnimation() { return currentAnimation; }
    @Override public void setAnimation(Animation animation) { currentAnimation = animation; }
    @Override public Animation[] getAnimations() {
        return new Animation[]{ NO_ANIMATION, ANIMATION_STRIKE_HORIZONTAL,
                ANIMATION_STRIKE_VERTICAL, ANIMATION_SPEAK, ANIMATION_ROAR };
    }

    @Override protected String getLivingSound() { return "examplemod:TROLL_IDLE"; }
    @Override protected String getHurtSound()   { return "examplemod:TROLL_HURT"; }
    @Override protected String getDeathSound()  { return "examplemod:TROLL_DIE"; }
    @Override protected int getExperiencePoints(EntityPlayer player) { return 15; }
}