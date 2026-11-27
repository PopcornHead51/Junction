package com.example.examplemod.movement;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class PlayerMovementHandler {

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;

        // Run on client side only (for key input)
        if (!player.worldObj.isRemote) {
            return;
        }

        // Determine if the player is fully submerged: check block at feet and at eye level.
        int blockX = MathHelper.floor_double(player.posX);
        int blockY = MathHelper.floor_double(player.posY);
        int blockZ = MathHelper.floor_double(player.posZ);
        boolean feetInWater = player.worldObj.getBlock(blockX, blockY, blockZ).getMaterial() == Material.water;
        int headY = MathHelper.floor_double(player.posY + player.getEyeHeight());
        boolean headInWater = player.worldObj.getBlock(blockX, headY, blockZ).getMaterial() == Material.water;

        // Use LWJGL's Keyboard to check if the forward key ('W') is pressed.
        int forwardKeyCode = Minecraft.getMinecraft().gameSettings.keyBindForward.getKeyCode();
        boolean forwardPressed = org.lwjgl.input.Keyboard.isKeyDown(forwardKeyCode);

        // Check if the player is sprinting.
        boolean sprinting = player.isSprinting();

        // Define sprint-swimming as fully submerged, pressing 'W', and sprinting.
        boolean sprintSwimming = feetInWater && headInWater && forwardPressed && sprinting;

        // If sprint-swimming, disable vanilla collision and apply custom collision prevention.
        if (sprintSwimming) {
            // Disable vanilla collision.
            player.noClip = true;

            // Calculate desired movement vector based on camera angles.
            float pitch = player.rotationPitch;
            float yaw = player.rotationYaw;
            double speed = 0.4; // Increased speed for sprint-swimming

            double xDir = -Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch));
            double yDir = -Math.sin(Math.toRadians(pitch));
            double zDir = Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch));

            // Determine the next position if we applied this motion.
            double nextMotionX = xDir * speed;
            double nextMotionY = yDir * speed;
            double nextMotionZ = zDir * speed;

            // Create a bounding box representing where the player would be after moving.
            AxisAlignedBB nextBB = player.boundingBox.offset(nextMotionX, nextMotionY, nextMotionZ);

            // Check for collisions with blocks along the new bounding box.
            List collidingBoxes = player.worldObj.getCollidingBoundingBoxes(player, nextBB);
            if (collidingBoxes.isEmpty()) {
                // No collisions: apply the motion.
                player.motionX = nextMotionX;
                player.motionY = nextMotionY;
                player.motionZ = nextMotionZ;
            } else {
                // Collision detected: cancel or adjust movement.
                // Here we simply cancel movement to prevent entering blocks.
                player.motionX = 0;
                player.motionY = 0;
                player.motionZ = 0;
            }
        } else {
            // Not sprint-swimming: restore vanilla collision.
            player.noClip = false;
        }
    }
}
