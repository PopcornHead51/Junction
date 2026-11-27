//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.examplemod.entities.ai;

import astrotibs.villagenames.prismarine.guardian.entity.pathfinding.PathEntitySwimmer;
import astrotibs.villagenames.prismarine.guardian.entity.pathfinding.PathFinderSwimmer;
import astrotibs.villagenames.prismarine.guardian.entity.pathfinding.SwimNodeProcessor;
import astrotibs.villagenames.prismarine.guardian.util.MathHelper1122;
import astrotibs.villagenames.utility.BlockPos;
import java.util.Iterator;
import java.util.List;

import com.example.examplemod.entities.EntitySiren;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;

public class PathNavigateSwimmerJ {
    protected EntitySiren theEntity;
    protected World worldObj;
    protected PathEntitySwimmer currentPath;
    protected double speed;
    private final IAttributeInstance pathSearchRange;
    private int totalTicks;
    private int ticksAtLastPos;
    private Vec3 lastPosCheck = Vec3.createVectorHelper(0.0, 0.0, 0.0);
    private float heightRequirement = 1.0F;
    private final PathFinderSwimmer pathFinder;

    public PathNavigateSwimmerJ(EntitySiren entitylivingIn, World worldIn) {
        this.theEntity = entitylivingIn;
        this.worldObj = worldIn;
        this.pathSearchRange = entitylivingIn.getEntityAttribute(SharedMonsterAttributes.followRange);
        this.pathFinder = this.getPathFinder();
    }

    protected PathFinderSwimmer getPathFinder() {
        return new PathFinderSwimmer(new SwimNodeProcessor());
    }

    public void setSpeed(double speedIn) {
        this.speed = speedIn;
    }

    public float getPathSearchRange() {
        return (float)this.pathSearchRange.getAttributeValue();
    }

    public final PathEntitySwimmer getPathToXYZ(double x, double y, double z) {
        return this.getPathToPos(new BlockPos(MathHelper1122.floor_double(x), (int)y, MathHelper1122.floor_double(z)));
    }

    public PathEntitySwimmer getPathToPos(BlockPos pos) {
        if (!this.canNavigate()) {
            return null;
        } else {
            float f = this.getPathSearchRange();
            this.worldObj.theProfiler.startSection("pathfind");
            BlockPos blockpos = new BlockPos(this.theEntity);
            int i = (int)(f + 8.0F);
            ChunkCache chunkcache = new ChunkCache(this.worldObj, blockpos.getX() - i, blockpos.getY() - i, blockpos.getZ() - i, blockpos.getX() + i, blockpos.getY() + i, blockpos.getZ() + i, 0);
            PathEntitySwimmer pathentity = this.pathFinder.createEntityPathTo(chunkcache, this.theEntity, pos, f);
            this.worldObj.theProfiler.endSection();
            return pathentity;
        }
    }

    public boolean tryMoveToXYZ(double x, double y, double z, double speedIn) {
        PathEntitySwimmer pathentity = this.getPathToXYZ((double)MathHelper1122.floor_double(x), (double)((int)y), (double)MathHelper1122.floor_double(z));
        return this.setPath(pathentity, speedIn);
    }

    public void setHeightRequirement(float jumpHeight) {
        this.heightRequirement = jumpHeight;
    }

    public PathEntitySwimmer getPathToEntityLiving(Entity entityIn) {
        if (!this.canNavigate()) {
            return null;
        } else {
            float f = this.getPathSearchRange();
            this.worldObj.theProfiler.startSection("pathfind");
            BlockPos blockpos = (new BlockPos(this.theEntity)).up();
            int i = (int)(f + 16.0F);
            ChunkCache chunkcache = new ChunkCache(this.worldObj, blockpos.getX() - i, blockpos.getY() - i, blockpos.getZ() - i, blockpos.getX() + i, blockpos.getY() + i, blockpos.getZ() + i, 0);
            PathEntitySwimmer pathentity = this.pathFinder.createEntityPathTo(chunkcache, this.theEntity, entityIn, f);
            this.worldObj.theProfiler.endSection();
            return pathentity;
        }
    }

    public boolean tryMoveToEntityLiving(Entity entityIn, double speedIn) {
        PathEntitySwimmer pathentity = this.getPathToEntityLiving(entityIn);
        return pathentity != null ? this.setPath(pathentity, speedIn) : false;
    }

    public boolean setPath(PathEntitySwimmer pathentityIn, double speedIn) {
        if (pathentityIn == null) {
            this.currentPath = null;
            return false;
        } else {
            if (!pathentityIn.isSamePath(this.currentPath)) {
                this.currentPath = pathentityIn;
            }

            this.removeSunnyPath();
            if (this.currentPath.getCurrentPathLength() == 0) {
                return false;
            } else {
                this.speed = speedIn;
                Vec3 vec3 = this.getEntityPosition();
                this.ticksAtLastPos = this.totalTicks;
                this.lastPosCheck = vec3;
                return true;
            }
        }
    }

