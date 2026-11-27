package com.example.examplemod.item;


import com.example.examplemod.entities.EntityMobSkull;
import com.example.examplemod.enums.EnumSkullType;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Note: ICustomRendered is assumed to be a custom interface for your mod.
 * If it is not present in your 1.7.10 source, you can remove it or provide a stub.
 */
public class ItemMobSkull extends Item  {

    private final EnumSkullType skull;

    public ItemMobSkull(EnumSkullType skull) {
        // In 1.7.10, maximum stack size is set directly
        this.maxStackSize = 1;
        // Set the creative tab (this remains unchanged if your TAB_ITEMS is already defined for 1.7.10)
        this.setCreativeTab(ExampleMod.tabExampleMod);
        // Use setUnlocalizedName instead of setTranslationKey.
        this.setUnlocalizedName(skull.itemResourceName);
        // No registry name system in 1.7.10 – registration is handled via GameRegistry.registerItem(...)
        this.skull = skull;
    }

    /**
     * Called when this item is used on a block.
     * In 1.7.10, the method signature is different from 1.12.2.
     */
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world,
                             int x, int y, int z, int side,
                             float hitX, float hitY, float hitZ) {
        // Create a new instance of the skull entity
        EntityMobSkull skullEntity = new EntityMobSkull(world);

        // Calculate the offset based on the side. In 1.7.10, sides are given as integers:
        // 0: DOWN, 1: UP, 2: NORTH, 3: SOUTH, 4: WEST, 5: EAST.
        int offsetX = x;
        int offsetY = y;
        int offsetZ = z;
        switch (side) {
            case 0:
                offsetY--;
                break;
            case 1:
                offsetY++;
                break;
            case 2:
                offsetZ--;
                break;
            case 3:
                offsetZ++;
                break;
            case 4:
                offsetX--;
                break;
            case 5:
                offsetX++;
                break;
        }

        // Set the skull entity's position so that it is centered on the target block.
        skullEntity.setLocationAndAngles(offsetX + 0.5, offsetY, offsetZ + 0.5, 0.0F, 0.0F);

        // Determine the yaw. If the clicked face is not up (side 1), align based on the player's facing.
        float yaw = player.rotationYaw;
        if (side != 1) {
            // Convert player's rotation into one of the four cardinal directions (0, 90, 180, or 270 degrees).
            int direction = MathHelper.floor_double((double)(player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
            yaw = direction * 90F;
        }
        skullEntity.setYaw(yaw);

        // Set the skull type on the entity based on the item
        skullEntity.setSkullType(this.skull);

        // Spawn the entity in the world if on the server side
        if (!world.isRemote) {
            world.spawnEntityInWorld(skullEntity);
        }

        // If the player is not in creative mode, reduce the item stack size.
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        return true;
    }
}
