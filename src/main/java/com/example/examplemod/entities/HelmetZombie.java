package com.example.examplemod.entities;

import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class HelmetZombie extends EntityZombie {
    public HelmetZombie(World p_i1745_1_) {
        super(p_i1745_1_);
        this.setCurrentItemOrArmor(1, new ItemStack(Items.leather_helmet));
    }

    public HelmetZombie(World world, double v, float v1, double v2) {
        super(world);
    }
}
