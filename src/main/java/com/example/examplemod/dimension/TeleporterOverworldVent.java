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

public class TeleporterOverworldVent extends Teleporter {
    private final WorldServer world;
    Block breakBlock;

    public TeleporterOverworldVent(WorldServer world, Block breakBlock) {
        super(world);
        this.breakBlock = breakBlock;
        this.world = world;
    }

    @Override
    public void placeInPortal(Entity entity, double x, double y, double z, float yaw) {

        // Remove crumbling bedrock

                for (int dy = 0; dy <= 8; dy++) {
                    int bx = MathHelper.floor_double(x) ;
                    int by = dy;
                    int bz = MathHelper.floor_double(z) ;

                    if (world.getBlock(bx, by, bz) != Blocks.bedrock && !(world.getBlock(bx,by,bz) instanceof BlockDimensionPortal)&&!(world.getBlock(bx,by,bz) instanceof BlockTeleporterDepths)) {
                        world.setBlockToAir(bx, by, bz);
                    }
        }

        entity.setLocationAndAngles(x, 4, z, yaw, entity.rotationPitch);
        entity.motionY = 2.5;
        entity.velocityChanged = true;
    }

    private boolean isCavityCore(WorldServer world, int x, int y, int z) {
        return
                world.isAirBlock(x, y, z) &&
                        world.isAirBlock(x, y + 1, z) &&

                        !world.isAirBlock(x + 1, y, z) &&
                        !world.isAirBlock(x - 1, y, z) &&
                        !world.isAirBlock(x, y, z + 1) &&
                        !world.isAirBlock(x, y, z - 1) ; // assume bottom is teleporter or solid

        // optional:
        // optionally allow the top to be air or solid
        // and optionally check that surrounding blocks are specifically bedrock
    }



    @Override
    public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float yaw) {
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        return true;
    }
}
