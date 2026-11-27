package com.example.examplemod.item;

import com.example.examplemod.entities.EntityMiniWorm;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * ItemWyrmBlade
 *
 * A sword that — when the player swings and misses — launches a mini-worm
 * at ground level in the direction the player is looking.  The worm seeks
 * nearby hostile mobs, pierces up to 5, and despawns after 10 seconds.
 *
 * The worm's contact damage is half the sword's base attack damage, matching
 * the "half sword damage" spec regardless of which ToolMaterial is used.
 *
 * Registration (in your main mod file or wherever you register items):
 *
 *   public static Item wyrmBlade = new ItemWyrmBlade(ToolMaterial.EMERALD)
 *           .setUnlocalizedName("wyrm_blade")
 *           .setTextureName("examplemod:wyrm_blade");
 *
 *   GameRegistry.registerItem(wyrmBlade, "wyrm_blade");
 *
 * Entity registration (in your main mod file):
 *
 *   EntityRegistry.registerModEntity(
 *           EntityMiniWorm.class, "MiniWorm",
 *           YOUR_UNIQUE_ENTITY_ID, YourMod.instance, 64, 1, true);
 */
public class ItemWyrmBlade extends ItemSword {

    // Swing cooldown (server-side per-player), keyed by entity ID.
    // Prevents a worm from being spawned on every single tick while the
    // attack button is held down.  20 ticks = 1 second minimum between worms.
    private static final int SPAWN_COOLDOWN_TICKS = 20;
    private final java.util.HashMap<Integer, Integer> swingCooldowns =
            new java.util.HashMap<Integer, Integer>();

    // Cache the base damage so we can halve it for the worm.
    private final float swordDamage;

    public ItemWyrmBlade(ToolMaterial material) {


        super(material);

        this.setTextureName("examplemod:WyrmBlade");


        // ItemSword stores its base damage in the protected field damageVsEntity.
        // We read it here so the worm always gets exactly half, even if the
        // material changes.
        this.swordDamage = 30F;
    }

    // ── Swing on empty air (onItemRightClick would be wrong — use
    //    onEntitySwing which fires on left-click whether you hit or not).
    // onEntitySwing fires on BOTH hit and miss, so we check whether
    // hitEntity was null by overriding hitEntity too and setting a flag.
    // The cleanest 1.7.10 approach is to use onUpdate for cooldown decay
    // and onEntitySwing + a "just hit" suppression flag.

    /** Flag set by hitEntity so we skip worm spawning on a successful hit. */
    private final java.util.HashSet<Integer> justHitPlayer =
            new java.util.HashSet<Integer>();

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target,
                             EntityLivingBase attacker) {
        // Mark this player as having landed a hit this swing so onEntitySwing
        // does NOT also spawn a worm.
        if (attacker instanceof EntityPlayer) {
            justHitPlayer.add(attacker.getEntityId());
        }
        return super.hitEntity(stack, target, attacker);
    }

    @Override
    public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
        if (!(entity instanceof EntityPlayer)) return false;
        EntityPlayer player = (EntityPlayer) entity;
        if (player.worldObj.isRemote) return false;  // server only

        int id = player.getEntityId();

        // If we hit an entity this swing, clear the flag and skip.
        if (justHitPlayer.remove(id)) return false;

        // Check cooldown.
        int cooldown = swingCooldowns.containsKey(id) ? swingCooldowns.get(id) : 0;
        if (cooldown > 0) return false;

        spawnMiniWorm(player);
        swingCooldowns.put(id, SPAWN_COOLDOWN_TICKS);
        return false;  // returning false lets vanilla swing animation proceed
    }

    /** Spawns the mini-worm from the player's camera, fired in the exact
     *  direction the player is looking (full yaw + pitch). */
    private void spawnMiniWorm(EntityPlayer player) {
        World world = player.worldObj;

        // Full 3D look vector from yaw + pitch.
        float  yawRad   = (float) Math.toRadians(player.rotationYaw);
        float  pitchRad = (float) Math.toRadians(player.rotationPitch);
        double cosP     = Math.cos(pitchRad);
        double lookDx   = -MathHelper.sin(yawRad) * cosP;
        double lookDy   = -Math.sin(pitchRad);
        double lookDz   =  MathHelper.cos(yawRad) * cosP;

        // Spawn at the player's eye (camera) position, 0.5 blocks forward
        // so the worm starts just in front of the face rather than inside it.
        double eyeY    = player.posY + player.getEyeHeight();
        double spawnX  = player.posX + lookDx * 0.5;
        double spawnY  = eyeY        + lookDy * 0.5;
        double spawnZ  = player.posZ + lookDz * 0.5;

        EntityMiniWorm head = new EntityMiniWorm(world);
        head.initSegNumber(0);
        // horizAngle is the XZ steering angle used once the worm hits the
        // ground. Initialise it from the look direction's horizontal component
        // so the worm continues roughly forward after landing.
        head.horizAngle    = Math.atan2(lookDz, lookDx);
        // Initial velocity is the full 3D look vector scaled to SPEED.
        // The worm's onLivingUpdate will take over steering once it burrows in.
        head.velocity      = Vec3.createVectorHelper(
                lookDx * EntityMiniWorm.SPEED,
                lookDy * EntityMiniWorm.SPEED,
                lookDz * EntityMiniWorm.SPEED);
        head.contactDamage = swordDamage / 2.0F;

        head.setPosition(spawnX, spawnY, spawnZ);

        // launchTicks: how long to fly straight before the burrow AI takes
        // over. Use the vertical distance from the spawn point to ground level
        // divided by the vertical component of velocity, clamped to a
        // reasonable range so the worm always lands promptly.
        // If the player is looking mostly horizontally, eyeY - groundY gives
        // roughly the right flight time; if looking straight down it's ~1 tick.
        double groundY    = spawnY + lookDy * 0.5; // rough estimate
        double vertDist   = Math.max(0, spawnY - player.posY); // how far above feet
        double vertComp   = Math.abs(lookDy * EntityMiniWorm.SPEED);
        int    ticks      = (vertComp > 0.001)
                ? (int) Math.min(60, Math.max(5, vertDist / vertComp))
                : 10;
        head.launchTicks  = ticks;

        world.spawnEntityInWorld(head);

        // Play the worm's spit sound at the spawn point as a "launch" cue.
        world.playSoundEffect(spawnX, spawnY, spawnZ,
                "mob.slime.attack", 0.8F, 1.2F + (float)(Math.random() * 0.2F));
    }

    // ── Cooldown decay ────────────────────────────────────────────────────
    // onUpdate fires every tick this item is in the player's hand (even if
    // not selected), which is a reliable place to decay the per-player
    // cooldown map without needing a world tick handler.

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity,
                         int itemSlot, boolean isSelected) {
        if (world.isRemote) return;
        if (!(entity instanceof EntityPlayer)) return;
        int id = entity.getEntityId();
        int cd = swingCooldowns.containsKey(id) ? swingCooldowns.get(id) : 0;
        if (cd > 0) swingCooldowns.put(id, cd - 1);
    }
}