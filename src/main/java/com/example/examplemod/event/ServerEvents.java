package com.example.examplemod.event;

import java.util.Random;

import com.example.examplemod.entities.*;
import com.example.examplemod.message.MessagePlayerHitMultipart;
import com.example.examplemod.packed.ExampleMod;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import com.example.examplemod.packed.ExampleMod;
import com.example.examplemod.entities.EntityDragonBase;
import com.example.examplemod.item.ItemDragonScaleArmor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.util.MathHelper;

import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import net.minecraftforge.event.entity.player.AttackEntityEvent;


/**
 * Handles Siren charm behavior in Forge 1.7.10.
 */
public class ServerEvents {

    private final Random rand = new Random();

    @SubscribeEvent
    public void onEntityUpdate(LivingUpdateEvent event) {
        EntityLivingBase entity = event.entityLiving;
        World world = entity.worldObj;

        // Only players, villagers, or other siren-hearers
        if (!(entity instanceof EntityPlayer
                || entity instanceof EntityVillager
                || entity instanceof IHearsSiren)) {
            return;
        }

        // Grab the SirenEntityProperties for this entity
        SirenEntityProperties props =
                EntityPropertiesHandler.INSTANCE
                        .getProperties(entity, SirenEntityProperties.class);
        if (props == null || props.sirenID == 0) {
            return;
        }

        // Locate the siren by ID and verify it's singing
        EntitySiren siren = props.getSiren(world);
        if (siren == null || !siren.isActuallySinging()) {
            props.isCharmed = false;
            props.sirenID   = 0;
            props.singTime  = 0;
            return;
        }

        // If wearing earplugs or sing time exceeded limit, break charm
        if (EntitySiren.isWearingEarplugs(entity) || props.singTime > 12000) {
            props.isCharmed      = false;
            props.sirenID        = 0;
            props.singTime       = 0;
            siren.singCooldown   = 2000;
            return;
        }

        // Still charmed
        props.isCharmed = true;
        props.singTime++;

        // Occasionally spawn heart particles around the charmed entity
        if (rand.nextInt(7) == 0) {
            double px = entity.posX + (rand.nextDouble() - 0.5D) * 3.0D;
            double py = entity.posY + (rand.nextDouble() - 0.5D) * 3.0D;
            double pz = entity.posZ + (rand.nextDouble() - 0.5D) * 3.0D;
            world.spawnParticle("heart", px, py, pz, 0.0D, 0.0D, 0.0D);
        }

        // If the entity collides horizontally, make them jump
        if (entity.isCollidedHorizontally) {
            if (entity instanceof EntityPlayer) {
                entity.motionY = 0.42D;
            } else if (entity instanceof EntityLiving) {
                ((EntityLiving) entity).getJumpHelper().setJumping();
            }
        }

        // Gently nudge the entity toward the siren
        double dx = Math.signum(siren.posX - entity.posX) * 0.5D - entity.motionX;
        double dy = Math.signum(siren.posY - entity.posY + 1.0D) * 0.5D - entity.motionY;
        double dz = Math.signum(siren.posZ - entity.posZ) * 0.5D - entity.motionZ;
        entity.motionX += dx * 0.1D;
        entity.motionY += dy * 0.1D;
        entity.motionZ += dz * 0.1D;

        // Rotate non-players to face the siren
        double sx = siren.posX - entity.posX;
        double sz = siren.posZ - entity.posZ;
        double sy = (siren.posY - 1.0D) - entity.posY;
        double horiz = MathHelper.sqrt_double(sx * sx + sz * sz);
        float yaw   = (float)(Math.toDegrees(Math.atan2(sz, sx)) - 90.0D);
        float pitch = (float)(-Math.toDegrees(Math.atan2(sy, horiz)));
        if (!(entity instanceof EntityPlayer)) {
            entity.rotationYaw   = updateRotation(entity.rotationYaw,   yaw,   30.0F);
            entity.rotationPitch = updateRotation(entity.rotationPitch, pitch, 30.0F);
        }

        // If very close to the siren, break charm and trigger attack
        if (entity.getDistanceToEntity(siren) < 5.0D) {
            props.isCharmed    = false;
            props.sirenID      = 0;
            props.singTime     = 0;
            siren.singCooldown = 2000;
            siren.setSinging(false);
            siren.setAttackTarget(entity);
            siren.setAggressive(true);
            siren.triggerOtherSirens(entity);
        }

        // If siren dies, runs off, or player is creative, break charm
        if (siren.isDead
                || entity.getDistanceToEntity(siren) > EntitySiren.SEARCH_RANGE * 2
                || props.getSiren(world) == null
                || (entity instanceof EntityPlayer && ((EntityPlayer)entity).capabilities.isCreativeMode)) {
            props.isCharmed = false;
            props.sirenID   = 0;
            props.singTime  = 0;
        }
    }

