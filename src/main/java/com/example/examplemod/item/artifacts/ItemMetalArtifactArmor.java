package com.example.examplemod.item.artifacts;

import com.draco18s.artifacts.item.ItemArtifactArmor;
import com.example.examplemod.item.artifacts.MetalArtifacts.Metal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/** Artifact armor with the protection and durability of a Metallurgy metal. One item per metal and slot. */
public class ItemMetalArtifactArmor extends ItemArtifactArmor {

    private static final int CHESTPLATE = 1;

    private final Metal metal;

    public ItemMetalArtifactArmor(Metal metal, ArmorMaterial material, int blankIcon, int armorType) {
        super(material, 2, blankIcon, armorType);
        this.metal = metal;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        // Like Artifacts, list each material once (under its chestplate); the random one can be any slot
        if (armorType != CHESTPLATE) return;
        list.add(new ItemStack(item));
        list.add(MetalArtifacts.createArmor(metal));
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (stack.stackTagCompound == null) {
            if (!world.isRemote && entity instanceof EntityPlayer) {
                ((EntityPlayer) entity).inventory.mainInventory[slot] = MetalArtifacts.createArmor(metal);
            }
            return;
        }
        super.onUpdate(stack, world, entity, slot, held);
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        if (stack.stackTagCompound == null) {
            if (!world.isRemote) fillWornBlank(player, stack);
            return;
        }
        super.onArmorTick(world, player, stack);
    }

    /** A blank piece put on straight away: roll until the result fits the slot it is worn in. */
    private void fillWornBlank(EntityPlayer player, ItemStack blank) {
        ItemStack[] worn = player.inventory.armorInventory;
        for (int i = 0; i < worn.length; i++) {
            if (worn[i] != blank) continue;
            for (int tries = 0; tries < 50; tries++) {
                ItemStack rolled = MetalArtifacts.createArmor(metal);
                if (rolled.getItem() == this) {
                    worn[i] = rolled;
                    return;
                }
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(ItemStack stack, int pass) {
        if (pass == 0 && stack.stackTagCompound != null) {
            IIcon icon = MetalIcons.get(stack.stackTagCompound.getString("icon"));
            if (icon != null) return icon;
        }
        return super.getIcon(stack, pass);
    }

    /** Both layers get the metal's color, because on some icons the trim covers nearly the whole piece. */
    @SideOnly(Side.CLIENT)
    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return stack.stackTagCompound != null ? metal.color : 0xFFFFFF;
    }

    /** Color of the worn armor. */
    @Override
    public int getColor(ItemStack stack) {
        return metal.color;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        if (stack.stackTagCompound == null) {
            return "textures/models/armor/iron_layer_" + (slot == 2 ? 2 : 1) + ".png";
        }
        // Minecraft draws worn armor twice: a tinted pass (type == null), then an untinted "overlay" pass.
        // Artifacts tints only the trim. Swapping the two tints the body instead, except on the two styles
        // where the trim covers most of the piece.
        String icon = stack.stackTagCompound.getString("icon");
        boolean mostlyTrim = icon.equals("Chestplate3") || icon.equals("Boots3");
        boolean wantTrim = mostlyTrim == (type == null);
        return ItemArtifactArmor.hiron.getArmorTexture(stack, entity, slot, wantTrim ? null : "overlay");
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (stack.stackTagCompound == null) {
            return StatCollector.translateToLocalFormatted("item.metal_artifact_armor.name",
                    StatCollector.translateToLocal("mat." + metal.displayName));
        }
        return super.getItemStackDisplayName(stack);
    }

    @Override
    public boolean getIsRepairable(ItemStack armor, ItemStack material) {
        return material.getItem() == metal.ingot;
    }
}
