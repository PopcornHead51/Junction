package com.example.examplemod.client;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.client.particle.EntitySpellParticleFX;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;


@SideOnly(Side.CLIENT)
public enum JParticle {



    SPORE(/*EntityBreakingFX.class, 0, 0, 0, ParticleArgs.VX_VY_VZ, Item.class, int.class*/) {
        private final ResourceLocation texture = new ResourceLocation("junction:textures/items/poisenspore.png");

    };

    private ParticleArgs args;


    private static final int REGULAR_ARG_NUM = 4;

    private Constructor<? extends EntityFX> constructor;


    private Class<?>[] additionalArgTypes;

    private boolean shouldAssignColor = false;

    private float r;

    private float g;

    private float b;







    protected Object[] getAdditionalArgs(World world, Object... data) {
        return new Object[0];
    }

    protected void onSpawn(EntityFX entityFX) {}

    public final void spawn(World world, double x, double y, double z) {
        spawn(world, x, y, z, 0, 0, 0, 1);
    }

    public final void spawn(World world, double x, double y, double z, double motionX, double motionY, double motionZ, float scale, Object... data) {
        Object[] arguments = getArguments(world, x, y, z, motionX, motionY, motionZ, scale, data);
        try {
            EntityFX entityFX = constructor.newInstance(arguments);
            if (shouldAssignColor) {
                entityFX.setRBGColorF(r, g, b);
            }
            onSpawn(entityFX);
            Minecraft.getMinecraft().effectRenderer.addEffect(entityFX);
        } catch (Exception e) {
            CrashReport crash = CrashReport.makeCrashReport(e, "Constructing EntityFX");
            CrashReportCategory categorySpawnArguments = crash.makeCategory("Spawn Arguments");
            categorySpawnArguments.addCrashSection("World", world);
            categorySpawnArguments.addCrashSection("X", x);
            categorySpawnArguments.addCrashSection("Y", y);
            categorySpawnArguments.addCrashSection("Z", z);
            categorySpawnArguments.addCrashSection("Motion X", motionX);
            categorySpawnArguments.addCrashSection("Motion Y", motionY);
            categorySpawnArguments.addCrashSection("Motion Z", motionZ);
            categorySpawnArguments.addCrashSection("Scale", scale);
            categorySpawnArguments.addCrashSection("Data", Arrays.deepToString(data));
            CrashReportCategory categoryBLParticle = crash.makeCategory("BLParticle");
            categoryBLParticle.addCrashSection("Constructor", constructor);
            categoryBLParticle.addCrashSection("Additional Arg Types", Arrays.toString(additionalArgTypes));
            CrashReportCategory categoryArguments = crash.makeCategory("Arguments");
            categoryArguments.addCrashSection("Arguments", Arrays.deepToString(arguments));
            throw new ReportedException(crash);
        }
    }

    private Object[] getArguments(World world, double x, double y, double z, double motionX, double motionY, double motionZ, float scale, Object... data) {
        Object[] particleArgs = args.getArguments(motionX, motionY, motionZ, scale);
        Object[] additionalArgs = getAdditionalArgs(world, data);
        Object[] arguments = new Object[REGULAR_ARG_NUM + args.getArgumentCount() + additionalArgs.length];
        arguments[0] = world;
        arguments[1] = x;
        arguments[2] = y;
        arguments[3] = z;
        System.arraycopy(particleArgs, 0, arguments, REGULAR_ARG_NUM, args.getArgumentCount());
        System.arraycopy(additionalArgs, 0, arguments, REGULAR_ARG_NUM + args.getArgumentCount(), additionalArgs.length);
        return arguments;
    }



}
