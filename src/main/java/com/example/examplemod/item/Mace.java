package com.example.examplemod.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.DamageSource;

import java.util.List;

public class Mace extends ItemSword {
    public Mace(ToolMaterial p_i45356_1_) {
        super(p_i45356_1_);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean hmmm) {


        list.add("The larger the fall, the harder the hit...");


        super.addInformation(stack, player, list, hmmm);

    }

    @Override
    public boolean hitEntity(ItemStack p_77644_1_, EntityLivingBase p_77644_2_, EntityLivingBase p_77644_3_) {

        if (p_77644_3_.fallDistance > 2) {

            p_77644_2_.attackEntityFrom(DamageSource.generic, p_77644_3_.fallDistance * 5);

            p_77644_3_.worldObj.createExplosion(p_77644_2_, p_77644_2_.posX, p_77644_2_.posY, p_77644_2_.posZ, 2, false) ;

        }

        super.hitEntity(p_77644_1_, p_77644_2_, p_77644_3_) ;

        return super.hitEntity(p_77644_1_, p_77644_2_, p_77644_3_) ;
    }


}
