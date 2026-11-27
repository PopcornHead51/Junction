package com.example.examplemod.event;

import baubles.api.BaublesApi;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.example.examplemod.item.ItemFlamePendant;

public class FlamePendantHandler {

    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (event.source.getEntity() instanceof net.minecraft.entity.EntityLivingBase) {
            ItemStack bauble = BaublesApi.getBaubles(player).getStackInSlot(0); // AMULET slot

            if (bauble != null && bauble.getItem() instanceof ItemFlamePendant) {
                net.minecraft.entity.EntityLivingBase attacker = (net.minecraft.entity.EntityLivingBase) event.source.getEntity();
                if (!attacker.isImmuneToFire() && player.getRNG().nextFloat() < 0.25F) {
                    attacker.setFire(4);
                }
            }
        }
    }
}
