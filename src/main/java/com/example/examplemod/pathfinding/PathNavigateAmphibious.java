package com.example.examplemod.pathfinding;

import astrotibs.villagenames.prismarine.guardian.entity.pathfinding.NodeProcessor;
import astrotibs.villagenames.prismarine.guardian.entity.pathfinding.PathPointSwimmer;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

public class PathNavigateAmphibious extends PathNavigate {
    protected final World        worldObj;
    protected final EntityLiving theEntity;
    private   AmphibiousNodeProcessor nodeProcessor;
    private   boolean            avoidSun;

    public PathNavigateAmphibious(EntityLiving entity, World world) {
        super(entity, world);
        this.theEntity     = entity;
        this.worldObj      = world;
        this.nodeProcessor = new AmphibiousNodeProcessor();
        this.nodeProcessor.setCanSwim(true);
        this.nodeProcessor.initProcessor(worldObj, theEntity);
    }

    protected PathFinder getPathFinder() {
        this.nodeProcessor = new AmphibiousNodeProcessor();
        this.nodeProcessor.setCanEnterDoors(true);
        this.nodeProcessor.setCanSwim(true);
        this.nodeProcessor.initProcessor(worldObj, theEntity);
        // args: worldMap, canEnterDoors, canBreakDoors, avoidsWater, canSwim
        return new PathFinder(this.nodeProcessor, true, false, true, true);
    }

    // Copied from private base, since we can’t call super.canNavigate()
    protected boolean canNavigate() {
        return theEntity.onGround
                || (getCanSwim() && (theEntity.isInWater() || theEntity.handleLavaMovement()))
                || theEntity.isRiding();
    }

    // Copied from private base
    protected Vec3 getEntityPosition() {
        return Vec3.createVectorHelper(
                theEntity.posX,
                getPathableYPos(),
                theEntity.posZ
        );
    }

    private int getPathableYPos() {
        if (theEntity.isInWater() && getCanSwim()) {
            int y  = MathHelper.floor_double(theEntity.boundingBox.minY);
            int bx = MathHelper.floor_double(theEntity.posX);
            int bz = MathHelper.floor_double(theEntity.posZ);
            Block b = worldObj.getBlock(bx, y, bz);
            int cnt = 0;
            while ((b == Blocks.flowing_water || b == Blocks.water) && cnt++ < 16) {
                y++;
                b = worldObj.getBlock(bx, y, bz);
            }
            return y;
        }
        return MathHelper.floor_double(theEntity.boundingBox.minY + 0.5D);
    }

    @Override
    public PathEntity getPathToEntityLiving(Entity target) {
        int x = MathHelper.floor_double(target.posX);
        int y = MathHelper.floor_double(target.posY);
        int z = MathHelper.floor_double(target.posZ);
        return worldObj.getPathEntityToEntity(
                theEntity, target,
                this.getPathSearchRange(),
                true,  // canEnterDoors
                false, // canBreakDoors
                false, // avoidsWater
                getCanSwim()
        );
    }

    // Public setter/getter for swim flag
    public void setCanSwim(boolean swim)   { nodeProcessor.setCanSwim(swim); }
    public boolean getCanSwim()            { return nodeProcessor.getCanSwim(); }
    public void setAvoidSun(boolean sun)   { this.avoidSun = sun; }

    // ------------------------------------------------------------------
    // Inner NodeProcessor implementing the *vanilla* IBlockAccess
    // ------------------------------------------------------------------
    private static class AmphibiousNodeProcessor
            extends NodeProcessor
            implements IBlockAccess {
        private boolean canSwim;
        private boolean canEnterDoors;

        public void setCanSwim(boolean f)        { this.canSwim = f; }
        public boolean getCanSwim()              { return this.canSwim; }
        public void setCanEnterDoors(boolean f)  { this.canEnterDoors = f; }
        public boolean getCanEnterDoors()        { return this.canEnterDoors; }

        @Override
        public void initProcessor(IBlockAccess access, Entity entity) {
            super.initProcessor(access, entity);
        }

        @Override
        public PathPointSwimmer getPathPointTo(Entity ent) {
            return openPoint(
                    MathHelper.floor_double(ent.posX),
                    MathHelper.floor_double(ent.posY),
                    MathHelper.floor_double(ent.posZ)
            );
        }

        @Override
        public PathPointSwimmer getPathPointToCoords(Entity ent,
                                                     double x, double y, double z) {
            return openPoint(
                    MathHelper.floor_double(x),
                    MathHelper.floor_double(y),
                    MathHelper.floor_double(z)
            );
        }

        @Override
        public int findPathOptions(PathPointSwimmer[] opts,
                                   Entity ent,
                                   PathPointSwimmer cur,
                                   PathPointSwimmer tgt,
                                   float maxDist) {
            // you’ll need to fill this in with your own logic
            return 0;
        }

        /**
         * The seven methods declared by net.minecraft.world.IBlockAccess in 1.7.10:
         *   extendedLevelsInChunkCache()
         *   getBiomeGenForCoords(int x, int z)
         *   getBlock(int x,int y,int z)
         *   getBlockMetadata(int x,int y,int z)
         *   getHeight()
         *   getLightBrightnessForSkyBlocks(int x,y,z,skyBlock)
         *   isAirBlock(int x,int y,int z)
         */
        @Override
        public boolean extendedLevelsInChunkCache() {
            return blockaccess.extendedLevelsInChunkCache();
        }

        @Override
        public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean _default) {
            return false;
        }

        @Override
        public BiomeGenBase getBiomeGenForCoords(int x, int z) {
            return blockaccess.getBiomeGenForCoords(x, z);
        }

        @Override
        public Block getBlock(int x, int y, int z) {
            return blockaccess.getBlock(x, y, z);
        }

        @Override
        public TileEntity getTileEntity(int p_147438_1_, int p_147438_2_, int p_147438_3_) {
            return null;
        }

        @Override
        public int getBlockMetadata(int x, int y, int z) {
            return blockaccess.getBlockMetadata(x, y, z);
        }

        @Override
        public int isBlockProvidingPowerTo(int p_72879_1_, int p_72879_2_, int p_72879_3_, int p_72879_4_) {
            return 0;
        }

        @Override
        public int getHeight() {
            return blockaccess.getHeight();
        }

        @Override
        public int getLightBrightnessForSkyBlocks(int x, int y, int z, int skyBlock) {
            return blockaccess.getLightBrightnessForSkyBlocks(x, y, z, skyBlock);
        }

        @Override
        public boolean isAirBlock(int x, int y, int z) {
            return blockaccess.isAirBlock(x, y, z);
        }
    }
}
