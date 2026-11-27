package com.example.examplemod.event;

import com.chocolate.chocolateQuest.entity.mob.EntityHumanMob;

import com.example.examplemod.enums.ArmorSlot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class CQSpawnHandler {

    private static final int SCAN_RADIUS = 40;

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.world.isRemote) return;

        Entity entity = event.entity;
        if (!(entity instanceof EntityHumanMob)) return;

        EntityHumanMob human = (EntityHumanMob) entity;

        //  Average level of nearby players, else world progression
        List<EntityPlayer> players = event.world.getEntitiesWithinAABB(EntityPlayer.class,
                human.boundingBox.expand(SCAN_RADIUS, SCAN_RADIUS, SCAN_RADIUS));

        double sum = 0;
        int count = 0;
        for (EntityPlayer p : players) {
            PlayerLevelProperties props = PlayerLevelProperties.get(p);
            if (props != null) {
                sum += props.getLevel();
                count++;
            }
        }

        int targetLevelId = count != 0
                ? (int) Math.ceil(sum / count)
                : WorldProgressionData.get(event.world).getLevel();

        Level level = LevelRegistry.get(targetLevelId);
        if (level == null) return;

        //  Gear is self-describing (see OriginalGear), so this is idempotent
        //  and reversible — no per-entity bookkeeping needed.
        for (ArmorSlot slot : ArmorSlot.values()) {
            level.applyToSlot(human, slot);
        }

        // Weapon swaps can change ranged/healer status; rebuild AI to match.
        human.setAIForCurrentMode();
    }
}