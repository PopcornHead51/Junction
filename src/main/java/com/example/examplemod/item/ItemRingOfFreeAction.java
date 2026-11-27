//package com.example.examplemod.item;
//
//import baubles.api.BaubleType;
//import baubles.api.IBauble;
//import baubles.api.expanded.BaubleExpandedSlots;
//import baubles.api.expanded.IBaubleExpanded;
//import com.example.examplemod.packed.ExampleMod;
//import cpw.mods.fml.relauncher.Side;
//import cpw.mods.fml.relauncher.SideOnly;
//import net.minecraft.client.renderer.texture.IIconRegister;
//import net.minecraft.entity.EntityLivingBase;
//import net.minecraft.entity.SharedMonsterAttributes;
//import net.minecraft.entity.ai.attributes.AttributeModifier;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.item.Item;
//import net.minecraft.item.ItemStack;
//import net.minecraft.potion.Potion;
//import net.minecraft.potion.PotionEffect;
//import net.minecraft.util.AxisAlignedBB;
//
//import java.util.Iterator;
//import java.util.List;
//import java.util.UUID;
//
//public class ItemRingOfFreeAction extends Item implements IBaubleExpanded {
//
//    public ItemRingOfFreeAction() {
//        this.setUnlocalizedName("ringFreeAction");
//        this.setTextureName("examplemod:ring_free_action");
//        this.setMaxStackSize(1);
//        this.setCreativeTab(ExampleMod.tabExampleMod);
//    }
//
//    @Override
//    public BaubleType getBaubleType(ItemStack itemstack) {
//        return null;
//    }
//
//    /**
//     * Tells Baubles Expanded to place this item in a slot named "amulet" (adjust if needed).
//     */
//    public String[] getBaubleTypes(ItemStack itemstack) {
//        return new String[] {BaubleExpandedSlots.ringType};
//    }
//
//    @Override
//    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
//        if (!(player instanceof EntityPlayer)) return;
//
//        // Remove slowness
//        if (player.isPotionActive(Potion.moveSlowdown)) {
//            player.removePotionEffect(Potion.moveSlowdown.id);
//        }
//
//        // Cancel cobweb slowdown
//        if (player.isInsideOfMaterial(net.minecraft.block.material.Material.web)) {
//            player.motionX *= 4.0D;
//            player.motionY *= 20.0D;
//            player.motionZ *= 4.0D;
//        }
//    }
//
//    @Override
//    public void onEquipped(ItemStack itemstack, EntityLivingBase player) {}
//
//    @Override
//    public void onUnequipped(ItemStack itemstack, EntityLivingBase player) {}
//
//    @Override
//    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
//        return true;
//    }
//
//    @Override
//    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
//        return true;
//    }
//
//    @Override
//    @SideOnly(Side.CLIENT)
//    public void registerIcons(IIconRegister register) {
//        this.itemIcon = register.registerIcon("examplemod:ring_free_action");
//    }
//
//    @Override
//    @SideOnly(Side.CLIENT)
//    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
//        list.add("§7Grants immunity to slowness");
//        list.add("§7Allows normal movement through cobwebs");
//    }
//}
