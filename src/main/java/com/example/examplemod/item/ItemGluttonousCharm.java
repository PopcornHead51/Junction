//package com.example.examplemod.item;
//
//import baubles.api.IBauble;
//import baubles.api.BaubleType;
//import com.example.examplemod.packed.ExampleMod;
//import net.minecraft.entity.EntityLivingBase;
//import net.minecraft.item.Item;
//import net.minecraft.item.ItemStack;
//
//public class ItemGluttonousCharm extends Item implements IBauble {
//
//    public ItemGluttonousCharm() {
//        this.setUnlocalizedName("gluttonousCharm");
//        this.setTextureName("yourmodid:gluttonous_charm"); // update with your mod id and texture path
//        this.setCreativeTab(ExampleMod.tabExampleMod);
//        this.setMaxStackSize(1);
//        // Optionally, assign to your creative tab:
//        // this.setCreativeTab(CreativeTabs.tabMisc);
//    }
//
//    @Override
//    public BaubleType getBaubleType(ItemStack itemstack) {
//        return BaubleType.BELT;
//    }
//
//    @Override
//    public void onWornTick(ItemStack itemStack, EntityLivingBase entityLivingBase) {
//
//    }
//
//    @Override
//    public void onEquipped(ItemStack itemStack, EntityLivingBase entityLivingBase) {
//
//    }
//
//    @Override
//    public void onUnequipped(ItemStack itemStack, EntityLivingBase entityLivingBase) {
//
//    }
//
//    @Override
//    public boolean canEquip(ItemStack itemStack, EntityLivingBase entityLivingBase) {
//        return true;
//    }
//
//    @Override
//    public boolean canUnequip(ItemStack itemStack, EntityLivingBase entityLivingBase) {
//        return true;
//    }
//
//    // Optionally override other IBauble methods (onEquipped, onUnequipped, etc.)
//}
