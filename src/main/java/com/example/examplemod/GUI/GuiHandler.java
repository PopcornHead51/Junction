package com.example.examplemod.GUI;

import com.example.examplemod.entities.EntityDragonBase;
import com.example.examplemod.entities.EntityHippocampus;
import com.example.examplemod.entities.EntityHippogryph;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class GuiHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Entity entity = world.getEntityByID(x);

        switch (id) {
            case 4:
                if (entity instanceof EntityHippogryph) {
                    return new ContainerHippogryph((EntityHippogryph) entity, player);
                }
                break;
            case 5:
                if (entity instanceof EntityHippocampus) {
                    return new ContainerHippocampus((EntityHippocampus) entity, player);
                }
                break;
            case 6:
                if (entity instanceof com.example.examplemod.entities.EntityDragonBase) {
                    return new ContainerDragon((com.example.examplemod.entities.EntityDragonBase) entity, player);
                }
                break;
        }
        return null;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Entity entity = world.getEntityByID(x);

        switch (id) {
            case 4:
                if (entity instanceof EntityHippogryph) {
                    return new GuiHippogryph(player.inventory, (EntityHippogryph) entity);
                }
                break;
            case 5:
                if (entity instanceof EntityHippocampus) {
                    return new GuiHippocampus(player.inventory, (EntityHippocampus) entity);
                }
                break;
            case 6:
                if (entity instanceof com.example.examplemod.entities.EntityDragonBase) {
                    return new GuiDragon(player.inventory, (com.example.examplemod.entities.EntityDragonBase) entity);
                }
                break;
        }
        return null;
    }
}