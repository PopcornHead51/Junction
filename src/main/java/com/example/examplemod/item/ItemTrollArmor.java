package com.example.examplemod.item;


import com.example.examplemod.enums.EnumTroll;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import java.util.List;

public class ItemTrollArmor extends ItemArmor {

    public EnumTroll troll;

    public ItemTrollArmor(EnumTroll troll, ArmorMaterial material, int renderIndex, int armorType) {
        super(material, renderIndex, armorType);
        this.troll = troll;
        String name = troll.name().toLowerCase() + "_troll_leather_" + getArmorPart(armorType);
        this.setUnlocalizedName(name);
        this.setTextureName("iceandfire" + ":" + name);
        this.setCreativeTab(ExampleMod.tabExampleMod);

        GameRegistry.registerItem(this, name);
    }

    @Override
    public ArmorMaterial getArmorMaterial() {
        return troll.material;
    }

    private String getArmorPart(int armorType) {
        switch (armorType) {
            case 0:
                return "helmet";
            case 1:
                return "chestplate";
            case 2:
                return "leggings";
            case 3:
                return "boots";
            default:
                return "";
        }
    }

    @SideOnly(Side.CLIENT)
//    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int slot) {
//        return (ModelBiped) ExampleMod.proxy.getArmorModel(slot == 2 ? 7 : 6);
//    }

    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armourSlot) {
        ModelBiped model = (ModelBiped) ExampleMod.proxy.getArmorModel(armourSlot == 2 ? 7 : 6);
         {
            if (model != null) {
                model.bipedHead.showModel = armourSlot == 0;
                model.bipedHeadwear.showModel = armourSlot == 0;
                model.bipedBody.showModel = armourSlot == 1 ;
                model.bipedRightArm.showModel = armourSlot == 1;
                model.bipedLeftArm.showModel = armourSlot == 1;
                model.bipedRightLeg.showModel = armourSlot == 2 || armourSlot == 3;
                model.bipedLeftLeg.showModel = armourSlot == 2 || armourSlot == 3;
                model.isSneak = entityLiving.isSneaking();
                model.isRiding = entityLiving.isRiding();
                model.isChild = entityLiving.isChild();
                model.heldItemRight = entityLiving.getHeldItem() != null ? 1 : 0;
                if (entityLiving instanceof EntityPlayer && entityLiving.getHeldItem() != null) {
                    if (entityLiving.getHeldItem().getItem().getItemUseAction(entityLiving.getHeldItem()) == EnumAction.bow) {
                        model.aimedBow = ((EntityPlayer)entityLiving).getItemInUseDuration() > 0;
                    }

                    if (entityLiving.getHeldItem().getItem().getItemUseAction(entityLiving.getHeldItem()) == EnumAction.block && ((EntityPlayer)entityLiving).getItemInUseDuration() > 0) {
                        model.heldItemRight = 3;
                    }
                }
            }

            return model;
        }
    }


    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return "iceandfire:textures/models/armor/armor_troll_" + troll.name().toLowerCase() + (slot == 2 ? "_legs.png" : ".png");
    }
    

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean par4) {
        list.add(StatCollector.translateToLocal("item.iceandfire.troll_leather_armor_" + getArmorPart(this.armorType) + ".desc"));
    }
}
