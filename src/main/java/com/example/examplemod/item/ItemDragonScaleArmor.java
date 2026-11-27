package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Unified dragon scale armor for fire, ice, and lightning dragons.
 *
 * Each color variant is a separate item instance. The dragon type determines
 * which breath damage is reduced (fire → fire damage, ice → frost damage,
 * lightning → lightning damage). This mirrors I&F ItemScaleArmor behaviour
 * where armor only resists the breath type of the dragon it came from.
 *
 * dragonType: "fire", "ice", "lightning"
 * variant:    e.g. "red", "green", "bronze", "gray" / "blue", "white", etc.
 */
public class ItemDragonScaleArmor extends ItemArmor {

    public final String dragonType; // "fire", "ice", "lightning"
    public final String variant;

    public ItemDragonScaleArmor(ArmorMaterial material, int renderIndex,
                                int armorType, String dragonType, String variant) {
        super(material, renderIndex, armorType);
        this.dragonType = dragonType;
        this.variant    = variant;
        setCreativeTab(ExampleMod.tabExampleMod);
        String slot = slotName(armorType);
        setUnlocalizedName(dragonType + "_scale_armor_" + variant + "_" + slot);
        setTextureName("examplemod:" +  "armor_" + variant + "_" + slot);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        // base + armorType selects a pre-configured per-slot instance in ClientProxy
        // with showModel flags already set at construction — no runtime mutation needed.
        int base;
        switch (dragonType) {
            case "ice":       base = 8;  break;
            case "lightning": base = 16; break;
            default:          base = 0;  break; // fire
        }
        return (ModelBiped) ExampleMod.proxy.getArmorModel(base + armorType);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        // Legs use a separate texture layer
        return "iceandfire:textures/models/armor/" + "armor_"
                + variant + (armorType == 2 ? "_legs.png" : ".png");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        switch (dragonType) {
            case "fire":
                list.add("\u00a74Fire Dragon Scale Armor");
                list.add("Reduces fire dragon breath damage");
                break;
            case "ice":
                list.add("\u00a7bIce Dragon Scale Armor");
                list.add("Reduces ice dragon breath damage");
                break;
            case "lightning":
                list.add("\u00a7eLightning Dragon Scale Armor");
                list.add("Reduces lightning dragon breath damage");
                break;
        }
    }

    private static String slotName(int type) {
        switch (type) {
            case 0:  return "helmet";
            case 1:  return "chestplate";
            case 2:  return "leggings";
            case 3:  return "boots";
            default: return "unknown";
        }
    }
}