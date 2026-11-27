package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Fire dragon egg entity.
 *
 * Hatching conditions (I&F DragonType.FIRE.updateEggCondition):
 *   - The block at the egg's position must be fire
 *   - dragonAge increments each tick while in fire
 *   - When dragonAge >= HATCH_TIME and still in fire:
 *       remove fire, spawn tamed EntityFireDragon owned by placer, setDead()
 *
 * Structure mirrors F&A EntityDinosaurEgg:
 *   - IEntityAdditionalSpawnData for client sync of variant
 *   - DataWatcher slot for dragonAge (progress counter)
 *   - No AI, no movement, cannotDespawn
 *   - interact(empty hand) = pick up as item; attacked = break into item
 */
public class EntityFireDragonEgg extends EntityLiving implements IEntityAdditionalSpawnData {

    /** DataWatcher slot for hatch progress counter */
    private static final int DW_DRAGON_AGE = 20;
    /** DataWatcher slot for variant (0=red, 1=green, 2=bronze, 3=gray) */
    private static final int DW_VARIANT = 21;

    /** Ticks of fire contact required to hatch (~1 in-game day at 20 ticks/s = 24000) */
    public static final int HATCH_TIME = 60;

    /** Username of the player who placed the egg — becomes owner on hatch */
    public String ownerName = "";

    public EntityFireDragonEgg(World world) {
        super(world);
        this.isImmuneToFire = true;
        this.setSize(0.45F, 0.55F);
        this.preventEntitySpawning = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed).setBaseValue(0D);
        getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.maxHealth).setBaseValue(10D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(DW_DRAGON_AGE, 0);
        dataWatcher.addObject(DW_VARIANT,    0);
    }

    // ── DataWatcher accessors ────────────────────────────────────────────

    public int getDragonAge() { return dataWatcher.getWatchableObjectInt(DW_DRAGON_AGE); }
    public void setDragonAge(int v) { dataWatcher.updateObject(DW_DRAGON_AGE, v); }

    public int getVariant() { return dataWatcher.getWatchableObjectInt(DW_VARIANT); }
    public void setVariant(int v) { dataWatcher.updateObject(DW_VARIANT, v); }

    // ── Hatching ─────────────────────────────────────────────────────────

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.motionX = 0; this.motionY = 0; this.motionZ = 0;
        if (!worldObj.isRemote) {
            tickHatching();
        }
        // Client: crack particles while almost hatched
        if (worldObj.isRemote && getDragonAge() > HATCH_TIME * 0.9) {
            for (int i = 0; i < 3; i++) {
                worldObj.spawnParticle("lava",
                        posX + (rand.nextDouble() - 0.5) * width,
                        posY + rand.nextDouble() * height,
                        posZ + (rand.nextDouble() - 0.5) * width,
                        rand.nextGaussian() * 0.1, rand.nextGaussian() * 0.1, rand.nextGaussian() * 0.1);
            }
        }
    }

    /**
     * I&F DragonType.FIRE.updateEggCondition() ported to 1.7.10.
     * Block at egg position must be fire to advance the counter.
     * When dragonAge > HATCH_TIME AND still in fire: hatch.
     */
    private void tickHatching() {
        int bx = net.minecraft.util.MathHelper.floor_double(posX);
        int by = net.minecraft.util.MathHelper.floor_double(posY);
        int bz = net.minecraft.util.MathHelper.floor_double(posZ);

        boolean inFire = worldObj.getBlock(bx, by, bz) == Blocks.fire
                || worldObj.getBlock(bx, by - 1, bz) == Blocks.fire;

        if (inFire) {
            setDragonAge(getDragonAge() + 1);
        }

        if (getDragonAge() >= HATCH_TIME && inFire) {
            // Remove fire block
            worldObj.setBlockToAir(bx, by, bz);

            // Spawn tamed fire dragon
            EntityFireDragon dragon = new EntityFireDragon(worldObj);
            dragon.setLocationAndAngles(bx + 0.5, by + 1, bz + 0.5,
                    worldObj.rand.nextFloat() * 360F, 0F);
            dragon.setHunger(50);
            dragon.setAgeInDays(0);

            // Tame to owner
            if (!ownerName.isEmpty()) {
                dragon.setTamed(true);
                dragon.func_152115_b(ownerName); // setOwnerName (EntityTameable 1.7.10)
            }

            // Hatch sounds
            worldObj.playSoundAtEntity(this, "random.fizz", 2.5F, 1.0F);

            // Hatch particles
            for (int i = 0; i < 12; i++) {
                worldObj.spawnParticle("largeexplode",
                        posX + rand.nextGaussian() * 0.5, posY + rand.nextDouble() * height,
                        posZ + rand.nextGaussian() * 0.5, 0, 0, 0);
            }

            if (!worldObj.isRemote) {
                worldObj.spawnEntityInWorld(dragon);
                // Notify nearby players
                EntityPlayer nearest = worldObj.getClosestPlayerToEntity(this, 16.0);
                if (nearest != null) {
                    nearest.addChatMessage(new net.minecraft.util.ChatComponentTranslation(
                            "chat.examplemod.egg.hatched"));
                }
            }
            setDead();
        }
    }

    // ── Interaction ──────────────────────────────────────────────────────

    /** Right-click with empty hand = pick up egg as item (F&A pattern) */
