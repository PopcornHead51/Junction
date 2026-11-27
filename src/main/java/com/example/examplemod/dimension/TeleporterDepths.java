package com.example.examplemod.dimension;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterDepths extends Teleporter {
    private final WorldServer world;

    public TeleporterDepths(WorldServer world) {
        super(world);
        this.world = world;
    }

    @Override
    public void placeInPortal(Entity entity, double x, double y, double z, float yaw) {
        double prevMotionY = entity.motionY;
        entity.setLocationAndAngles(x, 251, z, yaw, entity.rotationPitch);
        entity.motionY = prevMotionY;
        entity.velocityChanged = true;
    }






    @Override
    public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float yaw) {
        // Return false to trigger `makePortal`
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        // Do nothing extra
        return true;
    }
}
