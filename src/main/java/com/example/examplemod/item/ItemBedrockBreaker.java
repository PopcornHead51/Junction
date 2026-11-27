package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

import java.util.List;

public class ItemBedrockBreaker extends ItemPickaxe {
    public ItemBedrockBreaker() {
        super(ExampleMod.BEDROCK_BREAKER);
        this.setTextureName("examplemod:bedrockBreaker");
        this.setUnlocalizedName("bedrockBreaker");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean hmmm) {


        list.add("Capable of mining crumbling bedrock!");


        super.addInformation(stack, player, list, hmmm);

    }
}
