package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import java.util.List;

/** Dragon bone sword imbued with fire dragon blood — sets targets on fire. */
public class ItemDragonboneFireSword extends ItemSword {
    public ItemDragonboneFireSword(ToolMaterial mat) {
        super(mat);
        setUnlocalizedName("dragonbone_sword_fire");
        setTextureName("examplemod:dragon_sword_fire");
        setCreativeTab(ExampleMod.tabExampleMod);
    }
    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        target.setFire(5);
        return super.hitEntity(stack, target, attacker);
    }
    @Override public boolean hasEffect(ItemStack stack) { return true; }
    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack s, EntityPlayer p, List l, boolean b) {
        l.add("Imbued with fire dragon blood");
        l.add("Sets enemies ablaze");
    }
    @Override public boolean getIsRepairable(ItemStack t, ItemStack r) {
        return r.getItem() == ExampleMod.dragonBone;
    }
}
