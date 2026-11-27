package com.example.examplemod.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class fungalchunk extends ItemFood {
    public fungalchunk() {
        super(1, 1, false);
        setTextureName("examplemod:glowing_fungal_chunk");
        setUnlocalizedName("glowing_fungal_chunk");
        this.setAlwaysEdible();
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {

            int duration = 200; // 10 seconds = 200 ticks

            // Check if player already has Night Vision
            PotionEffect current = player.getActivePotionEffect(Potion.nightVision);

            if (current != null) {
                // Add to existing duration
                duration += current.getDuration();
            }

            // Apply updated Night Vision effect
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, duration, 0));
        }

        super.onFoodEaten(stack, world, player);
    }
}
