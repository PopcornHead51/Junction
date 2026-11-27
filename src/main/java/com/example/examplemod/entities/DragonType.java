package com.example.examplemod.entities;



import net.minecraft.block.material.Material;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.init.Blocks;

import java.util.Random;

public class DragonType {

    public static final DragonType FIRE = new DragonType("fire");
    public static final DragonType ICE = new DragonType("ice").setPiscivore();
    public static final DragonType LIGHTNING = new DragonType("lightning");

    private String name;
    private boolean piscivore;

    public DragonType(String name) {
        this.name = name;
    }

    public static String getNameFromInt(int type){
        if(type == 2){
            return "lightning";
        } else if (type == 1){
            return "ice";
        } else {
            return "fire";
        }
    }

    public static int getIntFromType(DragonType type) {
        if(type == LIGHTNING) {
            return 2;
        } else if (type == ICE) {
            return 1;
        } else {
            return 0;
        }
    }

    public String getName() {
        return name;
    }

    public DragonType setName(String name) {
        this.name = name;
        return this;
    }

    public boolean isPiscivore() {
        return piscivore;
    }

    public DragonType setPiscivore(){
        piscivore = true;
        return this;
    }

    public void updateEggCondition(EntityDragonEgg egg) {
        Random rand = egg.getRNG();
        int x = (int)Math.floor(egg.posX);
        int y = (int)Math.floor(egg.posY);
        int z = (int)Math.floor(egg.posZ);

        if(this == FIRE){
            if(egg.worldObj.getBlock(x, y, z).getMaterial() == Material.fire) {
                egg.setDragonAge(egg.getDragonAge() + 1);
            }
            //if(egg.getDragonAge() > IceAndFire.CONFIG.dragonEggTime) {
                if(egg.getDragonAge() > 5) {

                    if(egg.worldObj.getBlock(x, y, z).getMaterial() == Material.fire) {
                    egg.worldObj.setBlockToAir(x, y, z);
                    EntityFireDragon dragon = new EntityFireDragon(egg.worldObj);
                    if (egg.hasCustomNameTag()) {
                        dragon.setCustomNameTag(egg.getCustomNameTag());
                    }
                    dragon.setVariant(egg.getType().ordinal());
                    dragon.setGender(rand.nextBoolean());
                    dragon.setPosition(x + 0.5, y + 1, z + 0.5);
                    dragon.setHunger(50);
                    if(!egg.worldObj.isRemote){
                        egg.worldObj.spawnEntityInWorld(dragon);
                    }
                    dragon.setTamed(true);
                    dragon.setOwnerId(egg.getOwnerId());
                    egg.worldObj.playSoundEffect(x, y, z, "fire.fire", 2.5F, 1.0F);
                  //  egg.worldObj.playSoundEffect(x, y, z, IafSoundRegistry.DRAGON_HATCH.getSoundName(), 2.5F, 1.0F);
                    egg.setDead();
                }
            }
        }

        if(this == ICE){
//            if(egg.worldObj.getBlock(x, y, z).getMaterial() == Material.water && rand.nextInt(500) == 0) {
//                egg.setDead();
//                egg.worldObj.setBlock(x, y, z, IafBlockRegistry.eggInIce);
//                egg.worldObj.playSoundEffect(x, y, z, "dig.glass", 2.5F, 1.0F);
//                if(egg.worldObj.getTileEntity(x, y, z) instanceof BlockEggInIce) {
//                    TileEntityEggInIce tile = (TileEntityEggInIce) egg.worldObj.getTileEntity(x, y, z);
//                    tile.type = egg.getType();
//                    tile.ownerUUID = egg.getOwnerId();
//                }
//            }
        }

        if(this == LIGHTNING){
            if(egg.worldObj.isRaining() && egg.worldObj.canBlockSeeTheSky(x, y + 1, z)) {
                egg.setDragonAge(egg.getDragonAge() + 1);
            }
            //if(egg.getDragonAge() > IceAndFire.CONFIG.dragonEggTime) {
                if(egg.getDragonAge() > 5) {

                    if(egg.worldObj.isRaining()) {
                    egg.worldObj.setBlockToAir(x, y, z);
                    EntityLightningDragon dragon = new EntityLightningDragon(egg.worldObj);
                    EntityLightningBolt bolt = new EntityLightningBolt(egg.worldObj, egg.posX, egg.posY, egg.posZ);
                        if (egg.hasCustomNameTag()) {
                        dragon.setCustomNameTag(egg.getCustomNameTag());
                    }
                    dragon.setVariant(egg.getType().ordinal() - 8);
                    dragon.setGender(rand.nextBoolean());
                    dragon.setPosition(x + 0.5, y + 1, z + 0.5);
                    dragon.setHunger(50);
                    if(!egg.worldObj.isRemote){
                        egg.worldObj.spawnEntityInWorld(dragon);
                        egg.worldObj.addWeatherEffect(bolt);
                    }
                    dragon.setTamed(true);
                    dragon.setOwnerId(egg.getOwnerId());
                    egg.worldObj.playSoundEffect(x, y, z, "ambient.weather.thunder", 2.5F, 1.0F);
                   // egg.worldObj.playSoundEffect(x, y, z, IafSoundRegistry.DRAGON_HATCH.getSoundName(), 2.5F, 1.0F);
                    egg.setDead();
                }
            }
        }
    }
}
