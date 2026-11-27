package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * High-damage arrow fired by the dragon bone bow.
 *
 * 1.7.10 EntityArrow constructors:
 *   EntityArrow(World)                                          - bare spawn
 *   EntityArrow(World, double, double, double)                  - positional spawn
 *   EntityArrow(World, EntityLivingBase, float)                 - bow-fired (sets heading from shooter, velocity=float)
 *   EntityArrow(World, EntityLivingBase, EntityLivingBase, float, float) - mob-fired at target
 *
 * Note: getArrowStack() / func_145748_c_ does not exist on EntityArrow in 1.7.10
 * (added in 1.8). Pickup item is handled by canBePickedUp field.
 */
public class EntityDragonArrow extends EntityArrow {

    public EntityDragonArrow(World world) {
        super(world);
        setDamage(10D);
    }

    public EntityDragonArrow(World world, double x, double y, double z) {
        super(world, x, y, z);
        setDamage(10D);
    }

    /** Bow-fired: aims from shooter at velocity. */
    public EntityDragonArrow(World world, EntityLivingBase shooter, float velocity) {
        super(world, shooter, velocity);
        setDamage(10D);
    }

    /** Exposes the private knockbackStrength field for bow enchantment support. */
    public void setKnockback(int strength) {
        try {
            java.lang.reflect.Field f = net.minecraft.entity.projectile.EntityArrow.class
                    .getDeclaredField("knockbackStrength");
            f.setAccessible(true);
            f.set(this, strength);
        } catch (Exception e) {
            // ignore — punch enchantment simply won't apply
        }
    }

    /** Mob-fired: aims at a specific target. */
    public EntityDragonArrow(World world, EntityLivingBase shooter,
                             EntityLivingBase target, float velocity, float accuracy) {
        super(world, shooter, target, velocity, accuracy);
        setDamage(10D);
    }
}