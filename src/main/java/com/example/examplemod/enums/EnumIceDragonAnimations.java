package com.example.examplemod.enums;

import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.entities.EntityIceDragon;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.ilexiconn.llibrary.client.model.tabula.TabulaModelHandler;

/**
 * 1.7.10 port of I&F EnumDragonAnimations (ice dragon subset).
 * Mirrors EnumFireDragonAnimations exactly but loads icedragon_*.tbl files
 * and stores IceAndFireTabulaModel<EntityIceDragon> instances.
 *
 * Extra ice-dragon poses vs fire dragon:
 *   - SWIM5, SWIMMING (ice dragons have a richer swim cycle)
 *   - BASE_MALE_ALT
 */
public enum EnumIceDragonAnimations {
    BASE_MALE       ("BaseMale"),
    BASE_MALE_ALT   ("BaseMaleAlt"),
    BASE_FEMALE     ("BaseFemale"),
    GROUND          ("Ground"),
    FLYING          ("Flying"),
    DIVING          ("Diving"),
    HOVERING        ("Hovering"),
    SITTING         ("Sitting"),
    SLEEPING        ("Sleeping"),
    DEAD            ("Dead"),
    SWIMMING        ("Swimming"),

    WALK1("Walk1"), WALK2("Walk2"), WALK3("Walk3"), WALK4("Walk4"),

    FLIGHT1("Flight1"), FLIGHT2("Flight2"), FLIGHT3("Flight3"),
    FLIGHT4("Flight4"), FLIGHT5("Flight5"), FLIGHT6("Flight6"),

    BITE1("Bite1"), BITE2("Bite2"), BITE3("Bite3"),
    GRAB1("Grab1"), GRAB2("Grab2"),
    GRAB_SHAKE1("GrabShake1"), GRAB_SHAKE2("GrabShake2"), GRAB_SHAKE3("GrabShake3"),
    TACKLE          ("AttackTackle"),
    STREAM_BREATH   ("AttackStreamBreath"),
    STREAM_CHARGE1  ("AttackStreamCharge1"),
    STREAM_CHARGE2  ("AttackStreamCharge2"),
    STREAM_CHARGE3  ("AttackStreamCharge3"),
    BLAST_BREATH    ("AttackBlastBreath"),
    BLAST_CHARGE1   ("AttackBlastCharge1"),
    BLAST_CHARGE2   ("AttackBlastCharge2"),
    BLAST_CHARGE3   ("AttackBlastCharge3"),

    ROAR1("Roar1"), ROAR2("Roar2"), ROAR3("Roar3"),
    EPIC_ROAR1("EpicRoar1"), EPIC_ROAR2("EpicRoar2"), EPIC_ROAR3("EpicRoar3"),

    TAIL1("Tail1"), TAIL2("Tail2"), TAIL3("Tail3"),
    WING_BLAST1("WingBlast1"), WING_BLAST2("WingBlast2"), WING_BLAST3("WingBlast3"),
    WING_BLAST4("WingBlast4"), WING_BLAST5("WingBlast5"), WING_BLAST6("WingBlast6"),
    WING_BLAST7("WingBlast7"),

    // Ice dragon has 5 swim poses (fire only has 4)
    SWIM1("Swim1"), SWIM2("Swim2"), SWIM3("Swim3"), SWIM4("Swim4"), SWIM5("Swim5");

    @SideOnly(Side.CLIENT)
    public IceAndFireTabulaModel<EntityIceDragon> icedragon_model;
    private final String fileSuffix;

    EnumIceDragonAnimations(String fileSuffix) {
        this.fileSuffix = fileSuffix;
    }

    @SideOnly(Side.CLIENT)
    public static void initializeIceDragonModels() {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
            for (EnumIceDragonAnimations animation : values()) {
                try {
                    animation.icedragon_model = new IceAndFireTabulaModel<EntityIceDragon>(
                            TabulaModelHandler.INSTANCE.loadTabulaModel(
                                    "/assets/examplemod/models/tabula/icedragon/icedragon_"
                                    + animation.fileSuffix));
                } catch (Exception e) {
                    System.out.println("[ExampleMod] Ice dragon model not found: icedragon_"
                            + animation.fileSuffix + ".tbl");
                }
            }
        }
    }
}
