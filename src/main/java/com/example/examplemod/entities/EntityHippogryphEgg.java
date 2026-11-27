package com.example.examplemod.entities;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityHippogryphEgg extends EntityEgg {

    /** Variant metadata — set before shooting */
    private int variantMeta = 0;

    public EntityHippogryphEgg(World world) {
        super(world);
    }

    public EntityHippogryphEgg(World world, EntityLivingBase thrower, ItemStack stack) {
        super(world, thrower);
        if (stack != null) {
            this.variantMeta = MathHelper.clamp_int(stack.getItemDamage(), 0, 9);
        }
    }

    public EntityHippogryphEgg(World world, EntityPlayer player, ItemStack stack) {
        super(world, player);
        if (stack != null) {
            this.variantMeta = MathHelper.clamp_int(stack.getItemDamage(), 0, 9);
        }
    }

    public void setDamage(int meta) {
        this.variantMeta = meta;
    }

    @Override
    protected void onImpact(MovingObjectPosition result) {
        if (result == null) return;
        if (result.entityHit != null) {
            result.entityHit.attackEntityFrom(
                    DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
        }

        if (!this.worldObj.isRemote) {
            EntityHippogryph hippo = new EntityHippogryph(this.worldObj);
            hippo.setGrowingAge(-24000); // baby
            hippo.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
            hippo.setVariant(this.variantMeta);
            this.worldObj.spawnEntityInWorld(hippo);
        }

        // Crack particles — use a generic item crack or skip if item not registered yet
        if (ExampleMod.hippogryphEgg != null) {
            for (int i = 0; i < 8; ++i) {
                this.worldObj.spawnParticle(
                        "iconcrack_" + Item.getIdFromItem(ExampleMod.hippogryphEgg),
                        this.posX, this.posY, this.posZ,
                        (rand.nextFloat() - 0.5D) * 0.08D,
                        (rand.nextFloat() - 0.5D) * 0.08D,
                        (rand.nextFloat() - 0.5D) * 0.08D);
            }
        }

        this.setDead();
    }
}
