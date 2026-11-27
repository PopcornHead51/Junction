package com.example.examplemod.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityVoidEye extends EntityMob implements IMob {

    private boolean isAgressive = false ;
    private int clientSideAttackTime;


    public EntityVoidEye(World world) {
        super(world);
        setSize(1,1);
        this.tasks.addTask(0, new EntityAIWander(this, 0.3));
        this.tasks.addTask(1, new EntityAILookIdle(this));
    }

    public boolean canSeeTarget() {

        return false ;

    }

    public int getAttackDuration()
    {
        return 75;
    }

    public EntityVoidEye(World world, double x, double y, double z){
        this(world) ;
        setPosition(x,y,z);

    }

    public float getAttackAnimationScale(float p_175477_1_)
    {
        return ((float)this.clientSideAttackTime + p_175477_1_) / (float)this.getAttackDuration();
    }




    @Override
    protected boolean isAIEnabled() {

        return true;

    }


    public EntityLivingBase getTargetedEntity() {
        return null;
    }

    public boolean hasTargetedEntity() {
        return true;
    }

//    @Override
//    public boolean isInRangeToRenderDist(double distance) {
//        if (super.isInRangeToRenderDist(distance)) {
//            return true;
//        } else if (entity instanceof EntityVoidEye) {
//            EntityVoidEye voidEye = (EntityVoidEye) entity;
//            if (voidEye.hasTargetedEntity()) {
//                EntityLivingBase target = voidEye.getTargetedEntity();
//                if (target != null) {
//                    Vec3 vec3d = getPosition(target, target.height * 0.5D, 1.0F);
//                    Vec3 vec3d1 = getPosition(voidEye, voidEye.getEyeHeight(), 1.0F);
//                    return camera.isBoundingBoxInFrustum(
//                            AxisAlignedBB.getBoundingBox(
//                                    vec3d1.xCoord, vec3d1.yCoord, vec3d1.zCoord,
//                                    vec3d.xCoord, vec3d.yCoord, vec3d.zCoord));
//                }
//            }
//        }
//        return false;
    }
