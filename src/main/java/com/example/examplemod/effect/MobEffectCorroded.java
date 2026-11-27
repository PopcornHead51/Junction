package com.example.examplemod.effect;

public class MobEffectCorroded extends MobEffectMod {

    public MobEffectCorroded() {
        super(24,"corroded", true, 36, 7, 7);
    }

    @Override
    public boolean isReady(int duration, int amplifier)
    {
        return true;
    }

}