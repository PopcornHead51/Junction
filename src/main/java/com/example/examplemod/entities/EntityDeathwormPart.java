//package com.example.examplemod.entities;
//
//import java.util.List;
//
//import com.example.examplemod.message.MessageMultipartInteract;
//import com.example.examplemod.packed.ExampleMod;
//import net.ilexiconn.llibrary.server.entity.multipart.PartEntity;
//import net.minecraft.block.Block;
//import net.minecraft.entity.Entity;
//import net.minecraft.entity.EntityLivingBase;
//import net.minecraft.entity.passive.EntityAnimal;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.nbt.NBTTagCompound;
//import net.minecraft.util.AxisAlignedBB;
//import net.minecraft.util.DamageSource;
//import net.minecraft.util.MathHelper;
//import net.minecraft.world.World;
//
//import cpw.mods.fml.relauncher.Side;
//import cpw.mods.fml.relauncher.SideOnly;
//
//public class EntityDeathwormPart extends Entity {
//
//    EntityDeathWorm naga;
//    public int segment;
//
//    String texture;
//
//    //private int deathCounter;
//
//
//    public EntityDeathwormPart(EntityDeathWorm myNaga, int segNum) {
//        super(myNaga.func_82194_d());
//        // this.texture = TwilightForestMod.MODEL_DIR + "nagasegment.png";
//        setSize( 0.7F * myNaga.getScaleForAge(), 0.7F * myNaga.getScaleForAge());
//        //System.out.println(myNaga.getScaleForAge());
//        this.stepHeight = 2;
//        this.naga = myNaga;
//        this.segment = segNum;
//    }
//
//    @Override
//    public AxisAlignedBB getBoundingBox() {
//        return this.boundingBox;
//    }
//
//    public void setOwner(EntityDeathWorm owner) {
//        this.naga = owner;
//    }
//
//    /**
//     * When we're attacked transfer damage to the head. Segments only transfer 2/3 normal damage to the head. Segments
//     * do not transfer damage from fire, explosions or lava.
//     */
//    @Override
//    public boolean attackEntityFrom(DamageSource damagesource, float damage) {
//        //System.out.println("on my life");
//        if (naga != null) {
//            System.out.println(naga);
//            return naga.attackEntityFrom(damagesource, damage);
//        } else {
//            System.out.println("nulled");
//            return false;
//        }
//    }
//
//    /**
//     * Skip most of the living update things
//     */
//    @Override
//    public void onUpdate() {
//        super.onUpdate();
//
//        // remove if invalid
//        if (this.naga == null || this.naga.isDead || this.naga.shouldClear) {
//            this.setDead();
//        }
//
//        collideWithNearbyEntities();
//
//    }
//
//    public void remove(){
//        this.setDead();
//    }
//
//    protected void collideWithOthers() {
//        List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(
//                this,
//                this.boundingBox.expand(0.20000000298023224D, 0.0D, 0.20000000298023224D));
//
//        for (Entity entity : list) {
//            if (entity.canBePushed() && entity != this.naga) {
//            }
//        }
//    }
//
//    public void collideWithNearbyEntities() {
//        List<Entity> entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getBoundingBox().expand((double)0.2F, (double)0.0F, (double)0.2F));
//        entities.stream().filter((entity) -> entity != this.naga && !(entity instanceof PartEntity) && entity.canBePushed()).forEach((entity) -> entity.applyEntityCollision(this.naga));
//    }
//
//
//
//    /**
//     * Returns true if other Entities should be prevented from moving through this Entity.
//     */
//    public boolean canBeCollidedWith() {
//        return true;
//    }
//
//
//
//    public boolean isEntityEqual(Entity entity) {
//        return this == entity || this.naga == entity;
//    }
//
//    @Override
//    public boolean interactFirst(EntityPlayer player) {
//        if (worldObj.isRemote) {
//            ExampleMod.NETWORK_WRAPPER.sendToServer(new MessageMultipartInteract(this.naga.getEntityId(), 0));
//        }
//        return this.naga.interactFirst(player);
//    }
//
//    @Override
//    protected void entityInit() {}
//
//    @Override
//    protected void readEntityFromNBT(NBTTagCompound nbttagcompound) {}
//
//    @Override
//    protected void writeEntityToNBT(NBTTagCompound nbttagcompound) {}
//
//    /**
//     * Plays step sound at given x, y, z for the entity
//     */
//    protected void func_145780_a(int par1, int par2, int par3, Block par4) {}
//
//
//
//}
