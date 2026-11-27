package com.example.examplemod.event;

import baubles.api.BaublesApi;
import com.example.examplemod.item.ItemThornPendant;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class ThornPendantHandler {

    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (event.source.getEntity() instanceof net.minecraft.entity.EntityLivingBase) {
            ItemStack amulet = BaublesApi.getBaubles(player).getStackInSlot(0); // Amulet slot
            if (amulet != null && amulet.getItem() instanceof ItemThornPendant) {
                if (player.getRNG().nextFloat() < 0.25F) {
                    net.minecraft.entity.EntityLivingBase attacker = (net.minecraft.entity.EntityLivingBase) event.source.getEntity();
                    attacker.attackEntityFrom(event.source, 2.0F); // 1 heart of reflected damage
                }
            }
        }
    }
}
