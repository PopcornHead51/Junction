package com.example.examplemod.item;

import com.example.examplemod.entities.EntityStoneStatue;
import com.example.examplemod.entities.ai.StatueCreator;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class TestStatueSpawner extends Item {

    public TestStatueSpawner() {
        this.setMaxStackSize(1);
        this.setUnlocalizedName("testStatueSpawner");
        this.setTextureName("minecraft:stick");
        this.setCreativeTab(ExampleMod.tabExampleMod);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        World world = player.worldObj;
        System.out.println("[TestStatueSpawner] itemInteractionForEntity called."
                + " isRemote=" + world.isRemote
                + " target=" + target.getClass().getSimpleName()
                + " pos=(" + target.posX + "," + target.posY + "," + target.posZ + ")");

        if (world.isRemote) {
            System.out.println("[TestStatueSpawner] Client side — skipping");
            return false;
        }

        // ── Direct spawn test (bypasses StatueCreator) ────────────────
        // Spawn a statue manually so we can verify the entity itself works
        // before worrying about anything else.
        System.out.println("[TestStatueSpawner] Constructing EntityStoneStatue...");
        EntityStoneStatue statue = new EntityStoneStatue(world);

        System.out.println("[TestStatueSpawner] Calling captureFrom...");
        statue.captureFrom(target);
        System.out.println("[TestStatueSpawner] captureFrom done."
                + " typeName=" + statue.entityTypeName
                + " playerName=" + statue.playerName
                + " yaw=" + statue.statueYaw);

        statue.setLocationAndAngles(
                target.posX, target.posY, target.posZ,
                target.rotationYaw, target.rotationPitch);
        statue.rotationYawHead  = target.rotationYawHead;
        statue.renderYawOffset  = target.renderYawOffset;

        System.out.println("[TestStatueSpawner] About to call spawnEntityInWorld at ("
                + statue.posX + "," + statue.posY + "," + statue.posZ + ")"
                + " worldProvider=" + world.provider.getClass().getSimpleName()
                + " isRemote=" + world.isRemote);

        boolean spawned = world.spawnEntityInWorld(statue);

        System.out.println("[TestStatueSpawner] spawnEntityInWorld=" + spawned
                + " entityId=" + statue.getEntityId()
                + " isDead=" + statue.isDead
                + " addedToChunk=" + statue.addedToChunk);

        // Check if the entity is actually in the world's loaded entity list
        boolean foundInWorld = false;
        for (Object e : world.loadedEntityList) {
            if (e == statue) { foundInWorld = true; break; }
        }
        System.out.println("[TestStatueSpawner] Found in world.loadedEntityList: " + foundInWorld);

        // ── Also test via StatueCreator ────────────────────────────────
        System.out.println("[TestStatueSpawner] Now testing via StatueCreator (will kill target)...");
        StatueCreator creator = new StatueCreator(target);
        System.out.println("[TestStatueSpawner] StatueCreator.isSuccess()=" + creator.isSuccess());

        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return stack;
    }
}