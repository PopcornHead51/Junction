package com.example.examplemod.entities;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * EntityStoneStatue — a frozen, no-AI snapshot of another entity.
 *
 * Design mirrors I&F 1.12's EntityStoneStatue but adapted for 1.7.10:
 *   - Stores the original entity's type name + full NBT snapshot so
 *     RenderStoneStatue can reconstruct the model for rendering.
 *   - Stores the frozen pose (yaw, pitch, limbSwing, swingProgress)
 *     that was captured at the moment of petrification.
 *   - Immune to all damage except OUT_OF_WORLD (void).
 *   - Implements IBlacklistedFromStatues so the gorgon ignores it.
 *   - No AI (isAIDisabled = true).
 */
public class EntityStoneStatue extends EntityLiving implements IBlacklistedFromStatues {

    // ── Rendering data ────────────────────────────────────────────────
    /** EntityList string name of the original entity (e.g. "EntityTroll").
     *  For players this is the sentinel string "Player". */
    public String entityTypeName = "";
    /** Full NBT snapshot of the original entity for model rendering.
     *  Empty for players (EntityPlayerMP blocks writeToNBTOptional). */
    public NBTTagCompound entitySnapshot = new NBTTagCompound();
    /** For player statues: the player's username, used to load their skin. */
    public String playerName = "";

    // ── Frozen pose ───────────────────────────────────────────────────
    public float statueYaw;
    public float statuePitch;
    public float statueLimbSwing;
    public float statueSwingProgress;
    /** True if the original entity had slim/small arms (Alex-model players). */
    public boolean smallArms;

    // ── Visual state ──────────────────────────────────────────────────
    private int crackAmount;

    // ── DataWatcher IDs ───────────────────────────────────────────────
    // Use high IDs that won't collide with EntityLivingBase (0-17) or
    // EntityLiving (18-19). 20+ is safe for custom entities.
    private static final int DW_ENTITY_NAME  = 20;
    private static final int DW_CRACK_AMOUNT = 21;
    private static final int DW_SMALL_ARMS   = 22;
    private static final int DW_PLAYER_NAME  = 23;

    public EntityStoneStatue(World world) {
        super(world);
        this.setSize(0.8F, 1.9F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_ENTITY_NAME,  "");
        this.dataWatcher.addObject(DW_CRACK_AMOUNT, 0);
        this.dataWatcher.addObject(DW_SMALL_ARMS,   (byte) 0);
        this.dataWatcher.addObject(DW_PLAYER_NAME,  "");
    }

    // ── IBlacklistedFromStatues ───────────────────────────────────────
    // IBlacklistedFromStatues also declares getCollisionBoundingBox() as
    // abstract, so we must implement it explicitly even though EntityLiving
    // already provides it.

    @Override
    public boolean canBeTurnedToStone() {
        return false;
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getCollisionBoundingBox() {
        return this.boundingBox;
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getCollisionBox(net.minecraft.entity.Entity entity) {
        return this.boundingBox;
    }

    // ── No AI ─────────────────────────────────────────────────────────
    // In 1.7.10 there is no isAIDisabled(). We disable AI by:
    //   1. Overriding isAIEnabled() to return false — EntityLiving checks
    //      this before running any task update loop.
    //   2. Never calling initEntityAI / registering any tasks.

    @Override
    protected boolean isAIEnabled() {
        return false;
    }

    // ── Damage immunity ───────────────────────────────────────────────

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        // Only void damage can destroy a statue (same as I&F 1.12)
        return source == DamageSource.outOfWorld;
    }

    // ── DataWatcher sync helpers ──────────────────────────────────────

    public String getEntityTypeName() {
        return this.dataWatcher.getWatchableObjectString(DW_ENTITY_NAME);
    }

    public void setEntityTypeName(String name) {
        this.dataWatcher.updateObject(DW_ENTITY_NAME, name);
    }

    public int getCrackAmount() {
        return this.dataWatcher.getWatchableObjectInt(DW_CRACK_AMOUNT);
    }

    public void setCrackAmount(int crack) {
        this.dataWatcher.updateObject(DW_CRACK_AMOUNT, crack);
        this.crackAmount = crack;
    }

    public boolean isSmallArms() {
        return this.dataWatcher.getWatchableObjectByte(DW_SMALL_ARMS) == 1;
    }

    public void setSmallArms(boolean small) {
        this.dataWatcher.updateObject(DW_SMALL_ARMS, (byte) (small ? 1 : 0));
        this.smallArms = small;
    }

    public String getPlayerName() {
        return this.dataWatcher.getWatchableObjectString(DW_PLAYER_NAME);
    }

    public void setPlayerName(String name) {
        this.dataWatcher.updateObject(DW_PLAYER_NAME, name != null ? name : "");
        this.playerName = name != null ? name : "";
    }

    // ── NBT ───────────────────────────────────────────────────────────

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("EntityTypeName", this.entityTypeName);
        tag.setTag("EntitySnapshot", this.entitySnapshot);
        tag.setFloat("StatueYaw",          this.statueYaw);
        tag.setFloat("StatuePitch",        this.statuePitch);
        tag.setFloat("StatueLimbSwing",    this.statueLimbSwing);
        tag.setFloat("StatueSwingProgress",this.statueSwingProgress);
        tag.setBoolean("SmallArms",        this.smallArms);
        tag.setInteger("CrackAmount",      this.crackAmount);
        tag.setString("PlayerName",        this.playerName);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.entityTypeName     = tag.getString("EntityTypeName");
        this.entitySnapshot     = tag.getCompoundTag("EntitySnapshot");
        this.statueYaw          = tag.getFloat("StatueYaw");
        this.statuePitch        = tag.getFloat("StatuePitch");
        this.statueLimbSwing    = tag.getFloat("StatueLimbSwing");
        this.statueSwingProgress = tag.getFloat("StatueSwingProgress");
        this.smallArms          = tag.getBoolean("SmallArms");
        this.crackAmount        = tag.getInteger("CrackAmount");
        this.playerName         = tag.getString("PlayerName");

        // Keep DataWatcher in sync after load
        setEntityTypeName(this.entityTypeName);
        setSmallArms(this.smallArms);
        setCrackAmount(this.crackAmount);
        setPlayerName(this.playerName);
    }

