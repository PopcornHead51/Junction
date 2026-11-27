package com.example.examplemod.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

import java.util.List;

public class GoblinMace extends ItemSword {


    public GoblinMace(ToolMaterial p_i45356_1_) {
        super(p_i45356_1_);

    }


    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean hmmm) {


        list.add("Damages armor more quickly; independent of armor strength.");


        super.addInformation(stack, player, list, hmmm);

    }

    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair)
    {
        return repair.getItem() == Items.iron_ingot;
    }



    @Override
    public boolean hitEntity(ItemStack p_77644_1_, EntityLivingBase ballz, EntityLivingBase p_77644_3_) {
        p_77644_1_.damageItem(1, p_77644_3_);

        boolean chosen = false ;

        while (!chosen) {

            int x = (int)(Math.random() * 4 + 1) ;

            if ((ballz.getEquipmentInSlot(1) == null) && (ballz.getEquipmentInSlot(2) == null) && (ballz.getEquipmentInSlot(3) == null) && (ballz.getEquipmentInSlot(4) == null)) {

                chosen = true ;

                break;

            }

            if (ballz.getEquipmentInSlot(x) != null) {

                ItemStack item = ballz.getEquipmentInSlot(x) ;

                item.setItemDamage((int)(item.getItemDamage() + (item.getMaxDamage() * 0.1)));

                if (item.getItemDamage() < item.getMaxDamage()) {

                    ballz.setCurrentItemOrArmor(x, item);


                }

                else {

                    ballz.setCurrentItemOrArmor(x, null);
                    ballz.playSound("random.break", 1, 1);

                }


                chosen = true ;

            }

        }

        return true;
    }




}
