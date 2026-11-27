package com.example.examplemod.dimension;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterVoid extends Teleporter {
    private final WorldServer world;

    public TeleporterVoid(WorldServer world) {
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

    private boolean isCavityCore(WorldServer world, int x, int y, int z) {
        return
                world.isAirBlock(x, y, z) &&
                        world.isAirBlock(x, y + 1, z) &&

                        !world.isAirBlock(x + 1, y, z) &&
                        !world.isAirBlock(x - 1, y, z) &&
                        !world.isAirBlock(x, y, z + 1) &&
                        !world.isAirBlock(x, y, z - 1) &&
                        !world.isAirBlock(x, y - 1, z); // assume bottom is teleporter or solid

        // optional:
        // optionally allow the top to be air or solid
        // and optionally check that surrounding blocks are specifically bedrock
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
