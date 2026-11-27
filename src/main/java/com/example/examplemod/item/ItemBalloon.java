package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class ItemBalloon extends Item implements IBaubleExpanded {

    public ItemBalloon() {
        this.setUnlocalizedName("balloon");
        this.setTextureName("examplemod:trinket_balloon");
        this.setMaxStackSize(1);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(this, "balloon");
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return null;
    }

    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[]{
                BaubleExpandedSlots.charmType
        };
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
        if (player.isAirBorne) {
            player.motionY = player.motionY + 0.03F;
        } else if (Keyboard.isKeyDown(Minecraft.getMinecraft().gameSettings.keyBindJump.getKeyCode())) {
            player.fallDistance -= 5F;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("§7Grants increased jump height.");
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
}
