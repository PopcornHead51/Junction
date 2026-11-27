package com.example.examplemod.item;

import com.chocolate.chocolateQuest.items.ItemStaffBase;
import com.chocolate.chocolateQuest.magic.Elements;
import com.chocolate.chocolateQuest.magic.SpellMeteor;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class TestWand extends ItemStaffBase {

    public TestWand() {
        this.setMaxStackSize(1);
        this.setUnlocalizedName("testWand");
        this.setTextureName("minecraft:stick"); // Adjust your modid and texture path accordingly.
        this.setCreativeTab(ExampleMod.tabExampleMod);

    }


    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {

        SpellMeteor spellMeteor = new SpellMeteor();
        spellMeteor.onShoot(entityPlayer, Elements.fire,itemStack,3);


        return super.onItemRightClick(itemStack,world,entityPlayer);

    }


}
