//package com.example.examplemod.World;
//
//import java.util.Random;
//
//=
//
//import astrotibs.villagenames.igloo.utils.Rotation;
//import astrotibs.villagenames.prismarine.minecraft.IBlockState;
//import astrotibs.villagenames.utility.BlockPos;
//import net.minecraft.block.BlockLeaves;
//import net.minecraft.block.BlockLiquid;
//import net.minecraft.block.BlockLog;
//import net.minecraft.server.MinecraftServer;
//import net.minecraft.util.EnumFacing;
//import net.minecraft.util.ResourceLocation;
//
//import net.minecraft.world.World;
//import net.minecraft.world.gen.feature.WorldGenerator;
//
//
//public class WorldGenGorgonTemple extends WorldGenerator {
//
//    public EnumFacing facing;
//    private static final ResourceLocation STRUCTURE = new ResourceLocation(IceAndFire.MODID, "gorgon_temple");
//
//    public WorldGenGorgonTemple(EnumFacing facing) {
//        super(false);
//        this.facing = facing;
//    }
//
//    public static boolean isPartOfRuin(IBlockState state) {
//        return false;
//    }
//
//    public static Rotation getRotationFromFacing(EnumFacing facing) {
//        switch (facing) {
//            case EAST:
//                return Rotation.CLOCKWISE_90;
//            case SOUTH:
//                return Rotation.CLOCKWISE_180;
//            case WEST:
//                return Rotation.COUNTERCLOCKWISE_90;
//            default:
//                return Rotation.NONE;
//        }
//    }
//
//    public static BlockPos getGround(BlockPos pos, World world) {
//        return getGround(pos.getX(), pos.getZ(), world);
//    }
//
//    public static BlockPos getGround(int x, int z, World world) {
//        BlockPos skyPos = new BlockPos(x, world.getHeight(), z);
//        while ((!world.getBlockState(skyPos).isOpaqueCube() || canHeightSkipBlock(skyPos, world)) && skyPos.getY() > 1) {
//            skyPos = skyPos.down();
//        }
//        return skyPos;
//    }
//
//    private static boolean canHeightSkipBlock(BlockPos pos, World world) {
//        IBlockState state = world.getBlockState(pos);
//        return state.getBlock() instanceof BlockLog || state.getBlock() instanceof BlockLeaves || state.getBlock() instanceof BlockLiquid;
//    }
//
//    public boolean generate(World worldIn, Random rand, BlockPos position) {
//        position = position.add(rand.nextInt(8) - 4, 1, rand.nextInt(8) - 4);
//        MinecraftServer server = worldIn.getMinecraftServer();
//        BlockPos height = getGround(position, worldIn);
//        TemplateManager templateManager = worldIn.getSaveHandler().getStructureTemplateManager();
//        Template template = templateManager.getTemplate(server, STRUCTURE);
//        PlacementSettings settings = new PlacementSettings().setRotation(getRotationFromFacing(facing));
//        BlockPos pos = height.offset(facing, template.getSize().getZ() / 2).offset(facing.rotateYCCW(), template.getSize().getX() / 2);
//        if (checkIfCanGenAt(worldIn, pos, template.getSize().getX(), template.getSize().getZ(), facing)) {
//            template.addBlocksToWorld(worldIn, pos.down(10), new DreadRuinProcessor(position, settings, null), settings, 2);
//        }
//        return true;
//    }
//
//    public boolean checkIfCanGenAt(World world, BlockPos middle, int x, int z, EnumFacing facing) {
//        return !isPartOfRuin(world.getBlockState(middle.offset(facing, z / 2))) && !isPartOfRuin(world.getBlockState(middle.offset(facing.getOpposite(), z / 2))) &&
//                !isPartOfRuin(world.getBlockState(middle.offset(facing.rotateY(), x / 2))) && !isPartOfRuin(world.getBlockState(middle.offset(facing.rotateYCCW(), x / 2)));
//    }
//
//    @Override
//    public boolean generate(World p_76484_1_, Random p_76484_2_, int p_76484_3_, int p_76484_4_, int p_76484_5_) {
//        return false;
//    }
//}