package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import baubles.common.BaublesExpanded;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.List;

public class CyclopsEye extends Item implements IBaubleExpanded {

    public CyclopsEye(){
        this.setUnlocalizedName("baubleWeakness");
        this.setTextureName("modid:bauble_weakness"); // Replace modid with your mod's id.
        this.maxStackSize = 1;
        this.setMaxDamage(500);
    }



    @Override
    public String[] getBaubleTypes(ItemStack itemStack) {
        return new String[] {BaubleExpandedSlots.charmType};
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemStack) {
        return null;
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
        World world = player.worldObj;
        // Only perform logic server-side.
        if (!world.isRemote) {
            double range = 15.0D;
            // Create an AABB around the wearer. (1.7.10 uses AxisAlignedBB.getBoundingBox)
            AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                    player.posX - range, player.posY - range, player.posZ - range,
                    player.posX + range, player.posY + range, player.posZ + range
            );
            // Get all living entities in range.
            List<EntityLiving> entities = world.getEntitiesWithinAABB(EntityLiving.class, aabb);
            boolean inflicted = false;
            for (EntityLiving entity : entities) {
                // Don't affect self, and only apply if the entity isn’t on the same team.
                // Also, only affect mobs that are hostile (either targeting the wearer or an instance of IMob).
                if (!entity.equals(player) && !entity.isOnSameTeam(player)
                        && (entity.getAttackTarget() == player || entity instanceof IMob)) {
                    // Apply weakness for a short duration (10 ticks) with an amplifier of 1.
                    entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 10, 1));
                    inflicted = true;
                }
            }
            // Optional: apply wear to the item based on usage
            if (inflicted) {
                NBTTagCompound tag = itemstack.hasTagCompound() ? itemstack.getTagCompound() : new NBTTagCompound();
                int hurtingTicks = tag.getInteger("HurtingTicks");
                hurtingTicks++;
                tag.setInteger("HurtingTicks", hurtingTicks);
                if (hurtingTicks > 120) {
                    itemstack.damageItem(1, player);
                    tag.setInteger("HurtingTicks", 0);
                }
                if (!itemstack.hasTagCompound()) {
                    itemstack.setTagCompound(tag);
                }
            }
        }
    }


    @Override
    public void onEquipped(ItemStack itemStack, EntityLivingBase entityLivingBase) {

    }

    @Override
    public void onUnequipped(ItemStack itemStack, EntityLivingBase entityLivingBase) {

    }

    @Override
    public boolean canEquip(ItemStack itemStack, EntityLivingBase entityLivingBase) {
        return true;
    }


    @Override
    public boolean canUnequip(ItemStack itemStack, EntityLivingBase entityLivingBase) {
        return true;
    }

    @Override
    public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean advanced) {
        list.add("Grants weakness to enemy mobs within 15 blocks");
    }
}
