package com.example.examplemod.enums;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityLightningDragon;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.client.model.tabula.TabulaModelHandler;

public enum EnumLightningDragonAnimations {
    BASE_MALE("BaseMale"), BASE_FEMALE("BaseFemale"),
    GROUND("Ground"), FLYING("Flying"), DIVING("Diving"), HOVERING("Hovering"),
    SITTING("Sitting"), SITTING_SHOULDER("SittingShoulder"),
    SLEEPING("Sleeping"), DEAD("Dead"), SWIMMING("Swimming"),

    WALK1("Walk1"), WALK2("Walk2"), WALK3("Walk3"), WALK4("Walk4"),

    FLIGHT1("Flight1"), FLIGHT2("Flight2"), FLIGHT3("Flight3"),
    FLIGHT4("Flight4"), FLIGHT5("Flight5"), FLIGHT6("Flight6"),

    BITE1("Bite1"), BITE2("Bite2"), BITE3("Bite3"),
    GRAB1("Grab1"), GRAB2("Grab2"),
    GRAB_SHAKE1("GrabShake1"), GRAB_SHAKE2("GrabShake2"), GRAB_SHAKE3("GrabShake3"),
    TACKLE("AttackTackle"),
    STREAM_BREATH("AttackStreamBreath"),
    STREAM_CHARGE1("AttackStreamCharge1"), STREAM_CHARGE2("AttackStreamCharge2"),
    STREAM_CHARGE3("AttackStreamCharge3"),
    BLAST_BREATH("AttackBlastBreath"),
    BLAST_CHARGE1("AttackBlastCharge1"), BLAST_CHARGE2("AttackBlastCharge2"),
    BLAST_CHARGE3("AttackBlastCharge3"),

    ROAR1("Roar1"), ROAR2("Roar2"), ROAR3("Roar3"),
    EPIC_ROAR1("EpicRoar1"), EPIC_ROAR2("EpicRoar2"), EPIC_ROAR3("EpicRoar3"),

    TAIL1("Tail1"), TAIL2("Tail2"), TAIL3("Tail3"),
    WING_BLAST1("WingBlast1"), WING_BLAST2("WingBlast2"), WING_BLAST3("WingBlast3"),
    WING_BLAST4("WingBlast4"), WING_BLAST5("WingBlast5"), WING_BLAST6("WingBlast6"),
    WING_BLAST7("WingBlast7"),

    SWIM1("Swim1"), SWIM2("Swim2"), SWIM3("Swim3"), SWIM4("Swim4"), SWIM5("Swim5");

    @SideOnly(Side.CLIENT)
    public IceAndFireTabulaModel<EntityLightningDragon> lightningdragon_model;
    private final String fileSuffix;

    EnumLightningDragonAnimations(String fileSuffix) { this.fileSuffix = fileSuffix; }

    @SideOnly(Side.CLIENT)
    public static void initializeLightningDragonModels() {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
            for (EnumLightningDragonAnimations animation : values()) {
                try {
                    animation.lightningdragon_model = new IceAndFireTabulaModel<EntityLightningDragon>(
                            TabulaModelHandler.INSTANCE.loadTabulaModel(
                                    "/assets/examplemod/models/tabula/lightningdragon/lightningdragon_"
                                    + animation.fileSuffix));
                } catch (Exception e) {
                    System.out.println("[ExampleMod] Lightning dragon model not found: lightningdragon_"
                            + animation.fileSuffix + ".tbl");
                }
            }
        }
    }
}
