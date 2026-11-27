//package com.example.examplemod.spells;
//
//import com.chocolate.chocolateQuest.magic.Elements;
//import com.chocolate.chocolateQuest.magic.SpellRepel;
//import electroblob.wizardry.EnumElement;
//import electroblob.wizardry.EnumSpellType;
//import electroblob.wizardry.EnumTier;
//import electroblob.wizardry.spell.Spell;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.item.EnumAction;
//import net.minecraft.item.ItemStack;
//import net.minecraft.world.World;
//
//public class JSpellRepel extends Spell {
//    public JSpellRepel() {
//        super(EnumTier.APPRENTICE, 150, EnumElement.EARTH, "repel", EnumSpellType.ATTACK, 400, EnumAction.none, false);
//    }
//
//    @Override
//    public boolean cast(World world, EntityPlayer entityPlayer, int i, float v, float v1, float v2, float v3) {
//        ItemStack itemStack = entityPlayer.getHeldItem();
//        SpellRepel spellRepel = new SpellRepel();
//        spellRepel.onShoot(entityPlayer, Elements.physic,itemStack,1);
//        return true;
//    }
//}
