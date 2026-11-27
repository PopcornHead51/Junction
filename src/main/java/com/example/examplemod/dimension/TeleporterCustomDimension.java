package com.example.examplemod.dimension;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterCustomDimension extends Teleporter {

    public TeleporterCustomDimension(WorldServer worldServer) {
        super(worldServer);
    }

    @Override
    public void placeInPortal(Entity entity, double x, double y, double z, float rotationYaw) {
        int posX = MathHelper.floor_double(x);
        int posY = MathHelper.floor_double(y);
        int posZ = MathHelper.floor_double(z);
        entity.setLocationAndAngles(posX + 0.5, posY + 1.0, posZ + 0.5, entity.rotationYaw, 0.0F);
        entity.motionX = entity.motionY = entity.motionZ = 0.0;
    }

    @Override
    public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float rotationYaw) {
        placeInPortal(entity, x, y, z, rotationYaw);
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        return true; // No actual portal needed
    }

    @Override
    public void removeStalePortalLocations(long time) {}
}
