package com.example.examplemod.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

import java.util.List;

public class StopSign extends ItemSword {
    public StopSign(ToolMaterial p_i45356_1_) {
        super(p_i45356_1_);
    }


    @Override
    public boolean hitEntity(ItemStack p_77644_1_, EntityLivingBase p_77644_2_, EntityLivingBase p_77644_3_) {
        p_77644_1_.damageItem(1, p_77644_3_);

        double x = p_77644_2_.posX - p_77644_3_.posX ;
        double y = p_77644_2_.posY - p_77644_3_.posY ;
        double z = p_77644_2_.posZ - p_77644_3_.posZ ;
        double sum = (Math.sqrt(x*x+y*y+z*z)) ;

        p_77644_2_.worldObj.playSoundAtEntity(p_77644_3_, "examplemod:sign.hitsound", 1.0F, 1.0F);

        p_77644_2_.addVelocity((x*3)/sum + p_77644_3_.motionX,(y*3)/sum + p_77644_3_.motionY,(z*3)/sum + p_77644_3_.motionZ);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean hmmm) {


        list.add("Hits enemies very far.");

        list.add("The faster the player, the harder the hit.");


        super.addInformation(stack, player, list, hmmm);

    }


}
