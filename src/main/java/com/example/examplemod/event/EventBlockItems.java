package com.example.examplemod.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class EventBlockItems {

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {

        //edit mob drops was giving me problems; this was an easier way to prevent unwanted drops

        if (event.world.isRemote) return;
        if (!(event.entity instanceof EntityItem)) return;

        EntityItem entityItem = (EntityItem) event.entity;
        ItemStack stack = entityItem.getEntityItem();
        if (stack == null) return;

        Item trigger = stack.getItem();

        if (trigger == Items.diamond && WorldProgressionData.get(event.world).getLevel() < 3) {
            entityItem.setDead();
        }

        if (trigger == Items.diamond_pickaxe && WorldProgressionData.get(event.world).getLevel() < 3) {
            entityItem.setDead();
        }

        if (trigger == Items.iron_ingot && WorldProgressionData.get(event.world).getLevel() < 1) {
            entityItem.setDead();
        }

        if (trigger == Items.iron_pickaxe && WorldProgressionData.get(event.world).getLevel() < 1) {
            entityItem.setDead();
        }
    }
}
