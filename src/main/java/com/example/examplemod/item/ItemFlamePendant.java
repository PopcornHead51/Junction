package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.example.examplemod.Rendering.Item.ModelAmulet;
import com.example.examplemod.Rendering.Item.ModelPanicNecklace;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Random;

public class ItemFlamePendant extends Item implements IBaubleExpanded {

    private static final float FIRE_CHANCE = 0.25F; // 25% chance
    private static final int FIRE_DURATION = 4;     // seconds
    @SideOnly(Side.CLIENT)
    private static final ResourceLocation TEXTURE = new ResourceLocation("examplemod:textures/models/armor/flame_pendant.png");
    @SideOnly(Side.CLIENT)
    private static final ModelAmulet MODEL = new ModelAmulet();

    public ItemFlamePendant() {
        this.setMaxStackSize(1);
        this.setUnlocalizedName("flamePendant");
        this.setTextureName("examplemod:flame_pendant");
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return null;
    }

    @Override
    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[]{BaubleExpandedSlots.amuletType};
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
        // No per-tick logic needed
    }

    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase player) {
    }

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
        return true;
    }


    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("§6Has a chance to light attackers on fire.");
    }


}
