package com.example.examplemod.event;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Records provenance on a replacement stack so scaling can be recomputed from any
 * later state. Lives in ItemStack NBT because that is the only thing that survives
 * EntityHumanBase.writeEntityToSpawnerNBT (which bypasses Entity.writeToNBT, and
 * therefore ForgeData).
 */
public final class OriginalGear {

    private static final String KEY_ORIG  = "cq_orig";
    private static final String KEY_EMPTY = "cq_orig_empty";

    private OriginalGear() {}

    /** What the mob had in this slot before any scaling. Null means "was empty". */
    public static ItemStack pristine(ItemStack current) {
        if (current == null || current.stackTagCompound == null) return current;
        if (current.stackTagCompound.getBoolean(KEY_EMPTY)) return null;
        if (current.stackTagCompound.hasKey(KEY_ORIG)) {
            ItemStack orig = ItemStack.loadItemStackFromNBT(
                    current.stackTagCompound.getCompoundTag(KEY_ORIG));
            if (orig != null) return orig;
        }
        return current;
    }

    /** Mark `replacement` as derived from `original` (never from another replacement). */
    public static ItemStack from(ItemStack replacement, ItemStack original) {
        if (replacement == null) return null;
        if (replacement.stackTagCompound == null) replacement.stackTagCompound = new NBTTagCompound();
        replacement.stackTagCompound.setTag(KEY_ORIG, original.writeToNBT(new NBTTagCompound()));
        return replacement;
    }

    /** Mark `replacement` as having filled a slot that was originally empty. */
    public static ItemStack fromEmpty(ItemStack replacement) {
        if (replacement == null) return null;
        if (replacement.stackTagCompound == null) replacement.stackTagCompound = new NBTTagCompound();
        replacement.stackTagCompound.setBoolean(KEY_EMPTY, true);
        return replacement;
    }
}