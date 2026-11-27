package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.input.Keyboard;

public class ItemPanicNecklace extends Item implements IBaubleExpanded {

    private static final int BOOST_DURATION = 60;

    public ItemPanicNecklace() {
        this.setUnlocalizedName("panicNecklace");
        this.setTextureName("examplemod:panic_necklace");
        this.setMaxStackSize(1);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(this, "panicNecklace");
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
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;

        NBTTagCompound tag = player.getEntityData();
        int boostTicks = tag.getInteger("panicBoostTime");

        if (player.hurtResistantTime == 20) {
            tag.setInteger("panicBoostTime", BOOST_DURATION);
        }

        if (boostTicks > 0) {
            tag.setInteger("panicBoostTime", boostTicks - 1);

            boolean isGuiOpen = Minecraft.getMinecraft().currentScreen != null;
            if (!isGuiOpen) {
                double xDir = 0.0, zDir = 0.0;
                float yaw = player.rotationYaw;

                if (Keyboard.isKeyDown(Keyboard.KEY_W)) { xDir -= Math.sin(Math.toRadians(yaw)); zDir += Math.cos(Math.toRadians(yaw)); }
                if (Keyboard.isKeyDown(Keyboard.KEY_S)) { xDir += Math.sin(Math.toRadians(yaw)); zDir -= Math.cos(Math.toRadians(yaw)); }
                if (Keyboard.isKeyDown(Keyboard.KEY_A)) { xDir -= Math.sin(Math.toRadians(yaw - 90)); zDir += Math.cos(Math.toRadians(yaw - 90)); }
                if (Keyboard.isKeyDown(Keyboard.KEY_D)) { xDir -= Math.sin(Math.toRadians(yaw + 90)); zDir += Math.cos(Math.toRadians(yaw + 90)); }

                double magnitude = Math.sqrt(xDir * xDir + zDir * zDir);
                if (magnitude > 0) {
                    xDir /= magnitude;
                    zDir /= magnitude;
                    double speed = player.isSprinting() ? 0.3D : 0.15D;
                    player.motionX += xDir * speed;
                    player.motionZ += zDir * speed;
                    double horSpeed = Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ);
                    double maxSpeed = player.isSprinting() ? 0.5D : 0.35D;
                    if (horSpeed > maxSpeed) {
                        double scale = maxSpeed / horSpeed;
                        player.motionX *= scale;
                        player.motionZ *= scale;
                    }
                }
            }
        }
    }

    @Override public void onEquipped(ItemStack itemstack, EntityLivingBase entity) {}
    @Override public void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {}
    @Override public boolean canEquip(ItemStack itemstack, EntityLivingBase entity) { return true; }
    @Override public boolean canUnequip(ItemStack itemstack, EntityLivingBase entity) { return true; }

    // Rendering is handled by BaubleRenderHandler using ModelPanicNecklace directly.
    // No renderBauble method needed here.
}