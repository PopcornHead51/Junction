package com.example.examplemod.item;

import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.item.ItemSnowball ;

public class FireThing extends Item {
    float f = 0.4F;

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            // Get the normalized look vector
            Vec3 look = player.getLookVec();
            double speed = 1.5D;  // adjust speed as needed

            // Determine a starting position a few blocks in front of the player's eyes
            double startX = player.posX + look.xCoord * 2.0;
            double startY = player.posY + player.getEyeHeight() + look.yCoord * 2.0;
            double startZ = player.posZ + look.zCoord * 2.0;

            // Create the fireball with dummy acceleration values
            EntitySmallFireball fireball = new EntitySmallFireball(world, player, 0, 0, 0);
            fireball.setPosition(startX, startY, startZ);

            // Now force the fireball to follow the player's look exactly:
            fireball.accelerationX = look.xCoord * speed * 0.3;
            fireball.accelerationY = look.yCoord * speed * 0.3;
            fireball.accelerationZ = look.zCoord * speed * 0.3;

            // Also set its motion explicitly to ensure no randomness
            fireball.motionX = look.xCoord * speed;
            fireball.motionY = look.yCoord * speed;
            fireball.motionZ = look.zCoord * speed;

            world.spawnEntityInWorld(fireball);
        }

        // Damage the item (if desired)
        itemStack.damageItem(1, player);
        return itemStack;
    }
}


