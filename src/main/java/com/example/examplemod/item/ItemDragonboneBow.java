package com.example.examplemod.item;

import com.example.examplemod.entities.EntityDragonArrow;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.7.10 port of I&F ItemDragonBow.
 * Only accepts dragonbone arrows. Deals 10 damage base, durability 584.
 *
 * In 1.7.10, EntityArrow(World, EntityLivingBase, float) is the bow-fired
 * constructor — it sets position, direction, and velocity all in one go.
 * There is no separate "shoot" method to call.
 */
public class ItemDragonboneBow extends ItemBow {

    public ItemDragonboneBow() {
        setMaxDamage(584);
        setMaxStackSize(1);
        setUnlocalizedName("dragonbone_bow");
        setTextureName("examplemod:dragonbone_bow");
        setCreativeTab(ExampleMod.tabExampleMod);
    }

    private ItemStack findAmmo(EntityPlayer player) {
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == ExampleMod.itemDragonboneArrow) return stack;
        }
        return null;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int useCount) {
        boolean creative   = player.capabilities.isCreativeMode;
        ItemStack ammo     = findAmmo(player);
        int infinityLevel  = EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, stack);
        boolean hasAmmo    = ammo != null;

        if (!hasAmmo && infinityLevel <= 0 && !creative) return;

        int draw  = getMaxItemUseDuration(stack) - useCount;
        float power = draw / 20.0F;
        power = (power * power + power * 2.0F) / 3.0F;
        if (power > 1.0F) power = 1.0F;
        if (power < 0.1F) return;

        if (!world.isRemote) {
            // EntityArrow(World, EntityLivingBase, float) sets position and heading from shooter
            EntityDragonArrow arrow = new EntityDragonArrow(world, player, power * 3.0F);

            if (power == 1.0F) arrow.setIsCritical(true);

            int powerEnch = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, stack);
            if (powerEnch > 0) arrow.setDamage(arrow.getDamage() + powerEnch * 0.5 + 0.5);

            int punchEnch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, stack);
            if (punchEnch > 0) arrow.setKnockback(punchEnch);

            if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, stack) > 0)
                arrow.setFire(100);

            if (infinityLevel > 0 || creative) arrow.canBePickedUp = 2; // CREATIVE_ONLY

            stack.damageItem(1, player);
            world.spawnEntityInWorld(arrow);
        }

        world.playSoundAtEntity(player, "random.bow", 1.0F,
                1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + power * 0.5F);

        if (!creative && infinityLevel <= 0 && ammo != null) {
            ammo.stackSize--;
            if (ammo.stackSize <= 0) {
                for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                    if (player.inventory.getStackInSlot(i) == ammo) {
                        player.inventory.setInventorySlotContents(i, null);
                        break;
                    }
                }
            }
        }
    }

    @Override public int getMaxItemUseDuration(ItemStack s) { return 72000; }
    @Override public int getItemEnchantability() { return 1; }
    @Override public boolean getIsRepairable(ItemStack t, ItemStack r) {
        return r.getItem() == ExampleMod.dragonBone;
    }
}