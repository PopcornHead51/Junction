package com.example.examplemod.item.artifacts;

import com.draco18s.artifacts.item.ItemArtifact;
import com.example.examplemod.event.ArtifactLootHandler;
import com.example.examplemod.item.artifacts.MetalArtifacts.Metal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/** Sword, dagger, ring, amulet, wand etc. artifact made of a Metallurgy metal. The metal is stored in NBT. */
public class ItemMetalArtifact extends ItemArtifact {

    private static final int IRON = Item.ToolMaterial.IRON.ordinal();

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item));
        for (Metal metal : MetalArtifacts.getMetals()) {
            list.add(MetalArtifacts.applyTool(new ItemStack(item), metal));
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister register) {
        // Only for blank artifacts; the real icons come from MetalIcons
        itemIcon = register.registerIcon("artifacts:artifact1");
        MetalIcons.register(register);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(ItemStack stack, int pass) {
        if (pass == 0 && MetalArtifacts.getMetal(stack) != null) {
            IIcon icon = MetalIcons.get(stack.stackTagCompound.getString("icon"));
            if (icon != null) return icon;
        }
        return super.getIcon(stack, pass);
    }

    /** Pass 0 is the item itself, in the metal's color. Pass 1 is the gem or trim, in Artifacts' random color. */
    @SideOnly(Side.CLIENT)
    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        Metal metal = pass == 0 ? MetalArtifacts.getMetal(stack) : null;
        return metal != null ? metal.color : super.getColorFromItemStack(stack, pass);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        // Artifacts uses 2^(material/2 + 7.5), which overflows for modded materials
        Metal metal = MetalArtifacts.getMetal(stack);
        return Math.max(127, metal == null ? 0 : metal.toolMaterial.getMaxUses());
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (stack.stackTagCompound == null) {
            if (world.isRemote) return;
            Metal metal = ArtifactTiers.randomToolMetal(ArtifactLootHandler.getLevel(world, entity), world.rand);
            if (metal != null) MetalArtifacts.applyTool(stack, metal);
            return;
        }
        syncMaterial(stack);
        super.onUpdate(stack, world, entity, slot, held);
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase player) {
        if (stack.stackTagCompound == null) return;
        syncMaterial(stack);
        super.onWornTick(stack, player);
    }

    /** ToolMaterial ordinals shift when mods are added or removed, so correct old items. */
    private static void syncMaterial(ItemStack stack) {
        Metal metal = MetalArtifacts.getMetal(stack);
        int ordinal = metal == null ? IRON : metal.toolMaterial.ordinal();
        if (stack.stackTagCompound.getInteger("material") != ordinal) {
            stack.stackTagCompound.setInteger("material", ordinal);
        }
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem entityItem) {
        ItemStack stack = entityItem.getEntityItem();
        NBTTagCompound tag = stack.stackTagCompound;
        if (tag == null) return super.onEntityItemUpdate(entityItem);

        // The "Converts to emeralds" effect pays material squared, i.e. thousands for a modded ordinal.
        // Show it a 0-4 value (Artifacts' own range) while it runs.
        Metal metal = MetalArtifacts.getMetal(stack);
        int real = tag.getInteger("material");
        int value = metal == null ? 0 : Math.max(0, Math.min(4, metal.toolMaterial.getHarvestLevel()));
        tag.setInteger("material", value);
        try {
            return super.onEntityItemUpdate(entityItem);
        } finally {
            tag.setInteger("material", real);
        }
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (stack.stackTagCompound == null) {
            return StatCollector.translateToLocal("item.metal_artifact.name");
        }
        return super.getItemStackDisplayName(stack);
    }

    @Override
    public boolean getIsRepairable(ItemStack artifact, ItemStack material) {
        Metal metal = MetalArtifacts.getMetal(artifact);
        return metal != null && material.getItem() == metal.ingot;
    }
}
