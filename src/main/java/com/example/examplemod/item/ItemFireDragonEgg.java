package com.example.examplemod.item;

import com.example.examplemod.entities.EntityFireDragonEgg;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.List;

/**
 * Fire dragon egg item — one instance per colour variant.
 * Texture names match I&F: dragonegg_red, dragonegg_green, dragonegg_bronze, dragonegg_gray.
 * Right-click on ground to place EntityFireDragonEgg.
 * The egg hatches when placed in fire for HATCH_TIME ticks.
 *
 * Mirrors I&F ItemDragonEgg adapted for 1.7.10.
 */
public class ItemFireDragonEgg extends Item {

    /** 0=red, 1=green, 2=bronze, 3=gray — matches EntityFireDragonEgg DW_VARIANT */
    public final int variant;

    /**
     * @param name    e.g. "dragonegg_red" — used as unlocalized name and texture name
     * @param variant 0=red, 1=green, 2=bronze, 3=gray
     */
    public ItemFireDragonEgg(String name, int variant) {
        this.variant = variant;
        this.maxStackSize = 1;
        setUnlocalizedName(name);
        setTextureName("examplemod:" + name);
        setCreativeTab(ExampleMod.tabExampleMod);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world,
                             int x, int y, int z, int side,
                             float hitX, float hitY, float hitZ) {
        // Place on top of clicked face (I&F: BlockPos offset = pos.offset(side))
        if (side == 0) y--;
        else if (side == 1) y++;
        else if (side == 2) z--;
        else if (side == 3) z++;
        else if (side == 4) x--;
        else x++;

        EntityFireDragonEgg egg = new EntityFireDragonEgg(world);
        egg.setLocationAndAngles(x + 0.5, y, z + 0.5, 0F, 0F);
        egg.ownerName = player.getCommandSenderName();
        egg.setVariant(this.variant);  // colour comes from the item variant, not NBT

        if (!world.isRemote) {
            world.spawnEntityInWorld(egg);
        }

        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("\u00a74Place in fire to hatch");
        int age = 0;
        if (stack.hasTagCompound()) {
            age = stack.getTagCompound().getInteger("DragonAge");
        }
        if (age > 0) {
            int pct = (int)(age * 100L / EntityFireDragonEgg.HATCH_TIME);
            list.add("\u00a76Hatch progress: " + pct + "%");
        }
    }
}