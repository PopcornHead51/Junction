package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import java.util.List;

/**
 * Dragon armor item placed in the dragon's inventory GUI.
 * type: 0=iron, 1=gold, 2=diamond  (maps to armor ordinal type+1)
 * Each of the 4 slots (head/neck/body/tail) is a separate registered item.
 */
public class ItemDragonArmor extends Item {

    /** 0=iron, 1=gold, 2=diamond */
    public final int type;

    public ItemDragonArmor(String name, int type) {
        super();
        this.type = type;
        setUnlocalizedName(name);
        setTextureName("examplemod:" + name);
        setCreativeTab(ExampleMod.tabExampleMod);
        setMaxStackSize(1);
        setMaxDamage(0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        switch (type) {
            case 0: list.add("Iron Dragon Armor"); break;
            case 1: list.add("Gold Dragon Armor"); break;
            case 2: list.add("Diamond Dragon Armor"); break;
        }
    }
}