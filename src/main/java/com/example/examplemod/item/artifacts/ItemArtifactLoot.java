package com.example.examplemod.item.artifacts;

import com.example.examplemod.item.artifacts.ArtifactTiers.Quality;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

/**
 * Placeholder that ArtifactLootHandler turns into a random artifact. Comes in bronze, silver and gold.
 *
 * It extends ItemSword only because the Artifacts display pedestal refuses anything that isn't an artifact,
 * sword or armor. It has no damage or durability.
 */
public class ItemArtifactLoot extends ItemSword {

    public final Quality quality;

    public ItemArtifactLoot(Quality quality) {
        super(ToolMaterial.WOOD);
        this.quality = quality;
        setMaxDamage(0);
    }

    @Override
    public Multimap getAttributeModifiers(ItemStack stack) {
        return HashMultimap.create();
    }

    /** Artifacts' coin trinket in gray, tinted below. */
    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister register) {
        itemIcon = MetalIcons.registerGrayscale(register, "junction:artifact_loot", "artifacts:trinket5");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return quality.color;
    }
}
