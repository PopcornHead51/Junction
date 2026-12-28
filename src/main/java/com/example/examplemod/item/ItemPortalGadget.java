package com.example.examplemod.item;

import com.example.examplemod.immersive.PortalGadget;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.List;

/** Places pairs of Immersive Portals portals. See {@link PortalGadget} for what it does. */
public class ItemPortalGadget extends Item {

    public ItemPortalGadget() {
        setMaxStackSize(1);
        setFull3D();
        setUnlocalizedName("portalGadget");
        setTextureName("examplemod:portalGadget");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        NBTTagCompound data = PortalGadget.data(stack);
        list.add(StatCollector.translateToLocal("portalgadget.tooltip.draw"));
        list.add(StatCollector.translateToLocal("portalgadget.tooltip.second"));
        list.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocal("portalgadget.tooltip.menu"));
        if (data.getBoolean("firstDone")) {
            list.add(EnumChatFormatting.AQUA + StatCollector.translateToLocalFormatted("portalgadget.tooltip.first",
                    data.getInteger("width"), data.getInteger("height"), PortalGadget.end(data, false).dimension));
        }
        super.addInformation(stack, player, list, advanced);
    }
}