    // ── Initialise from a living target ──────────────────────────────

    /**
     * Snapshots all required data from {@code target} into this statue.
     * Call this immediately after construction, before spawning into the world.
     */
    public void captureFrom(EntityLivingBase target) {
        // ── Type name ─────────────────────────────────────────────────
        // Players are not in EntityList, so we use the sentinel "Player".
        // Everything else uses the registered EntityList string.
        if (target instanceof net.minecraft.entity.player.EntityPlayer) {
            this.entityTypeName = "Player";
            net.minecraft.entity.player.EntityPlayer player =
                    (net.minecraft.entity.player.EntityPlayer) target;
            setPlayerName(player.getCommandSenderName());
            System.out.println("[EntityStoneStatue.captureFrom] Player statue."
                    + " playerName=" + this.playerName);
        } else {
            String name = net.minecraft.entity.EntityList.getEntityString(target);
            System.out.println("[EntityStoneStatue.captureFrom] EntityList.getEntityString=" + name
                    + " for class=" + target.getClass().getName());
            this.entityTypeName = name != null ? name : target.getClass().getSimpleName();
        }
        setEntityTypeName(this.entityTypeName);
        System.out.println("[EntityStoneStatue.captureFrom] entityTypeName=" + this.entityTypeName);

        // Full NBT snapshot — players block writeToNBTOptional so skip them
        NBTTagCompound snap = new NBTTagCompound();
        if (!(target instanceof net.minecraft.entity.player.EntityPlayer)) {
            boolean nbtResult = target.writeToNBTOptional(snap);
            System.out.println("[EntityStoneStatue.captureFrom] writeToNBTOptional=" + nbtResult
                    + " snapshotKeys=" + snap.func_150296_c().size());
        } else {
            System.out.println("[EntityStoneStatue.captureFrom] Skipping NBT for player");
        }
        this.entitySnapshot = snap;

        // Frozen pose
        this.statueYaw          = target.rotationYaw;
        this.statuePitch        = target.rotationPitch;
        this.statueLimbSwing    = target.limbSwing;
        this.statueSwingProgress = target.swingProgress;

        // Small-arms flag for player-model entities
        if (target instanceof net.minecraft.entity.player.EntityPlayer) {
            net.minecraft.entity.player.EntityPlayer player =
                    (net.minecraft.entity.player.EntityPlayer) target;
            if (player instanceof net.minecraft.client.entity.AbstractClientPlayer) {
                // On the client we can check the actual skin type
                net.minecraft.client.entity.AbstractClientPlayer acp =
                        (net.minecraft.client.entity.AbstractClientPlayer) player;
                try {
                    com.mojang.authlib.properties.Property skinType =
                            acp.getGameProfile().getProperties().get("textures")
                                    .stream().findFirst().orElse(null);
                    // Slim/Alex arms are indicated by the "slim" model type; default to false
                    this.smallArms = false;
                } catch (Exception e) {
                    this.smallArms = false;
                }
            }
        }
        setSmallArms(this.smallArms);

        // Position + rotation matching the target
        this.rotationYaw      = target.rotationYaw;
        this.rotationPitch    = target.rotationPitch;
        this.rotationYawHead  = target.rotationYawHead;
        this.renderYawOffset  = target.renderYawOffset;
        this.prevRotationYaw       = target.prevRotationYaw;
        this.prevRotationPitch     = target.prevRotationPitch;
        this.prevRenderYawOffset   = target.prevRenderYawOffset;
    }
}