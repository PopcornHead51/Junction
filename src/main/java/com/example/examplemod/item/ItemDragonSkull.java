package com.example.examplemod.item;

import com.example.examplemod.entities.EntityDragonSkull;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Dragon skull item — placed in world as EntityDragonSkull.
 * Stores dragonType (0=fire, 1=ice, 2=lightning), stage, and age in NBT,
 * matching the EntityDragonSkull DataWatcher fields.
 *
 * Mirrors I&F ItemDragonSkull (1.12) adapted to 1.7.10 ItemMobSkull pattern.
 */
public class ItemDragonSkull extends Item {

    /** 0 = fire, 1 = ice, 2 = lightning */
    public final int dragonType;

    public ItemDragonSkull(int dragonType, String name) {
        this.dragonType = dragonType;
        this.maxStackSize = 1;
        setCreativeTab(ExampleMod.tabExampleMod);
        setUnlocalizedName(name);
        // 2D sprite in inventory/hand — model only used for the placed EntityDragonSkull
        setTextureName("examplemod:" + name);
    }

    /**
     * Mirrors I&F ItemDragonSkull.onUpdate — ensures NBT is always initialised.
     * Creative-mode skulls have no NBT; default to stage 4, age 75 (adult).
     */
    @Override
    public void onUpdate(ItemStack stack, World world, net.minecraft.entity.Entity entity,
                         int slot, boolean selected) {
        if (stack.getTagCompound() == null) {
            stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setInteger("Stage",     4);
            stack.getTagCompound().setInteger("DragonAge", 75);
        }
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world,
                             int x, int y, int z, int side,
                             float hitX, float hitY, float hitZ) {
        // Place entity on the clicked face (mirrors ItemMobSkull.onItemUse)
        int ox = x, oy = y, oz = z;
        switch (side) {
            case 0: oy--; break;
            case 1: oy++; break;
            case 2: oz--; break;
            case 3: oz++; break;
            case 4: ox--; break;
            case 5: ox++; break;
        }

        EntityDragonSkull skull = new EntityDragonSkull(world);
        skull.setLocationAndAngles(ox + 0.5, oy, oz + 0.5, 0F, 0F);
        skull.setType(dragonType);

        // Read stage and age from item NBT (set when dropped from dragon corpse)
        if (stack.hasTagCompound()) {
            NBTTagCompound tag = stack.getTagCompound();
            skull.setStage(tag.getInteger("Stage"));
            skull.setDragonAge(tag.getInteger("DragonAge"));
        }

        // Yaw: wall mount uses cardinal direction, floor mount uses player facing
        float yaw = player.rotationYaw;
        if (side != 1) {
            int dir = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
            yaw = dir * 90F;
        }
        skull.setYaw(yaw);

        if (!world.isRemote) {
            world.spawnEntityInWorld(skull);
        }

        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        return true;
    }
}