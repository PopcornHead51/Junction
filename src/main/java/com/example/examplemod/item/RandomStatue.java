package com.example.examplemod.item;

import ivorius.ivtoolkit.blocks.IvMultiBlockHelper;
import ivorius.ivtoolkit.blocks.IvTileEntityMultiBlock;
import ivorius.yegamolchattels.blocks.Statue;
import ivorius.yegamolchattels.blocks.TileEntityStatue;
import net.minecraft.block.Block;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class RandomStatue extends ItemBlock {

    private static final List<String> ENTITY_NAMES = Arrays.asList(
            "Pig",
            "Cow",
            "Zombie",
            "Skeleton",
            "Creeper"
    );

    private static final Random rand = new Random();
   // public int statueMaterial;

    public RandomStatue(Block block) {
        super(block);
        this.maxStackSize = 1;
   //     this.statueMaterial = material;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int blockSide, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;

        // Pick random entity
        String entityName = ENTITY_NAMES.get(rand.nextInt(ENTITY_NAMES.size()));
        EntityLivingBase statueEntity = (EntityLivingBase) EntityList.createEntityByName(entityName, world);
        if (statueEntity == null) return false;

        // Pick random rotation 0–359°
        int rotation = rand.nextInt(360);

        // Generate statue
        Statue statue = new Statue(statueEntity, new Statue.BlockFragment(net.minecraft.init.Blocks.stone, 0),
                rotation, statueEntity.rotationPitch, statueEntity.swingProgress, statueEntity.limbSwing);

        List<int[]> positions = getStatuePositions(statueEntity, rotation);
        IvMultiBlockHelper multiBlockHelper = new IvMultiBlockHelper();

        if (multiBlockHelper.beginPlacing(positions, world, x, y, z, blockSide, stack, player, this.field_150939_a, 0, rotation)) {
            for (int[] pos : multiBlockHelper) {
                IvTileEntityMultiBlock tileEntity = multiBlockHelper.placeBlock(pos);
                if (tileEntity instanceof TileEntityStatue && tileEntity.isParent()) {
                    TileEntityStatue tes = (TileEntityStatue) tileEntity;
                    tes.setStatue(statue);
                    tes.setStatueRotationYaw(rotation);
                }
            }
            --stack.stackSize;
        }

        return true;
    }

    public static List<int[]> getStatuePositions(Entity entity, int rotation) {
        int statueWidth = MathHelper.ceiling_float_int(entity.width);
        int statueHeight = MathHelper.ceiling_float_int(entity.height);
        return IvMultiBlockHelper.getRotatedPositions(rotation, statueWidth, statueHeight, statueWidth);
    }
}
