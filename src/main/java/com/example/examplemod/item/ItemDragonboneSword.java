package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import java.util.List;

public class ItemDragonboneSword extends ItemSword {
    public ItemDragonboneSword(ToolMaterial mat) {
        super(mat);
        setUnlocalizedName("dragonbone_sword");
        setTextureName("examplemod:dragon_sword");
        setCreativeTab(ExampleMod.tabExampleMod);
    }
    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack s, EntityPlayer p, List l, boolean b) {
        l.add("Forged from a dragon's bones");
    }
    @Override public boolean getIsRepairable(ItemStack t, ItemStack r) {
        return r.getItem() == ExampleMod.dragonBone;
    }
}
