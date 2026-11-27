package com.example.examplemod.enums;


import com.example.examplemod.event.CQSlots;

public enum ArmorSlot {
    HELD(0),
    BOOTS(1),
    LEGS(2),
    CHEST(3),
    HELMET(4),
    LEFT_HAND(CQSlots.LEFT_HAND);   // ChocolateQuest-only slot

    public final int mcSlot;

    ArmorSlot(int mcSlot) {
        this.mcSlot = mcSlot;
    }
}