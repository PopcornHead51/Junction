package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

public class ItemDeathWormChitin extends Item implements ICustomRendered {

    public ItemDeathWormChitin() {
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName("deathworm_chitin");
        this.setTextureName("");
    }

    @Override
    public Item setTextureName(String p_111206_1_) {
        ItemStack stack = new ItemStack(this);
        int meta = stack.getItemDamage();
        switch (meta) {
            case 2: {this.iconString = "examplemod:deathworm_chitin_red"; break;}
            case 1: {this.iconString = "examplemod:deathworm_chitin_white"; break;}
            default: {this.iconString = "examplemod:deathworm_chitin_yellow"; break;}

        }
        return this;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = stack.getItemDamage();
        return meta == 2 ? "item.deathworm_chitin_red"
                : meta == 1 ? "item.deathworm_chitin_white"
                : "item.deathworm_chitin_yellow";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
        list.add(new ItemStack(item, 1, 2));
    }
}
