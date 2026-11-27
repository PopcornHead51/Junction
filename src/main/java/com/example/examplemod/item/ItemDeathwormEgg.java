package com.example.examplemod.item;

import com.example.examplemod.entities.EntityDeathWormEgg;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatList;
import net.minecraft.util.*;
import net.minecraft.world.World;

import java.util.List;

public class ItemDeathwormEgg extends Item implements ICustomRendered {

    public ItemDeathwormEgg() {
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName("deathworm_egg");
        this.setTextureName("examplemod:deathworm_egg");
        this.setMaxStackSize(1);
       // GameRegistry.registerItem(this, "deathworm_egg");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return stack.getItemDamage() == 1 ? "item.deathworm_egg_giant" : "item.deathworm_egg";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }

        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));

        if (!world.isRemote) {
            EntityDeathWormEgg egg = new EntityDeathWormEgg(world, player, stack.getItemDamage() == 1);
            egg.setThrowableHeading(player.getLookVec().xCoord, player.getLookVec().yCoord, player.getLookVec().zCoord, 1.5F, 1.0F);
            world.spawnEntityInWorld(egg);
        }

        player.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
        return stack;
    }
}
