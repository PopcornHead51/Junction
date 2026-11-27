package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * 1.7.10 port of I&F EntityBlackFrostDragon (1.12.2).
 *
 * The Black Frost dragon is a fixed-stage-5 undead variant of the ice dragon,
 * used as a powerful boss-tier wild mob. Key differences from EntityIceDragon:
 *  - Always stage 5 (125 days), always female, never tameable/breedable
 *  - UNDEAD creature attribute (immune to Smite, takes sunlight damage, etc.)
 *  - Higher maximum armor (70)
 *  - Fixed blue_ variant — no random variant selection
 *  - No drops (scales, heart, blood return null)
 *  - No despawn, persistent
 *  - Increased flight chance (1/15 per tick vs default)
 *  - Commander UUID stored in NBT so it can be assigned to a controlling entity
 *  - isOnSameTeam() returns true for other IDreadMob instances
 *
 * DreadQueen-related content (DreadAIDragonFindQueen, DreadAITargetNonDread,
 * DragonAIEscort, getRidingQueen, updatePassenger queen branch, shouldRiderSit,
 * IDreadMob interface) is intentionally EXCLUDED per the port request.
 * If you later want DreadQueen support, those pieces can be re-added from
 * the original I&F source.
 */
public class EntityBlackFrostDragon extends EntityIceDragon {

    // ─────────────────────────────────────────────────────────────────────
    // Commander UUID — kept without DreadQueen logic, useful for
    // future "commanded by a custom boss" use case.
    // ─────────────────────────────────────────────────────────────────────

    /** UUID of the entity that "commands" this dragon (optional, may be null). */
    @Nullable
    private UUID commanderId = null;

    // ─────────────────────────────────────────────────────────────────────
    // Constructor
    // ─────────────────────────────────────────────────────────────────────

    public EntityBlackFrostDragon(World world) {
        super(world);

        this.maximumHealth = 3000;
        this.maximumArmor  = 70D;
        this.maximumDamage = 25D;
        updateAttributes();
        // heal() is a no-op when health==0 (it guards with health > 0.0F).
        // Call setHealth directly so the entity is never in a dead-but-alive limbo
        // between construction and onSpawnWithEgg.
        setHealth(getMaxHealth());

    }

    // ─────────────────────────────────────────────────────────────────────
    // AI
    // ─────────────────────────────────────────────────────────────────────

    /**
     * The Black Frost dragon does not add any extra tasks on top of those
     * already registered by EntityDragonBase.  The I&F version added
     * DreadAIDragonFindQueen and DragonAIEscort here; both are excluded.
     *
     * The targetTasks also originally contained DreadAITargetNonDread — a
     * target selector that attacks everything that isn't an IDreadMob.
     * Without that task the dragon falls back to the normal hostile-player
     * and EntityAIHurtByTarget tasks inherited from EntityDragonBase, which
     * is the correct behaviour for a stand-alone aggressive wild mob.
     */
    @Override
    protected void initEntityAI() {
        super.initEntityAI();
        // No extra tasks — see javadoc above.
    }

    // ─────────────────────────────────────────────────────────────────────
    // Variant — always blue, no random selection on spawn
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public String getVariantName(int variant) {
        return "blue_";
    }

    @Override
    protected Item getVariantScale(int variant) {
        return null; // No scale drops
    }

    @Override
    protected Item getVariantEgg(int variant) {
        return null; // No egg
    }

    // ─────────────────────────────────────────────────────────────────────
    // Drops — none
    // ─────────────────────────────────────────────────────────────────────

    @Override
    protected Item getHeartItem() {
        return null;
    }

    @Override
    protected Item getBloodItem() {
        return null;
    }

    @Override
    public boolean isBreedingItem(@Nullable ItemStack stack) {
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Fixed stage / age
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public int getDragonStage() {
        return 5;
    }

    @Override
    public int getAgeInDays() {
        return 125;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Creature attribute — UNDEAD
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Gender — always female (mirrors I&F isMale() = false)
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public boolean isMale() {
        return false;
    }


    // ─────────────────────────────────────────────────────────────────────
    // Spawn initialisation — always fully grown, full health, sitting=false
    // ─────────────────────────────────────────────────────────────────────

    /**
     * growDragon is a no-op for the Black Frost dragon.
     *
     * The base class onSpawnWithEgg calls growDragon(randomAge), which would
     * corrupt the fixed-age invariant and write a bogus value into the age
     * DataWatcher field.  Blocking it here keeps age at 0 in the DataWatcher
     * (which is fine — getAgeInDays() always returns 125 via the override
     * and getDragonStage() always returns 5, so nothing reads the raw field).
     */
    @Override
    public void growDragon(int days) {
        // Intentionally empty — Black Frost is permanently stage 5.
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {

        data = super.onSpawnWithEgg(data);

        setGender(false);
        setVariant(0);
        setSleeping(false);
        updateAttributes();

        // Use setHealth() directly — heal() is a no-op when health==0.
        setHealth(getMaxHealth());

        usingGroundAttack = true;
        setHunger(50);
        return data;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Despawn — never despawns
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public boolean isNoDespawnRequired() {
        return true;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }


    // ─────────────────────────────────────────────────────────────────────
    // canMove — also blocked when turned to stone (mirrors I&F canMove())
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public boolean canMove() {
        StoneEntityProperties props = EntityPropertiesHandler.INSTANCE
                .getProperties(this, StoneEntityProperties.class);
        if (props != null && props.isStone) return false;
        return super.canMove();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Commander UUID — persisted to NBT
    // ─────────────────────────────────────────────────────────────────────

    @Nullable
    public UUID getCommanderId() {
        return commanderId;
    }

    public void setCommanderId(@Nullable UUID uuid) {
        this.commanderId = uuid;
    }


    // ─────────────────────────────────────────────────────────────────────
    // Death diagnostics — override to print what triggers the death state
    // ─────────────────────────────────────────────────────────────────────

    @Override
    protected void onDeathUpdate() {
        if (!worldObj.isRemote) {
            System.out.println("[BlackFrost] onDeathUpdate called!"
                    + " health=" + getHealth()
                    + " maxHealth=" + getMaxHealth()
                    + " ageInDays=" + getAgeInDays()
                    + " isModelDead=" + isModelDead()
                    + " ticksExisted=" + ticksExisted);
            // Print full stack trace so we can see what called onDeathUpdate
            new Exception("[BlackFrost] onDeathUpdate stack trace").printStackTrace();
        }
        super.onDeathUpdate();
    }

    @Override
    public boolean attackEntityFrom(net.minecraft.util.DamageSource dmg, float damage) {
        if (!worldObj.isRemote) {
            System.out.println("[BlackFrost] attackEntityFrom: source=" + dmg.getDamageType()
                    + " damage=" + damage
                    + " health=" + getHealth()
                    + " maxHealth=" + getMaxHealth()
                    + " ticksExisted=" + ticksExisted);
        }
        return super.attackEntityFrom(dmg, damage);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setString("CommanderUUID",
                commanderId != null ? commanderId.toString() : "");
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("CommanderUUID", 8)) {
            String s = compound.getString("CommanderUUID");
            if (!s.isEmpty()) {
                try {
                    commanderId = UUID.fromString(s);
                } catch (IllegalArgumentException ignored) {}
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Steering — cannot be steered by a rider
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public boolean canBeSteered() {
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Armor ordinal — no armor can be equipped
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public int getArmorOrdinal(ItemStack stack) {
        return 0;
    }
}