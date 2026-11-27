package com.example.examplemod.item;

import com.example.examplemod.entities.ExampleModCreatures;
import com.example.examplemod.entities.ExampleModEntityEggInfo;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Custom spawn egg item — direct port of TF ItemTFSpawnEgg.
 *
 * Uses ItemStack damage value as the mod-local entity ID, looked up via
 * ExampleModCreatures.entityEggs map. Completely bypasses vanilla EntityList
 * global IDs, so there is zero risk of ID conflicts with other mods.
 *
 * One instance of this item covers ALL mod entities with spawn eggs.
 * Registration: ExampleMod.spawnEggItem = new ItemExampleModSpawnEgg()
 */
public class ItemExampleModSpawnEgg extends ItemMonsterPlacer {

    public ItemExampleModSpawnEgg() {
        super();
        setHasSubtypes(true);
        setCreativeTab(ExampleMod.tabExampleMod);
        setUnlocalizedName("examplemod_spawn_egg");
    }

    // ── Colour ───────────────────────────────────────────────────────────

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        ExampleModEntityEggInfo info = ExampleModCreatures.entityEggs.get(stack.getItemDamage());
        if (info == null) return 0xFFFFFF;
        return pass == 0 ? info.primaryColor : info.secondaryColor;
    }

    // ── Display name ─────────────────────────────────────────────────────

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemStackDisplayName(ItemStack stack) {
        String prefix = StatCollector.translateToLocal(getUnlocalizedName() + ".name").trim();
        String entityName = ExampleModCreatures.getStringFromID(stack.getItemDamage());
        if (entityName != null) {
            // Look for translation key "entity.examplemod.EntityFoo.name" first,
            // fall back to raw name
            String key = "entity.examplemod." + entityName + ".name";
            String translated = StatCollector.translateToLocal(key);
            prefix = prefix + " " + (translated.equals(key) ? entityName : translated);
        }
        return prefix;
    }

    // ── Placement (right-click on ground) ─────────────────────────────

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world,
                             int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;

        Block block = world.getBlock(x, y, z);
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];

        double yOffset = 0.0;
        if (side == 1 && (block == Blocks.fence || block == Blocks.nether_brick_fence)) {
            yOffset = 0.5;
        }

        Entity entity = spawnCreature(world, stack.getItemDamage(),
                x + 0.5, y + yOffset, z + 0.5);

        if (entity != null) {
            if (entity instanceof EntityLiving && stack.hasDisplayName()) {
                ((EntityLiving) entity).setCustomNameTag(stack.getDisplayName());
            }
            if (!player.capabilities.isCreativeMode) {
                stack.stackSize--;
            }
        }
        return true;
    }

    /**
     * Spawn the entity corresponding to the given mod-local ID.
     * Mirrors TFCreatures.spawnCreature().
     */
    public static Entity spawnCreature(World world, int modLocalID, double x, double y, double z) {
        if (!ExampleModCreatures.entityEggs.containsKey(modLocalID)) return null;

        Entity entity = ExampleModCreatures.createEntityByID(modLocalID, world);
        if (entity instanceof EntityLivingBase) {
            EntityLiving living = (EntityLiving) entity;
            entity.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360F, 0F);
            living.onSpawnWithEgg(null);
            world.spawnEntityInWorld(entity);
            living.playLivingSound();
        }
        return entity;
    }

    // ── Creative tab subitem list ─────────────────────────────────────

    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (ExampleModEntityEggInfo info : ExampleModCreatures.entityEggs.values()) {
            list.add(new ItemStack(item, 1, info.spawnedID));
        }
    }

    // ── Icons — reuse vanilla egg sprites ────────────────────────────

    @Override
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return Items.spawn_egg.getIconFromDamageForRenderPass(damage, pass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        // intentionally empty — reuse vanilla egg texture
    }
}
