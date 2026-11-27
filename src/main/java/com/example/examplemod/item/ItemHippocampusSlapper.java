package com.example.examplemod.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.world.World;

public class ItemHippocampusSlapper extends Item {

    public ItemHippocampusSlapper() {
        this.setUnlocalizedName("hippocampus_slapper");
        this.setTextureName("examplemod:hippocampus_slapper"); // Replace with actual texture path
        this.maxStackSize = 1;
        this.setMaxDamage(64); // Optional: durability
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (!target.worldObj.isRemote) {
            target.attackEntityFrom(DamageSource.causeMobDamage(attacker), 2.0F); // 2 damage

            target.addPotionEffect(new PotionEffect(Potion.confusion.id, 100, 1)); // Nausea II, 5s (20 ticks = 1 sec)
            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 1)); // Slowness II, 5s
        }

        stack.damageItem(1, attacker);
        return true;
    }
}
