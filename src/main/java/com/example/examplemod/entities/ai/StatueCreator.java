package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityStoneStatue;
import com.example.examplemod.entities.IBlacklistedFromStatues;
import net.ilexiconn.llibrary.server.entity.multipart.IMultipartEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * StatueCreator — replaces the YeGamolChattels-based implementation.
 *
 * Spawns an {@link EntityStoneStatue} at the target's position that
 * visually reproduces the target's frozen pose, then kills the original.
 *
 * Call sites:
 *   - EntityGorgon.onLivingUpdate  (players and non-player mobs)
 *   - EntityTroll.onLivingUpdate   (sun exposure, when stoneProgress >= 20)
 *   - ItemGorgonHead.onPlayerStoppedUsing
 */
public class StatueCreator {

    private final boolean success;

    /**
     * @param target the living entity to petrify. Must be server-side
     *               ({@code !world.isRemote}).
     */
    public StatueCreator(EntityLivingBase target) {
        World world = target.worldObj;

        System.out.println("[StatueCreator] Called for: " + target.getClass().getSimpleName()
                + " isRemote=" + world.isRemote
                + " pos=(" + target.posX + "," + target.posY + "," + target.posZ + ")");

        // Never petrify something that is already a statue or immune
        if (target instanceof EntityStoneStatue) {
            System.out.println("[StatueCreator] ABORT: target is already an EntityStoneStatue");
            success = false;
            return;
        }
        if (target instanceof IBlacklistedFromStatues
                && !((IBlacklistedFromStatues) target).canBeTurnedToStone()) {
            System.out.println("[StatueCreator] ABORT: IBlacklistedFromStatues and canBeTurnedToStone=false");
            success = false;
            return;
        }

        // ── Spawn the statue ──────────────────────────────────────────
        EntityStoneStatue statue = new EntityStoneStatue(world);
        System.out.println("[StatueCreator] EntityStoneStatue constructed");

        statue.captureFrom(target);
        System.out.println("[StatueCreator] captureFrom done."
                + " typeName=" + statue.entityTypeName
                + " snapshotEmpty=" + statue.entitySnapshot.hasNoTags()
                + " yaw=" + statue.statueYaw);

        statue.setLocationAndAngles(
                target.posX, target.posY, target.posZ,
                target.rotationYaw, target.rotationPitch);
        statue.rotationYawHead   = target.rotationYawHead;
        statue.renderYawOffset   = target.renderYawOffset;
        statue.prevRotationYaw       = target.prevRotationYaw;
        statue.prevRenderYawOffset   = target.prevRenderYawOffset;

        System.out.println("[StatueCreator] Spawning statue at ("
                + statue.posX + "," + statue.posY + "," + statue.posZ + ")");
        boolean spawned = world.spawnEntityInWorld(statue);
        System.out.println("[StatueCreator] spawnEntityInWorld=" + spawned
                + " entityId=" + statue.getEntityId()
                + " isDead=" + statue.isDead);

        // ── Kill the original ─────────────────────────────────────────
        if (target instanceof IMultipartEntity) {
            net.minecraft.entity.Entity[] parts = ((IMultipartEntity) target).getParts();
            if (parts != null) {
                System.out.println("[StatueCreator] Killing " + parts.length + " multipart parts");
                for (net.minecraft.entity.Entity part : parts) part.setDead();
            }
        }
        target.setDead();
        System.out.println("[StatueCreator] SUCCESS. target.isDead=" + target.isDead);

        success = true;
    }

    /**
     * @return true if the statue was successfully created and the target killed.
     */
    public boolean isSuccess() {
        return success;
    }
}