    public PathEntitySwimmer getPath() {
        return this.currentPath;
    }

    public void onUpdateNavigation() {
        ++this.totalTicks;
        if (!this.noPath()) {
            Vec3 vec32;
            if (this.canNavigate()) {
                this.pathFollow();
            } else if (this.currentPath != null && this.currentPath.getCurrentPathIndex() < this.currentPath.getCurrentPathLength()) {
                vec32 = this.getEntityPosition();
                Vec3 vec31 = this.currentPath.getVectorFromIndex(this.theEntity, this.currentPath.getCurrentPathIndex());
                if (vec32.yCoord > vec31.yCoord && !this.theEntity.onGround && MathHelper1122.floor_double(vec32.xCoord) == MathHelper1122.floor_double(vec31.xCoord) && MathHelper1122.floor_double(vec32.zCoord) == MathHelper1122.floor_double(vec31.zCoord)) {
                    this.currentPath.setCurrentPathIndex(this.currentPath.getCurrentPathIndex() + 1);
                }
            }

            if (!this.noPath()) {
                vec32 = this.currentPath.getPosition(this.theEntity);
                if (vec32 != null) {
                    AxisAlignedBB axisalignedbb1 = AxisAlignedBB.getBoundingBox(vec32.xCoord, vec32.yCoord, vec32.zCoord, vec32.xCoord, vec32.yCoord, vec32.zCoord).expand(0.5, 0.5, 0.5);
                    List<AxisAlignedBB> list = this.worldObj.getCollidingBoundingBoxes(this.theEntity, axisalignedbb1.addCoord(0.0, -1.0, 0.0));
                    double d0 = -1.0;
                    axisalignedbb1 = axisalignedbb1.offset(0.0, 1.0, 0.0);

                    AxisAlignedBB axisalignedbb;
                    for(Iterator var6 = list.iterator(); var6.hasNext(); d0 = axisalignedbb.calculateYOffset(axisalignedbb1, d0)) {
                        axisalignedbb = (AxisAlignedBB)var6.next();
                    }

                    this.theEntity.moveHelper.setMoveTo(vec32.xCoord, vec32.yCoord + d0, vec32.zCoord, this.speed);
                }
            }
        }

    }

    protected void pathFollow() {
        Vec3 vec3 = this.getEntityPosition();
        float f = this.theEntity.width * this.theEntity.width;
        int i = 6;
        if (vec3.squareDistanceTo(this.currentPath.getVectorFromIndex(this.theEntity, this.currentPath.getCurrentPathIndex())) < (double)f) {
            this.currentPath.incrementPathIndex();
        }

        for(int j = Math.min(this.currentPath.getCurrentPathIndex() + i, this.currentPath.getCurrentPathLength() - 1); j > this.currentPath.getCurrentPathIndex(); --j) {
            Vec3 vec31 = this.currentPath.getVectorFromIndex(this.theEntity, j);
            if (vec31.squareDistanceTo(vec3) <= 36.0 && this.isDirectPathBetweenPoints(vec3, vec31, 0, 0, 0)) {
                this.currentPath.setCurrentPathIndex(j);
                break;
            }
        }

        this.checkForStuck(vec3);
    }

    protected void checkForStuck(Vec3 positionVec3) {
        if (this.totalTicks - this.ticksAtLastPos > 100) {
            if (positionVec3.squareDistanceTo(this.lastPosCheck) < 2.25) {
                this.clearPathEntity();
            }

            this.ticksAtLastPos = this.totalTicks;
            this.lastPosCheck = positionVec3;
        }

    }

    public boolean noPath() {
        return this.currentPath == null || this.currentPath.isFinished();
    }

    public void clearPathEntity() {
        this.currentPath = null;
    }

    protected Vec3 getEntityPosition() {
        return Vec3.createVectorHelper(this.theEntity.posX, this.theEntity.posY + (double)this.theEntity.height * 0.5, this.theEntity.posZ);
    }

    protected boolean canNavigate() {
        return this.isInLiquid();
    }

    protected boolean isInLiquid() {
        return this.theEntity.isInWater() || this.theEntity.handleLavaMovement();
    }

    protected void removeSunnyPath() {
    }

    protected boolean isDirectPathBetweenPoints(Vec3 posVec31, Vec3 posVec32, int sizeX, int sizeY, int sizeZ) {
        MovingObjectPosition movingobjectposition = this.worldObj.func_147447_a(posVec31, Vec3.createVectorHelper(posVec32.xCoord, posVec32.yCoord + (double)this.theEntity.height * 0.5, posVec32.zCoord), false, true, false);
        return movingobjectposition == null || movingobjectposition.typeOfHit == MovingObjectType.MISS;
    }
}
