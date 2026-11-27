package com.example.examplemod.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMultipartTestMob extends EntityMob implements IEntityMultiPart {

    private static final int SEGMENT_COUNT = 5;
    private final EntityMultipartPart[] parts = new EntityMultipartPart[SEGMENT_COUNT];

    public EntityMultipartTestMob (World world) {
        super(world);
        this.setSize(2.0F, 2.0F);
        this.ignoreFrustumCheck = true;

        if (!world.isRemote) {
            for (int i = 0; i < parts.length; i++) {
                parts[i] = new EntityMultipartPart(this, i);
                world.spawnEntityInWorld(parts[i]);
            }
        }
    }

    public EntityMultipartTestMob(World world, double v, float v1, double v2) {
        this(world);
        setPosition(v,v1,v2);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5.0D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        // Position segments behind the mob in a simple line
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] != null && !parts[i].isDead) {
                double dx = -MathHelper.sin(rotationYaw * (float) Math.PI / 180F) * (i + 1) * 1.5;
                double dz = MathHelper.cos(rotationYaw * (float) Math.PI / 180F) * (i + 1) * 1.5;
                parts[i].setPosition(posX + dx, posY, posZ + dz);
                parts[i].setRotationYawHead(this.rotationYaw);
            }
        }
    }

    @Override
    public boolean attackEntityFromPart(EntityMultipartPart part, DamageSource source, float damage) {
        System.out.println("Hit from part: " + part.getName() + ", Damage: " + damage);
        return this.attackEntityFrom(source, damage);
    }

    @Override
    public World getWorld() {
        return this.worldObj;
    }

    @Override
    public Entity[] getParts() {
        return parts;
    }

//    @Override
//    public World func_82194_d() {
//        return this.worldObj;
//    }
}