    @SubscribeEvent
    public void onPlayerAttackMob(AttackEntityEvent event) {
        if (event.target instanceof EntityMultipart && event.entity instanceof EntityPlayer) {
            event.setCanceled(true);
            EntityLivingBase parent = ((EntityMultipart) event.target).getParent();
            ((EntityPlayer) event.entity).attackTargetEntityWithCurrentItem(parent);
            int extraData = 0;
            if (event.target instanceof EntityHydraHead && parent instanceof EntityHydra) {
                extraData = ((EntityHydraHead) event.target).headIndex;
                ((EntityHydra) parent).triggerHeadFlags(extraData);
            }
            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessagePlayerHitMultipart(parent.getEntityId(), extraData));
        }
    }

    /** Smoothly rotate 'current' toward 'target' by at most 'maxInc'. */
    private static float updateRotation(float current, float target, float maxInc) {
        float diff = MathHelper.wrapAngleTo180_float(target - current);
        if (diff >  maxInc) diff =  maxInc;
        if (diff < -maxInc) diff = -maxInc;
        return current + diff;
    }

    // ── Helper: get ItemDragonScaleArmor from a slot, or null ────────────────
    private static ItemDragonScaleArmor scaleArmor(EntityLivingBase entity, int slot) {
        if (entity.getEquipmentInSlot(slot) == null) return null;
        Item item = entity.getEquipmentInSlot(slot).getItem();
        return item instanceof ItemDragonScaleArmor ? (ItemDragonScaleArmor) item : null;
    }

    /**
     * Reduces fire damage when the player wears fire dragon scale armor.
     * Each piece reduces dragon fire by 10/30/20/10% (helmet/chest/legs/boots).
     */
    @SubscribeEvent
    public void onLivingHurtFireScale(LivingHurtEvent event) {
        EntityLivingBase entity = event.entityLiving;
        net.minecraft.util.DamageSource src = event.source;

        boolean isFire = src.isFireDamage()
                || src == net.minecraft.util.DamageSource.inFire
                || src == net.minecraft.util.DamageSource.onFire
                || src == net.minecraft.util.DamageSource.lava;

        if (!isFire) return;

        float reduction = 0.0F;
        ItemDragonScaleArmor a;
        if ((a = scaleArmor(entity, 4)) != null && "fire".equals(a.dragonType)) reduction += 0.1F; // helmet
        if ((a = scaleArmor(entity, 3)) != null && "fire".equals(a.dragonType)) reduction += 0.3F; // chest
        if ((a = scaleArmor(entity, 2)) != null && "fire".equals(a.dragonType)) reduction += 0.2F; // legs
        if ((a = scaleArmor(entity, 1)) != null && "fire".equals(a.dragonType)) reduction += 0.1F; // boots

        if (reduction > 0) {
            event.ammount *= (1.0F - reduction);
        }
    }

    /**
     * Reduces ice/cold damage when the player wears ice dragon scale armor.
     * Each piece reduces dragon ice damage by 10/30/20/10%.
     */
    @SubscribeEvent
    public void onLivingHurtIceScale(LivingHurtEvent event) {
        EntityLivingBase entity = event.entityLiving;
        net.minecraft.util.DamageSource source = event.source;

        boolean isIceDamage = "generic".equals(source.damageType)
                || "drown".equals(source.damageType)
                || source == net.minecraft.util.DamageSource.drown;

        if (!isIceDamage) return;

        float reduction = 0.0F;
        ItemDragonScaleArmor a;
        if ((a = scaleArmor(entity, 4)) != null && "ice".equals(a.dragonType)) reduction += 0.1F;
        if ((a = scaleArmor(entity, 3)) != null && "ice".equals(a.dragonType)) reduction += 0.3F;
        if ((a = scaleArmor(entity, 2)) != null && "ice".equals(a.dragonType)) reduction += 0.2F;
        if ((a = scaleArmor(entity, 1)) != null && "ice".equals(a.dragonType)) reduction += 0.1F;

        if (reduction > 0) {
            event.ammount *= (1.0F - reduction);
        }
    }

    /**
     * Reduces lightning damage when the player wears lightning dragon scale armor.
     * Each piece reduces dragon lightning damage by 10/30/20/10%.
     */
    @SubscribeEvent
    public void onLivingHurtLightningScale(LivingHurtEvent event) {
        EntityLivingBase entity = event.entityLiving;
        net.minecraft.util.DamageSource source = event.source;

        boolean isLightning = "lightningBolt".equals(source.damageType)
                || source == net.minecraft.util.DamageSource.magic;

        if (!isLightning) return;

        float reduction = 0.0F;
        ItemDragonScaleArmor a;
        if ((a = scaleArmor(entity, 4)) != null && "lightning".equals(a.dragonType)) reduction += 0.1F;
        if ((a = scaleArmor(entity, 3)) != null && "lightning".equals(a.dragonType)) reduction += 0.3F;
        if ((a = scaleArmor(entity, 2)) != null && "lightning".equals(a.dragonType)) reduction += 0.2F;
        if ((a = scaleArmor(entity, 1)) != null && "lightning".equals(a.dragonType)) reduction += 0.1F;

        if (reduction > 0) {
            event.ammount *= (1.0F - reduction);
        }
    }

    /**
     * Cancels the default render for entities riding a dragon.
     * They are re-rendered by RenderDragonBase.renderDragonRider() at the correct
     * GL position, so we must suppress the normal render pass to avoid double-rendering.
     *
     * Also cancels first-person render of the local player while riding (I&F exact behaviour).
     */
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    @SubscribeEvent
    public void onPreRenderLiving(RenderLivingEvent.Pre event) {
        net.minecraft.entity.EntityLivingBase entity = event.entity;
        // Cancel vanilla render only when the player is the CONTROLLING passenger
        // (tamed dragon, owner, saddle equipped). The dragon's renderEquippedItems
        // will draw them in bone space instead.
        // For grabbed prey (ANIMATION_SHAKEPREY), vanilla renders the player at
        // whatever position updateRiderPosition set — no override needed.
        if (entity.ridingEntity instanceof EntityDragonBase) {
            EntityDragonBase dragon = (EntityDragonBase) entity.ridingEntity;
            if (entity == dragon.getControllingPassenger()) {
                event.setCanceled(true);
                return;
            }
        }
        // Clean up stale UUIDs for players that have dismounted
        if (!com.example.examplemod.proxy.ClientProxy.currentDragonRiders.isEmpty()) {
            if (entity == net.minecraft.client.Minecraft.getMinecraft().thePlayer
                    && !(entity.ridingEntity instanceof EntityDragonBase)) {
                com.example.examplemod.proxy.ClientProxy.currentDragonRiders
                        .remove(entity.getUniqueID());
            }
        }
    }

}