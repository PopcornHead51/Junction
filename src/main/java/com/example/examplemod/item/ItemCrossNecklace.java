package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.List;

public class ItemCrossNecklace extends Item implements IBaubleExpanded {

    public ItemCrossNecklace() {
        this.setUnlocalizedName("crossNecklace");
        this.setTextureName("examplemod:amulet_cross");
        this.setMaxStackSize(1);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(this, "crossNecklace");
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) { return null; }

    @Override
    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[]{BaubleExpandedSlots.amuletType};
    }

    @Override public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {}
    @Override public void onEquipped(ItemStack itemstack, EntityLivingBase entity) {}
    @Override public void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {}
    @Override public boolean canEquip(ItemStack itemstack, EntityLivingBase entity) { return true; }
    @Override public boolean canUnequip(ItemStack itemstack, EntityLivingBase entity) { return true; }

    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;

        if (!event.source.isProjectile() && !event.source.isExplosion()
                && !event.source.isDamageAbsolute() && !event.source.isUnblockable()) {
            if (!hasCrossNecklace(player)) return;
            player.hurtResistantTime = Math.max(player.hurtResistantTime, 36);
        }
    }

    private boolean hasCrossNecklace(EntityPlayer player) {
        for (int i = 0; i < 4; i++) {
            ItemStack stack = baubles.api.BaublesApi.getBaubles(player).getStackInSlot(i);
            if (stack != null && stack.getItem() instanceof ItemCrossNecklace) return true;
        }
        return false;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("item.crossNecklace.desc.0"));
    }

    // Rendering is handled by BaubleRenderHandler using ModelCrossNecklace.
    // No renderBauble method needed here.
}