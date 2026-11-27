package com.example.examplemod.item;

import baubles.api.expanded.IBaubleExpanded;
import baubles.api.BaubleType;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class ItemFlightWings extends Item implements IBaubleExpanded {

    public final int maxFlightDuration;
    private final double verticalAcceleration;
    private final double maxUpwardSpeed;
    private final double horizontalAcceleration;
    private final double maxHorizontalSpeed;

    public ItemFlightWings(int maxFlightDuration, double verticalAcceleration, double maxUpwardSpeed,
                           double horizontalAcceleration, double maxHorizontalSpeed) {
        this.maxFlightDuration = maxFlightDuration;
        this.verticalAcceleration = verticalAcceleration;
        this.maxUpwardSpeed = maxUpwardSpeed;
        this.horizontalAcceleration = horizontalAcceleration;
        this.maxHorizontalSpeed = maxHorizontalSpeed;
        this.maxStackSize = 1;
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return null;
    }

    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[]{"wings"};
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;
        World world = player.worldObj;

        player.fallDistance = 0.0F;

        if (player.onGround) {
            resetFlightTime(player);
        }

        if (world.isRemote && Minecraft.getMinecraft().currentScreen == null) {
            if (Keyboard.isKeyDown(Minecraft.getMinecraft().gameSettings.keyBindJump.getKeyCode())) {
                if (getFlightTime(player) < maxFlightDuration) {
                    accelerateVertically(player);
                    if (!player.onGround) {
                        incrementFlightTime(player);
                        if ((getFlightTime(player) % 12 == 0) || getFlightTime(player) == 1) {
                            player.worldObj.playSound(player.posX, player.posY, player.posZ,
                                    "mob.enderdragon.wings", 0.7F, 1.2F, false);
                        }
                    }
                } else {
                    if (!player.onGround && player.motionY < 0) {
                        player.motionY *= 0.8;
                    }
                }
            }

            if (!player.onGround && getFlightTime(player) < maxFlightDuration) {
                double xDir = 0.0, zDir = 0.0;

                if (Keyboard.isKeyDown(Keyboard.KEY_W)) { xDir -= Math.sin(Math.toRadians(player.rotationYaw)); zDir += Math.cos(Math.toRadians(player.rotationYaw)); }
                if (Keyboard.isKeyDown(Keyboard.KEY_S)) { xDir += Math.sin(Math.toRadians(player.rotationYaw)); zDir -= Math.cos(Math.toRadians(player.rotationYaw)); }
                if (Keyboard.isKeyDown(Keyboard.KEY_A)) { xDir -= Math.sin(Math.toRadians(player.rotationYaw - 90)); zDir += Math.cos(Math.toRadians(player.rotationYaw - 90)); }
                if (Keyboard.isKeyDown(Keyboard.KEY_D)) { xDir -= Math.sin(Math.toRadians(player.rotationYaw + 90)); zDir += Math.cos(Math.toRadians(player.rotationYaw + 90)); }

                if (xDir != 0.0 || zDir != 0.0) {
                    double magnitude = Math.sqrt(xDir * xDir + zDir * zDir);
                    if (magnitude > 0) { xDir /= magnitude; zDir /= magnitude; }
                    player.motionX += xDir * horizontalAcceleration;
                    player.motionZ += zDir * horizontalAcceleration;
                    double horizontalSpeed = Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ);
                    if (horizontalSpeed > maxHorizontalSpeed) {
                        double scale = maxHorizontalSpeed / horizontalSpeed;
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

    private void accelerateVertically(EntityPlayer player) {
        double newMotionY = player.motionY + verticalAcceleration;
        if (newMotionY > maxUpwardSpeed) newMotionY = maxUpwardSpeed;
        player.motionY = newMotionY;
    }

    public int getFlightTime(EntityPlayer player) {
        NBTTagCompound tag = player.getEntityData();
        return tag.hasKey("flightTime") ? tag.getInteger("flightTime") : 0;
    }

    private void incrementFlightTime(EntityPlayer player) {
        NBTTagCompound tag = player.getEntityData();
        tag.setInteger("flightTime", tag.getInteger("flightTime") + 1);
    }

    private void resetFlightTime(EntityPlayer player) {
        player.getEntityData().setInteger("flightTime", 0);
    }

    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("Allows the Wearer to Fly");
        super.addInformation(stack, player, tooltip, false);
    }

    // Rendering is handled entirely by BaubleRenderHandler + ModelWings.
    // ModelWings wraps ModelAetherWings inside a ModelBiped so the wings
    // correctly inherit the player's body pose.  No renderBauble method
    // is needed here.
}