package com.example.examplemod.dimension;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class DimItem extends Item {

    @Override
    public ItemStack onItemRightClick(ItemStack p_77659_1_, World p_77659_2_, EntityPlayer p_77659_3_) {

        System.out.println(p_77659_3_.dimension);

        return p_77659_1_;
    }


}
