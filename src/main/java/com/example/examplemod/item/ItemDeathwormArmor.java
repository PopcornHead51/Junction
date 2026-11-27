package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ItemDeathwormArmor extends ItemArmor {

    private final String armorName;

    public ItemDeathwormArmor(ArmorMaterial material, int renderIndex, int armorType, String gameName, String name) {
        super(material, renderIndex, armorType);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setUnlocalizedName(name);
        this.setTextureName("iceandfire" + ":" + name);
        this.armorName = name;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armourSlot) {
        ModelBiped model = (ModelBiped) ExampleMod.proxy.getArmorModel(armourSlot == 2 ? 5 : 4);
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
        if (this.getArmorMaterial() == ExampleMod.red_deathworm) {
            return "iceandfire:textures/models/armor/armor_deathworm_red" + (armorType == 2 ? "_legs.png" : ".png");
        } else if (this.getArmorMaterial() == ExampleMod.white_deathworm) {
            return "iceandfire:textures/models/armor/armor_deathworm_white" + (armorType == 2 ? "_legs.png" : ".png");
        } else {
            return "iceandfire:textures/models/armor/armor_deathworm_yellow" + (armorType == 2 ? "_legs.png" : ".png");
        }
    }
}
