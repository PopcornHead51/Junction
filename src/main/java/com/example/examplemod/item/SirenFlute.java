package com.example.examplemod.item;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import java.util.List;

public class SirenFlute extends Item {

    public SirenFlute() {
        super();
        this.setUnlocalizedName("siren_flute");
        this.setTextureName("examplemod:siren_flute");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        System.out.println("clicked");
        if (!world.isRemote) {
            // Get all entities within a 10-block radius
            List<EntityLiving> entities = world.getEntitiesWithinAABB(EntityLiving.class, player.boundingBox.expand(10.0D, 10.0D, 10.0D));

            // Loop through the entities and apply the passive effect
            for (EntityLiving entity : entities) {
                if (entity instanceof EntityMob) {
                    applyPassiveEffect(entity, player);
                }
            }

            // Register the event to apply the passive effect every tick for 10 seconds
            PassiveEffectManager.startPassiveEffect(world, player, this);
        }

        return stack;
    }

    public void applyPassiveEffect(EntityLiving entity, EntityPlayer player) {
        // Only set the attack target to null if the entity is targeting the player
        if (entity.getAttackTarget() == player) {
            entity.setAttackTarget(null);
            System.out.println("passified");
        }

        // Also make sure the EntityToAttack is null if it's targeting the player
//        if (entity instanceof EntityMob) {
//            ((EntityMob) entity).setEntityToAttack(null);
//        }
    }

    // Static inner class to handle passive effect duration
    public static class PassiveEffectManager {

        private static int effectDuration = 200;  // 10 seconds (200 ticks)
        private static EntityPlayer player;
        private static World world;
        private static SirenFlute itemInstance;

        public static void startPassiveEffect(World worldIn, EntityPlayer playerIn, SirenFlute item) {
            world = worldIn;
            player = playerIn;
            itemInstance = item; // Pass the SirenFlute instance to access its non-static methods
            // Register the event to listen to world ticks
            MinecraftForge.EVENT_BUS.register(new PassiveEffectTask());
        }

        public static class PassiveEffectTask {

            @SubscribeEvent
            public void onWorldTick(TickEvent.WorldTickEvent event) {
                if (world == null || player == null) return;

                if (effectDuration > 0) {
                    // Continuously apply the passive effect for the duration of the effect
                    List<EntityLiving> entities = world.getEntitiesWithinAABB(EntityLiving.class, player.boundingBox.expand(10.0D, 10.0D, 10.0D));
                    for (EntityLiving entity : entities) {
                        if (entity instanceof EntityMob) {
                            itemInstance.applyPassiveEffect(entity, player);  // Call non-static method
                        }
                    }

                    effectDuration--;
                } else {
                    // When the duration ends, stop the task
                    MinecraftForge.EVENT_BUS.unregister(this);
                }
            }
        }
    }
}