//    @Override
//    public boolean interact(EntityPlayer player) {
//        ItemStack held = player.getHeldItem();
//        if (held == null && !worldObj.isRemote) {
//            if (ExampleMod.itemFireDragonEgg != null) {
//                ItemStack eggItem = new ItemStack(ExampleMod.itemFireDragonEgg);
//                NBTTagCompound tag = new NBTTagCompound();
//                tag.setInteger("Variant", getVariant());
//                eggItem.setTagCompound(tag);
//                if (!player.capabilities.isCreativeMode) {
//                    player.inventory.addItemStackToInventory(eggItem);
//                }
//            }
//            worldObj.playSoundAtEntity(this, "random.pop", 0.2F, 1.5F);
//            setDead();
//            return true;
//        }
//        return false;
//    }

    /** Attacked = break into egg item (F&A EntityDinosaurEgg.attackEntityFrom) */
//    @Override
//    public boolean attackEntityFrom(DamageSource source, float damage) {
//        if (damage > 0 && !worldObj.isRemote && !isDead) {
//            if (ExampleMod.itemFireDragonEgg != null) {
//                ItemStack eggItem = new ItemStack(ExampleMod.itemFireDragonEgg);
//                NBTTagCompound tag = new NBTTagCompound();
//                tag.setInteger("Variant", getVariant());
//                eggItem.setTagCompound(tag);
//                entityDropItem(eggItem, 0F);
//            }
//            worldObj.playSoundAtEntity(this, "random.pop", 0.2F,
//                    ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1F) * 2F);
//            setDead();
//        }
//        return super.attackEntityFrom(source, damage);
//    }

    // ── Despawn / physics prevention ─────────────────────────────────────

    @Override protected boolean canDespawn()         { return false; }
    @Override public boolean isNoDespawnRequired()   { return true; }
    @Override public boolean canBePushed()           { return false; }
    @Override protected boolean canTriggerWalking()  { return false; }
    @Override public AxisAlignedBB getCollisionBox(Entity e) { return boundingBox; }
    @Override public AxisAlignedBB getBoundingBox()          { return boundingBox; }
    @Override public boolean canBeCollidedWith()             { return !isDead; }
    @Override protected void collideWithEntity(Entity e)     {}

    // ── NBT ──────────────────────────────────────────────────────────────

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("DragonAge", getDragonAge());
        tag.setInteger("Variant",   getVariant());
        tag.setString("OwnerName",  ownerName);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setDragonAge(tag.getInteger("DragonAge"));
        setVariant(tag.getInteger("Variant"));
        ownerName = tag.getString("OwnerName");
    }

    // ── IEntityAdditionalSpawnData — client sync ──────────────────────────

    @Override
    public void writeSpawnData(ByteBuf buf) {
        buf.writeInt(getVariant());
        buf.writeInt(ownerName.length());
        for (char c : ownerName.toCharArray()) buf.writeChar(c);
    }

    @Override
    public void readSpawnData(ByteBuf buf) {
        setVariant(buf.readInt());
        int len = buf.readInt();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append(buf.readChar());
        ownerName = sb.toString();
    }
}
