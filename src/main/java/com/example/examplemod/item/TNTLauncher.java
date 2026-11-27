package com.example.examplemod.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

public class TNTLauncher extends Item {

    @Override
    public boolean isFull3D() {
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            // Look for TNT in the player's inventory
            Item tntItem = Item.getItemFromBlock(Blocks.tnt);
            int slotWithTNT = -1;
            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                ItemStack invStack = player.inventory.getStackInSlot(i);
                if (invStack != null && invStack.getItem() == tntItem) {
                    slotWithTNT = i;
                    break;
                }
            }
            // If TNT is not found, exit without doing anything
            if (slotWithTNT == -1) {
                return itemStack;
            }

            // Look for gunpowder in the player's inventory
            Item gunpowderItem = Items.gunpowder;
            int slotWithGunpowder = -1;
            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                ItemStack invStack = player.inventory.getStackInSlot(i);
                if (invStack != null && invStack.getItem() == gunpowderItem) {
                    slotWithGunpowder = i;
                    break;
                }
            }
            // If gunpowder is not found, exit without doing anything
            if (slotWithGunpowder == -1) {
                return itemStack;
            }

            // Remove one TNT and one gunpowder from the inventory
            player.inventory.decrStackSize(slotWithTNT, 1);
            player.inventory.decrStackSize(slotWithGunpowder, 1);
            player.inventory.markDirty();
            player.inventoryContainer.detectAndSendChanges();

            // Spawn the TNT entity at the player's eye level
            double posX = player.posX;
            double posY = player.posY + player.getEyeHeight();
            double posZ = player.posZ;
            EntityTNTPrimed tnt = new EntityTNTPrimed(world, posX, posY, posZ, player);
            tnt.fuse = 20;
            Vec3 lookVec = player.getLook(1.0F);
            tnt.motionX = lookVec.xCoord * 2;
            tnt.motionY = lookVec.yCoord * 2;
            tnt.motionZ = lookVec.zCoord * 2;
            world.spawnEntityInWorld(tnt);

            world.playSoundEffect(posX, posY, posZ, "random.explode", 4.0F, 1.0F);

            // Push the player backwards using addVelocity
            double pushFactor = 1.3;  // Adjust knockback strength as needed
            player.addVelocity(-lookVec.xCoord * pushFactor, -lookVec.yCoord * pushFactor, -lookVec.zCoord * pushFactor);
            player.velocityChanged = true;

            // Push nearby entities away from the launch point
            double pushRadius = 5.0D;     // Radius around the launch position
            double pushStrength = 1.0D;   // Force applied to each entity
            AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                    posX - pushRadius, posY - pushRadius, posZ - pushRadius,
                    posX + pushRadius, posY + pushRadius, posZ + pushRadius);
            List<Entity> nearbyEntities = world.getEntitiesWithinAABB(Entity.class, aabb);
            for (Entity entity : nearbyEntities) {
                // Skip the player and the spawned TNT
                if (entity == player || entity == tnt) {
                    continue;
                }
                // Calculate the vector from the launch point to the entity
                double dx = entity.posX - posX;
                double dy = entity.posY - posY;
                double dz = entity.posZ - posZ;
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distance > 0.0D) {
                    double factor = pushStrength / distance;
                    entity.motionX += dx * factor;
                    entity.motionY += dy * factor;
                    entity.motionZ += dz * factor;
                    entity.velocityChanged = true;
                }
            }
        } else {
            // Client side: spawn more smoke particles with a greater spread
            Vec3 lookVec = player.getLook(1.0F);
            double startX = player.posX;
            double startY = player.posY + player.getEyeHeight();
            double startZ = player.posZ;
            // Spawn 40 particles with increased spread
            for (int i = 0; i < 40; i++) {
                double offset = i * 0.1;
                double particleX = startX + lookVec.xCoord * offset + (world.rand.nextGaussian() * 0.1);
                double particleY = startY + lookVec.yCoord * offset + (world.rand.nextGaussian() * 0.1);
                double particleZ = startZ + lookVec.zCoord * offset + (world.rand.nextGaussian() * 0.1);
                double velX = world.rand.nextGaussian() * 0.1;
                double velY = world.rand.nextGaussian() * 0.1;
                double velZ = world.rand.nextGaussian() * 0.1;
                world.spawnParticle("largesmoke", particleX, particleY, particleZ, velX, velY, velZ);
            }
        }
        return itemStack;
    }
}
