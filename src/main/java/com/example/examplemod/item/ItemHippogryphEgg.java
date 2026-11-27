package com.example.examplemod.item;

import com.example.examplemod.entities.EntityHippogryphEgg;
import com.example.examplemod.enums.EnumHippogryphTypes;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class ItemHippogryphEgg extends Item {

    public ItemHippogryphEgg() {
        this.setUnlocalizedName("hippogryph_egg");
        this.setTextureName("examplemod:hippogryph_egg");
        this.setHasSubtypes(true);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.maxStackSize = 16;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.bow", 0.5F,
                0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            EntityHippogryphEgg egg = new EntityHippogryphEgg(world, player, stack.copy());
            egg.setDamage(stack.getItemDamage());
            egg.setThrowableHeading(
                    player.getLookVec().xCoord,
                    player.getLookVec().yCoord,
                    player.getLookVec().zCoord,
                    1.5F, 1.0F);
            world.spawnEntityInWorld(egg);
        }
        return stack;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (EnumHippogryphTypes type : EnumHippogryphTypes.getWildTypes()) {
            list.add(new ItemStack(this, 1, type.ordinal()));
        }
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        int meta = MathHelper.clamp_int(stack.getItemDamage(), 0, EnumHippogryphTypes.values().length - 1);
        list.add(EnumHippogryphTypes.values()[meta].name().toLowerCase().replace('_', ' '));
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.hippogryph_egg";
    }
}
