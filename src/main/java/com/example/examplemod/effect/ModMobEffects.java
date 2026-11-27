package com.example.examplemod.effect;



import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;

public class ModMobEffects {
    public static final Potion CORRODED = new MobEffectCorroded();
//    public static final Potion SOILED = new MobEffectSoiled();
//    public static final Potion INFESTED = new MobEffectInfested().registerPotionAttributeModifier(SharedMonsterAttributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.1D, AttributeModifierOperation.MULTIPLY);
      public static final Potion FRAGILE = new MobEffectFragile();
//    public static final Potion FRAGILE_KING = new MobEffectFragileKing().registerPotionAttributeModifier(SharedMonsterAttributes.ATTACK_DAMAGE, "2ED903A6-66A0-4C50-8A9F-E5C125A84A98", -0.1D, AttributeModifierOperation.MULTIPLY);
public static final Potion FEAR = new MobEffectFear(); // Choose unused ID
//    public static final Potion THORNED = new MobEffectThorned();
//    public static final Potion IMMOLATION = new MobEffectImmolation();
//    public static final Potion CHARMING_PHEROMONE = new MobEffectCharmingPheromone();
//    public static final Potion FLOURISHED = new MobEffectFlourished();
//    public static final Potion VOID_DUST = new MobEffectVoidDust();
//    public static final Potion RAVENS_GRACE = new MobEffectRavensGrace();
}