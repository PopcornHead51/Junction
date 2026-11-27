package com.example.examplemod.dimension;

import com.example.examplemod.World.StructureBedrockVent;
import com.example.examplemod.block.BlockDimensionPortal;
import com.example.examplemod.block.BlockTeleporterDepths;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterUpToVoid extends Teleporter {
    private final WorldServer world;
    private boolean hasPlaced = false;

    public TeleporterUpToVoid(WorldServer world, Block breakBlock) {
        super(world);
        this.world = world;
    }

    @Override
    public void placeInPortal(Entity entity, double x, double y, double z, float yaw) {
        if (hasPlaced) return;
        hasPlaced = true;

        entity.setLocationAndAngles(x, 4, z, yaw, entity.rotationPitch);


        for (int dy = 0; dy <= 8; dy++) {
            int bx = MathHelper.floor_double(x);
            int by = dy;
            int bz = MathHelper.floor_double(z);

            if (world.getBlock(bx, by, bz) != Blocks.bedrock && !(world.getBlock(bx, by, bz) instanceof BlockTeleporterDepths)) {
                world.setBlockToAir(bx, by, bz);
            }
        }
        System.out.println(entity.dimension);

        entity.motionY = 1.5;
        entity.velocityChanged = true;
        entity.timeUntilPortal = 40;
        System.out.println(entity.dimension);
    }

    @Override
    public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float yaw) {
        placeInPortal(entity, x, y, z, yaw);
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        return true;
    }
}