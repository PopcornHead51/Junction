package com.example.examplemod.event;

import com.example.examplemod.enums.ArmorSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class Level {

    private final int id;

    // Normal item → replacement (null = remove item)
    private final Map<Item, Item> replacements = new HashMap<>();

    // Empty slot mapping: slot index → replacement ItemStack (null = leave empty)
    private final Map<Integer, ItemStack> emptySlotReplacements = new HashMap<>();

    public Level(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    // Map a normal item → replacement
    public Level map(Item original, Item replacement) {
        replacements.put(original, replacement);
        return this;
    }

    // Map an empty slot → replacement
    public Level mapEmpty(int slotIndex, ItemStack replacement) {
        emptySlotReplacements.put(slotIndex, replacement);
        return this;
    }

    public void applyToSlot(EntityLivingBase entity, int slotIndex) {
        ItemStack pristine = OriginalGear.pristine(CQSlots.get(entity, slotIndex));

        if (pristine == null) {
            ItemStack replacement = emptySlotReplacements.get(slotIndex);
            CQSlots.set(entity, slotIndex,
                    replacement != null ? OriginalGear.fromEmpty(replacement.copy()) : null);
            return;
        }

        Item replacementItem = replacements.get(pristine.getItem());
        if (replacementItem == null) {
            CQSlots.set(entity, slotIndex, pristine);   // this level doesn't touch it — revert
            return;
        }

        ItemStack out = new ItemStack(replacementItem, pristine.stackSize, pristine.getItemDamage());
        CQSlots.set(entity, slotIndex, OriginalGear.from(out, pristine));
    }

    // Convenience method for ArmorSlot
    public void applyToSlot(EntityLivingBase entity, ArmorSlot slot) {
        applyToSlot(entity, slot.mcSlot);
    }
}
