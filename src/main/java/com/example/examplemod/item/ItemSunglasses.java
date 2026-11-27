package com.example.examplemod.item;

import com.example.examplemod.Rendering.armor.ModelSunglasses;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;

import java.util.List;

public class ItemSunglasses extends ItemArmor {

    public ItemSunglasses(ArmorMaterial material) {
        super(material, 0, 0); // armorType 0 = helmet
        this.setUnlocalizedName("sunglasses");
        this.setTextureName("examplemod:trinket_magic_lenses");
        this.setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(this, "sunglasses");
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack itemStack) {
        // Remove blindness if active
        if (player.isPotionActive(Potion.blindness)) {
            player.removePotionEffect(Potion.blindness.id);
        }
    }
    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armourSlot) {
        return new ModelSunglasses();
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("§7Grants immunity to Blindness");
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return "examplemod:textures/models/armor/sunglasses.png";
    }
}
