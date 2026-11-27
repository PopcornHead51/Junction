package com.example.examplemod.proxy;


import com.chocolate.chocolateQuest.ChocolateQuest;
import com.chocolate.chocolateQuest.client.itemsRender.RenderItemTwoHandedSword;
import com.example.examplemod.Rendering.Entity.ModelBoneWorm ;
import com.example.examplemod.Rendering.Entity.*;
import com.example.examplemod.Rendering.Entity.util.IceAndFireTabulaModel;
import com.example.examplemod.Rendering.Item.*;
import com.example.examplemod.Rendering.Entity.RenderSeaSerpent;
import com.example.examplemod.Rendering.armor.ModelDeathWormArmor;
import com.example.examplemod.Rendering.armor.ModelTrollArmor;
import com.example.examplemod.Rendering.tile.TileEntityCyclopsSkullRenderer;
import com.example.examplemod.entities.*;
import com.example.examplemod.entities.naga.EntityTFNaga;
import com.example.examplemod.entities.naga.EntityTFNagaSegment;
import com.example.examplemod.entities.worm.EntityWormLaser;
import com.example.examplemod.entities.worm.EntityWormSegment;
import com.example.examplemod.enums.EnumSeaSerpentAnimations;
import com.example.examplemod.enums.EnumTroll;
import com.example.examplemod.event.SirenOverlayRenderer;
import com.example.examplemod.packed.ExampleMod ;
import com.example.examplemod.tileentity.TileEntityCyclopsSkull;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import com.example.examplemod.Rendering.Block.IceSpikeRenderer;
import cpw.mods.fml.common.registry.EntityRegistry;
//import fossilsarcheology.client.model.prehistoric.ModelTyrannosaurus;
//import fossilsarcheology.client.render.entity.RenderPrehistoric;
//import fossilsarcheology.server.entity.mob.EntityTyrannosaurus;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
//import fossilsarcheology.client.model.prehistoric.ModelTyrannosaurus;
//import fossilsarcheology.client.render.entity.RenderPrehistoric;
import iDiamondhunter.morebows.ModRenderer;
import net.ilexiconn.llibrary.client.model.tabula.TabulaModelHandler;
import net.ilexiconn.llibrary.client.render.entity.PartRenderer;
import net.ilexiconn.llibrary.server.entity.multipart.PartEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.entity.RenderZombie;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import java.io.IOException;

public class ClientProxy extends CommonProxy {

    int modEntityID ;

    // Dragon scale armor models — one instance PER SLOT so showModel flags
    // are pre-configured at construction and never share state between slots.
    // Fire (armorType: 0=helm,1=chest,2=legs,3=boots)
    private static final com.example.examplemod.Rendering.armor.ModelFireDragonArmor
            FIRE_ARM_HELMET    = configureArmorModel(new com.example.examplemod.Rendering.armor.ModelFireDragonArmor(0.5F, false), 0);
    private static final com.example.examplemod.Rendering.armor.ModelFireDragonArmor
            FIRE_ARM_CHEST     = configureArmorModel(new com.example.examplemod.Rendering.armor.ModelFireDragonArmor(0.5F, false), 1);
    private static final com.example.examplemod.Rendering.armor.ModelFireDragonArmor
            FIRE_ARM_LEGS      = configureArmorModel(new com.example.examplemod.Rendering.armor.ModelFireDragonArmor(0.2F, true),  2);
    private static final com.example.examplemod.Rendering.armor.ModelFireDragonArmor
            FIRE_ARM_BOOTS     = configureArmorModel(new com.example.examplemod.Rendering.armor.ModelFireDragonArmor(0.5F, false), 3);
    // Lightning
    private static final com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor
            LG_ARM_HELMET  = configureArmorModel(new com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor(0.5F, false), 0);
    private static final com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor
            LG_ARM_CHEST   = configureArmorModel(new com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor(0.5F, false), 1);
    private static final com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor
            LG_ARM_LEGS    = configureArmorModel(new com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor(0.2F, true),  2);
    private static final com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor
            LG_ARM_BOOTS   = configureArmorModel(new com.example.examplemod.Rendering.Entity.ModelLightningDragonArmor(0.5F, false), 3);
    private static final ModelTrollArmor TROLL_ARMOR_MODEL = new ModelTrollArmor(0.75F);
    private static final ModelTrollArmor TROLL_ARMOR_MODEL_LEGS = new ModelTrollArmor(0.35F);
    private static final ModelDeathWormArmor DEATHWORM_ARMOR_MODEL = new ModelDeathWormArmor(0.5F);
    private static final ModelDeathWormArmor DEATHWORM_ARMOR_MODEL_LEGS = new ModelDeathWormArmor(0.2F);
    public IceAndFireTabulaModel<EntitySeaSerpent> SEA_SERPENT_MODEL;



    /** Pre-configure showModel flags on an armor model so each slot instance
     *  renders only its own parts. armorType: 0=helm,1=chest,2=legs,3=boots. */
    @SuppressWarnings("unchecked")
    private static <T extends net.minecraft.client.model.ModelBiped> T configureArmorModel(T model, int armorType) {
        model.bipedHead.showModel     = armorType == 0;
        model.bipedHeadwear.showModel = armorType == 0;
        model.bipedBody.showModel     = armorType == 1 || armorType == 2;
        model.bipedRightArm.showModel = armorType == 1;
        model.bipedLeftArm.showModel  = armorType == 1;
        model.bipedRightLeg.showModel = armorType == 2 || armorType == 3;
        model.bipedLeftLeg.showModel  = armorType == 2 || armorType == 3;
        return model;
    }

    @SideOnly(Side.CLIENT)



    public Object getArmorModel(int armorId) {

        // armorId encodes: base + armorType (0=helm,1=chest,2=legs,3=boots)
        // fire base=0, ice base=8, lightning base=16
        switch (armorId) {
            // Fire
            case 0:  return FIRE_ARM_HELMET;
            case 1:  return FIRE_ARM_CHEST;
            case 2:  return FIRE_ARM_LEGS;
            case 3:  return FIRE_ARM_BOOTS;
            // Ice (shares fire model until dedicated ice model is added)
            case 8:  return FIRE_ARM_HELMET;
            case 9:  return FIRE_ARM_CHEST;
            case 10: return FIRE_ARM_LEGS;
            case 11: return FIRE_ARM_BOOTS;
            // Lightning
            case 16: return LG_ARM_HELMET;
            case 17: return LG_ARM_CHEST;
            case 18: return LG_ARM_LEGS;
            case 19: return LG_ARM_BOOTS;
            case 4:
                return DEATHWORM_ARMOR_MODEL;
            case 5:
                return DEATHWORM_ARMOR_MODEL_LEGS;
            case 6:
                return TROLL_ARMOR_MODEL;
            case 7:
                return TROLL_ARMOR_MODEL_LEGS;
//            case 8:
//                return TIDE_ARMOR_MODEL;
//            case 9:
//                return TIDE_ARMOR_MODEL_LEGS;
//            case 10:
//                return DRAGONSTEEL_FIRE_ARMOR_MODEL;
//            case 11:
//                return DRAGONSTEEL_FIRE_ARMOR_MODEL_LEGS;
//            case 12:
//                return DRAGONSTEEL_ICE_ARMOR_MODEL;
//            case 13:
//                return DRAGONSTEEL_ICE_ARMOR_MODEL_LEGS;
//            case 18:
//                return DRAGONSTEEL_LIGHTNING_ARMOR_MODEL;
//            case 19:
//                return DRAGONSTEEL_LIGHTNING_ARMOR_MODEL_LEGS;
//            case 14:
//                return SILVER_ARMOR_MODEL;
//            case 15:
//                return SILVER_ARMOR_MODEL_LEGS;
//            case 20:
//                return COPPER_ARMOR_MODEL;
//            case 21:
//                return COPPER_ARMOR_MODEL_LEGS;
        }
        return null;
    }

    /** UUIDs being rendered inside the dragon layer; their normal render is cancelled. */
    public static final java.util.List<java.util.UUID> currentDragonRiders = new java.util.ArrayList<>();
    public static boolean dragonRiderMethodsDumped = false;

    @Override
    public void registerRenderers() {

        // Ice spike block renderer
        IceSpikeRenderer iceSpikeRenderer = new IceSpikeRenderer(
                RenderingRegistry.getNextAvailableRenderId());
        RenderingRegistry.registerBlockHandler(iceSpikeRenderer);
        //com.example.examplemod.block.BlockIceSpikes.RENDER_ID = iceSpikeRenderer.getRenderId();

        EnumSeaSerpentAnimations.initializeSerpentModels();

        try {
            this.SEA_SERPENT_MODEL = new IceAndFireTabulaModel<EntitySeaSerpent>(TabulaModelHandler.INSTANCE.loadTabulaModel("/assets/iceandfire/models/tabula/seaserpent/seaserpent"), new SeaSerpentTabulaModelAnimator());
        } catch (IOException e) {
            e.printStackTrace();
        }



        MinecraftForge.EVENT_BUS.register(new SirenOverlayRenderer());


        Minecraft mc = FMLClientHandler.instance().getClient();

        RenderingRegistry.registerEntityRenderingHandler(EntityHuman.class, new RenderBrotha(new ModelBiped(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityFoglet.class, new RenderFoglet(new ModelFoglet(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityGolin.class, new RenderGoblin(new ModelGoblin(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityWendigo.class, new RenderWendigo(new ModelWendigo(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityTrollager.class, new RenderTrollager(new ModelTrollager(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityVoidEye.class, new RenderVoidEye());

        RenderingRegistry.registerEntityRenderingHandler(EntityLilSludge.class, new RenderLilSludge(new ModelLilSludge(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntitySludgeLord.class, new RenderSludgeLord(new ModelSludgeLord(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityUndertaker.class, new RenderUndertaker(new ModelUndertaker(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityBoneWorm.class, new RenderBoneWorm(new ModelBoneWorm(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityUnburied.class, new RenderUnburied(new ModelUnburied(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityDemonEye.class, new RenderDemonEye(new ModelDemonEye(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityScarecrow.class, new RenderScarecrow(new ModelScarecrow(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityBanshee.class, new RenderBanshee(new ModelBanshee(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityAvaton.class, new RenderAvaton(new ModelAvaton(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityPingu.class, new RenderPingu(new ModelPingu(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntitySeaHag.class, new RenderSeaHag(new ModelBanshee(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityYeti.class, new RenderYeti(new ModelYeti(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityGorilla.class, new RenderGorilla(new ModelGorilla(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityWeta.class, new RenderWeta(new ModelWeta(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityCactyrant.class, new RenderCactyrant(new ModelCactyrant(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityImp.class, new RenderImp(new ModelImp(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityTarantulaHawk.class, new RenderTarantulaHawk(new ModelTarantulaHawk(), 1));

        RenderingRegistry.registerEntityRenderingHandler(EntityDeathWorm.class, new RenderDeathWorm(new ModelDeathWorm()));
        //  RenderingRegistry.registerEntityRenderingHandler(EntityBoneDino.class, new RenderPrehistoric(new ModelTyrannosaurus()));
//        RenderingRegistry.registerEntityRenderingHandler(EntityTyrannosaurus.class, new RenderPrehistoric(new ModelTyrannosaurus()));
        RenderingRegistry.registerEntityRenderingHandler(EntityGorgon.class, new RenderGorgon(new ModelGorgon()));

        RenderingRegistry.registerEntityRenderingHandler(EntityTroll.class, new RenderTroll());

        RenderingRegistry.registerEntityRenderingHandler(EntityEoC.class, new RenderEoC(new MergedModel(),1));

        RenderingRegistry.registerEntityRenderingHandler(EntityCyclops.class, new RenderCyclops(new ModelCyclops(),1));

        // RenderingRegistry.registerEntityRenderingHandler(EntityCyclopsEye.class,new RenderEye(new ModelEye(),0));

        RenderingRegistry.registerEntityRenderingHandler(EntityDeathWormEgg.class, new RenderSnowball(ExampleMod.itemDeathwormEgg));

        RenderingRegistry.registerEntityRenderingHandler(EntityHippocampus.class, new RenderHippocampus());

        RenderingRegistry.registerEntityRenderingHandler(EntityHydra.class, new RenderHydra());

        RenderingRegistry.registerEntityRenderingHandler(EntitySiren.class, new RenderSiren(new ModelSiren()));

        RenderingRegistry.registerEntityRenderingHandler(EntityMobSkull.class, new RenderMobSkull());

        RenderingRegistry.registerEntityRenderingHandler(EntityStoneStatue.class, new RenderStoneStatue(new net.minecraft.client.model.ModelBiped(0F, 0F, 64, 32)));

        RenderingRegistry.registerEntityRenderingHandler(EntityMultipart.class,new PartRenderer());

        RenderingRegistry.registerEntityRenderingHandler(EntityMultipartTestMob.class, new RenderTestMob());

        RenderingRegistry.registerEntityRenderingHandler(EntityMultipartPart.class, new RenderTestMob());

        RenderingRegistry.registerEntityRenderingHandler(EntityTFNaga.class, new RenderTestMob());

        RenderingRegistry.registerEntityRenderingHandler(EntityTFNagaSegment.class,new RenderTest());

        RenderingRegistry.registerEntityRenderingHandler(EntitySeaSerpent.class, new RenderSeaSerpent(SEA_SERPENT_MODEL));

        RenderingRegistry.registerEntityRenderingHandler(EntityWormSegment.class, new RenderWormSegment());

        RenderingRegistry.registerEntityRenderingHandler(EntityMiniWorm.class, new RenderMiniWorm());

        RenderingRegistry.registerEntityRenderingHandler(
                EntityWormLaser.class, new RenderWormLaser());

        // RenderingRegistry.registerEntityRenderingHandler(EntityMegalodon.class, new RenderPrehistoric(new ModelMegalodon()));

        RenderingRegistry.registerEntityRenderingHandler(EntityHippogryph.class, new RenderHippogryph());
        // Must initialize tabula models before constructing RenderFireDragon
        com.example.examplemod.enums.EnumFireDragonAnimations.initializeFireDragonModels();
        com.example.examplemod.enums.EnumIceDragonAnimations.initializeIceDragonModels();
        com.example.examplemod.enums.EnumLightningDragonAnimations.initializeLightningDragonModels();
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityFireDragon.class, new com.example.examplemod.Rendering.Entity.RenderFireDragon());
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityDragonFireCharge.class, new com.example.examplemod.Rendering.Entity.RenderDragonFireCharge());
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityDragonSkull.class, new com.example.examplemod.Rendering.Entity.RenderDragonSkull());
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityFireDragonEgg.class, new com.example.examplemod.Rendering.Entity.RenderFireDragonEgg());
        // Lightning dragon renderers
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityLightningDragon.class, new com.example.examplemod.Rendering.Entity.RenderLightningDragon());
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityDragonLightningCharge.class, new com.example.examplemod.Rendering.Entity.RenderDragonLightningCharge());
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityDragonLightningBolt.class, new com.example.examplemod.Rendering.Entity.RenderDragonLightningBolt());
        // Ice dragon renderers
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityIceDragon.class, new com.example.examplemod.Rendering.Entity.RenderIceDragon());
        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityDragonIceCharge.class, new com.example.examplemod.Rendering.Entity.RenderDragonFireCharge(false));

        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityBlackFrostDragon.class, new com.example.examplemod.Rendering.Entity.RenderBlackFrostDragon());

        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntityDragonBreath.class, new net.ilexiconn.llibrary.client.render.entity.PartRenderer());

        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.EntitySeaSerpentBubble.class, new net.ilexiconn.llibrary.client.render.entity.PartRenderer());

        RenderingRegistry.registerEntityRenderingHandler(com.example.examplemod.entities.worm.EntityWyrmSpit.class, new net.ilexiconn.llibrary.client.render.entity.PartRenderer());

        // RenderingRegistry.registerEntityRenderingHandler(EntityTFNagaSegment.class, new RenderTestMob());


        //RenderingRegistry.registerEntityRenderingHandler(EntityMultipartTestMob.class, new RenderTestMob());



        //    ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDummyGorgonHead.class, new RenderGorgonHead(true));

//        ItemBlock gorgonItem = (ItemBlock) ExampleMod.gorgonHead; // Adjust this reference accordingly
        MinecraftForgeClient.registerItemRenderer(ExampleMod.gorgonHead, new DummyGorgonHeadItemRenderer());
        // Dragon skull item renderers — one per type so correct model/texture is used
//        if (ExampleMod.itemFireDragonSkull != null)
//            MinecraftForgeClient.registerItemRenderer(ExampleMod.itemFireDragonSkull,
//                    new com.example.examplemod.Rendering.Item.ItemDragonSkullRenderer(0));
//        if (ExampleMod.itemIceDragonSkull != null)
//            MinecraftForgeClient.registerItemRenderer(ExampleMod.itemIceDragonSkull,
//                    new com.example.examplemod.Rendering.Item.ItemDragonSkullRenderer(1));
//        if (ExampleMod.itemLightningDragonSkull != null)
//            MinecraftForgeClient.registerItemRenderer(ExampleMod.itemLightningDragonSkull,
//                    new com.example.examplemod.Rendering.Item.ItemDragonSkullRenderer(2));

        for (EnumTroll.Weapon weapon : EnumTroll.Weapon.values()) {
            MinecraftForgeClient.registerItemRenderer(weapon.item, new RenderTrollWeapon());
        }

        MinecraftForgeClient.registerItemRenderer(ExampleMod.hotKnife, new RenderBig(mc.gameSettings, mc.getTextureManager()));

        MinecraftForgeClient.registerItemRenderer(ExampleMod.stopSign, new RenderSign(mc.gameSettings, mc.getTextureManager()));

        //MinecraftForgeClient.registerItemRenderer(ExampleMod.WormSummon, new RenderIdol(mc.gameSettings, mc.getTextureManager()));

        mods.battlegear2.client.renderer.ShieldRenderer shieldRenderer =
                new mods.battlegear2.client.renderer.ShieldRenderer();
        ShieldRendererMetallurgy shieldRendererMetallurgy = new ShieldRendererMetallurgy();

        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldCopper, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldPrometheum, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldBrass, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldBronze, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldHepatizon, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldSilver, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldMidasium, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldElectrum, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldAngmallen, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldDamascussteel, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldSteel, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldIgnatius, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldDeepiron, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldAstralsilver, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldCarmot, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldPlatinum, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldBlacksteel, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldShadowiron, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldOureclase, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldCeruclase, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldShadowsteel, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldOrichalcum, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldVyroxeres, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldVulcanite, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldMithril, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldEximite, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldKalendrite, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldQuicksilver, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldHaderoth, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldAmordrine, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldDesichalkos, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldInolashite, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldAdamantine, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldAtlarus, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldCelenegil, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldSanguinite, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldTartarite, shieldRendererMetallurgy);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldChainmail, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldDragonscale, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldExoskeleton, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldJade, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldReinforcedexo, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldBone, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldSyrmorite, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldValonite, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldEfrine, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldNetherite, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldZanite, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldArkenium, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldGravitite, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldNeptune, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldPhoenix, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldObsidian, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldContinuum, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldValkyrie, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldElysian, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldDivineral, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldIronwood, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldNagascale, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldYeti, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldKnightly, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldFiery, shieldRenderer);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shieldTfdragon, shieldRenderer);

        //MinecraftForgeClient.registerItemRenderer(ExampleMod.WormSword, new RenderSign(mc.gameSettings, mc.getTextureManager()));


        RenderItemTwoHandedSword riths = new RenderItemTwoHandedSword();
        MinecraftForgeClient.registerItemRenderer(ExampleMod.WormSword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemCopperbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDeepIronbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDesichalkosbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemBrassbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemBronzebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemElectrumbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemPrometheumbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemHaderothbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemQuicksilverbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemSilverbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemSteelbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDamascusSteelbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemAngmallenbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemHepatizonbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemInolashitebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemAmordrinebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemMithrilbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemAdamantinebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemAtlarusbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemShadowSteelbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemBlacksteelbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemTartaritebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemVulcanitebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemCelenegilbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemSanguinitebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemKalendritebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemVyroxeresbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemCeruclasebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemOureclasebigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemOrichalcumbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemIgnatiusbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemMidasiumbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemCarmotbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemAstralSilverbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemPlatinumbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemShadowIronbigsword, riths);
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemEximitebigsword, riths);


        MinecraftForgeClient.registerItemRenderer(ExampleMod.adamantineBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.amordrineBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.angmallenBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.astralSilverBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.atlarusBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.blackSteelBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.brassBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.bronzeBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.carmotBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.celenegilBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.ceruclaseBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.copperBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.damascusSteelBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.deepIronBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.desichalkosBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.electrumBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.eximiteBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.haderothBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.hepatizonBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.ignatiusBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.inolashiteBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.kalendriteBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.midasiumBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.mithrilBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.orichalcumBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.oureclaseBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.platinumBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.prometheumBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.quicksilverBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.sanguiniteBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shadowIronBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.shadowSteelBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.silverBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.steelBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.tartariteBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.vulcaniteBow, new ModRenderer());
        MinecraftForgeClient.registerItemRenderer(ExampleMod.vyroxeresBow, new ModRenderer());

        // ── Dragon bone tools & bow ──────────────────────────────────────
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDragonboneSword,     new RenderSign(mc.gameSettings, mc.getTextureManager()));
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDragonboneFireSword, new RenderSign(mc.gameSettings, mc.getTextureManager()));
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDragonbonePickaxe,   new RenderSign(mc.gameSettings, mc.getTextureManager()));
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDragonboneAxe,       new RenderSign(mc.gameSettings, mc.getTextureManager()));
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDragonboneShovel,    new RenderSign(mc.gameSettings, mc.getTextureManager()));
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDragonboneHoe,       new RenderSign(mc.gameSettings, mc.getTextureManager()));
        MinecraftForgeClient.registerItemRenderer(ExampleMod.itemDragonboneBow,       new ModRenderer());

        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCyclopsSkull.class, new TileEntityCyclopsSkullRenderer());

        // NO-OP
    }

    public void registerEntities() {

        modEntityID = 1;  // mod-local ID — unique within this mod only


// Registrations with color logic
        registerEntity(EntityHuman.class, "EntityBrotha", modEntityID++, 80, 1, true, false, 0, 0);
// Goblin: classic green skin tone — use “goblin green” #76ff7a :contentReference[oaicite:0]{index=0}
        registerEntity(EntityGolin.class, "EntityGoblin", modEntityID++, 80, 1, true, true, 0x76FF7A, 0x11BB33);
// Wendigo: according to legend, pale / ashen flesh :contentReference[oaicite:1]{index=1}
        registerEntity(EntityWendigo.class, "EntityWendigo", modEntityID++, 80, 1, true, true, 0xC0C0C0, 0xA9A9A9);
// Trollager: earthy, dirty / mossy green — pick a dark green
        registerEntity(EntityTrollager.class, "EntityTrollager", modEntityID++, 80, 1, true, true, 0x2E8B57, 0x556B2F);
// VoidEye: probably dark, shadowy / purple-black vibe
        registerEntity(EntityVoidEye.class, "EntityVoidEye", modEntityID++, 80, 1, true, true, 0x2C003E, 0x45006B);
// LilSludge: slime / sludge — greenish-brown goo
        registerEntity(EntityLilSludge.class, "EntityLilSludge", modEntityID++, 80, 1, true, true, 0x6B8E23, 0x556B2F);
// SludgeLord: same sludge family but darker
        registerEntity(EntitySludgeLord.class, "EntitySludgeLord", modEntityID++, 80, 1, true, true, 0x556B2F, 0x333300);
// Undertaker: maybe corpse / death-tone — bone white and grey
        registerEntity(EntityUndertaker.class, "EntityUndertaker", modEntityID++, 80, 1, true, true, 0xE0E0E0, 0xA9A9A9);
// BoneWorm: bone color — off-white / bone
        registerEntity(EntityBoneWorm.class, "EntityBoneWorm", modEntityID++, 80, 1, true, true, 0xFFF8DC, 0xF5DEB3);
// Unburied: undead, but “unburied” — maybe pale green / sickly flesh
        registerEntity(EntityUnburied.class, "EntityUnburied", modEntityID++, 80, 1, true, true, 0xCFE2C0, 0xA2AD7F);
// DemonEye: demonic / fiery eye — red + black
        registerEntity(EntityDemonEye.class, "EntityDemonEye", modEntityID++, 80, 1, true, true, 0x8B0000, 0x000000);
// Scarecrow: straw / hay color — yellow brown (buff) :contentReference[oaicite:2]{index=2}
        registerEntity(EntityScarecrow.class, "EntityScarecrow", modEntityID++, 80, 1, true, true, 0xE0AB76, 0xC2A370);
// Banshee: ghostly pale — very light grey / icy bluish
        registerEntity(EntityBanshee.class, "EntityBanshee", modEntityID++, 80, 1, true, true, 0xE6E6FA, 0xB0C4DE);
// Avaton: (if this is like a divine or mythical beast) — choose a noble gold + white
        registerEntity(EntityAvaton.class, "EntityAvaton", modEntityID++, 80, 1, true, true, 0xDAA520, 0xFFF8DC);
// Pingu: penguin — black and white
        registerEntity(EntityPingu.class, "EntityPingu", modEntityID++, 80, 1, true, true, 0x000000, 0xFFFFFF);
// SeaHag: sea monster — teal / dark sea-green
        registerEntity(EntitySeaHag.class, "EntitySeaHag", modEntityID++, 80, 1, true, true, 0x2E8B57, 0x20B2AA);
// Yeti: snow / ice creature — white + light blue
        registerEntity(EntityYeti.class, "EntityYeti", modEntityID++, 80, 1, true, true, 0xF0F8FF, 0xADD8E6);

// Gorilla: use black + very dark grey (gorilla fur is dark, jet-black skin) :contentReference[oaicite:3]{index=3}
        registerEntity(EntityGorilla.class, "EntityGorilla", modEntityID++, 80, 3, true, true, 0x292F33, 0x66757F);

// Weta: (insect?) – maybe bug / earthy — dark olive
        registerEntity(EntityWeta.class, "EntityWeta", modEntityID++, 80, 1, true, true, 0x556B2F, 0x6B8E23);
// Cactyrant: cactus dinosaur — green + dark green
        registerEntity(EntityCactyrant.class, "EntityCactyrant", modEntityID++, 80, 1, true, true, 0x228B22, 0x006400);
// HelmetZombie: undead zombie — grey + greenish grey
        registerEntity(HelmetZombie.class, "HelmetZombie", modEntityID++, 80, 1, true, false, 0x708090, 0x556B2F);
// Imp: demonic small demon — red + dark red
        registerEntity(EntityImp.class, "EntityImp", modEntityID++, 80, 1, true, true, 0xB22222, 0x8B0000);
// TarantulaHawk: insect / wasp — black + orange
        registerEntity(EntityTarantulaHawk.class, "EntityTarantulaHawk", modEntityID++, 80, 1, true, true, 0x000000, 0xFF8C00);
// DeathWorm: worm of death — dark brown + bone
        registerEntity(EntityDeathWorm.class, "EntityDeathWorm", modEntityID++, 80, 1, true, true, 0x654321, 0xD2B48C);
// EoC: (if this means Eye of Chaos or something) — maybe purple + black
        registerEntity(EntityEoC.class, "EntityEoC", modEntityID++, 80, 1, true, true, 0x800080, 0x2C003E);
// Gorgon: snake / myth monster — green + dark green
        registerEntity(EntityGorgon.class, "EntityGorgon", modEntityID++, 80, 1, true, true, 0x228B22, 0x006400);
// Troll: classic troll — greyish green stone / rock tone
        registerEntity(EntityTroll.class, "EntityTroll", modEntityID++, 80, 1, true, true, 0x6B8E23, 0x556B2F);
// Cyclops: giant monster — pale / stone grey
        registerEntity(EntityCyclops.class, "EntityCyclops", modEntityID++, 80, 1, true, true, 0xA9A9A9, 0x808080);
// CyclopsEye: eye of a cyclops — white + red pupil
        registerEntity(EntityCyclopsEye.class, "EntityCyclopsEye", modEntityID++, 80, 1, true, false, 0xFFFFFF, 0xFF0000);
// Hippocampus: sea-horse / sea creature — blue-green + aqua
        registerEntity(EntityHippocampus.class, "EntityHippocampus", modEntityID++, 80, 1, true, true, 0x20B2AA, 0x00CED1);
// Hydra: multi-headed serpent — green + dark teal
        registerEntity(EntityHydra.class, "EntityHydra", modEntityID++, 80, 1, true, true, 0x006400, 0x2E8B57);
// HydraHead: same as hydra but maybe a bit lighter green
        registerEntity(EntityHydraHead.class, "EntityHydraHead", modEntityID++, 80, 1, true, false, 0x228B22, 0x006400);
// Siren: mermaid / sea spirit — light cyan + sea-foam green
        registerEntity(EntitySiren.class, "EntitySiren", modEntityID++, 80, 1, true, true, 0xAFEEEE, 0x40E0D0);
// MobSkull: skull — bone white + grey
        registerEntity(EntityMobSkull.class, "EntityMobSkull", modEntityID++, 80, 1, false, false, 0xFFF8DC, 0x808080);
// StoneStatue: statue — stone grey + dark grey
        registerEntity(EntityStoneStatue.class, "EntityStoneStatue", modEntityID++, 80, 1, false, false, 0xA9A9A9, 0x696969);
// Multipart: probably no egg
        registerEntity(EntityMultipart.class, "EntityMultiPart", modEntityID++, 0, 1, false, false, 0, 0);
        registerEntity(PartEntity.class, "EntityPart", modEntityID++, 0, 1, false, false, 0, 0);
// MultipartTestMob: test mob — neutral grey
        registerEntity(EntityMultipartTestMob.class, "MultipartMob", modEntityID++, 64, 1, true, false, 0x808080, 0xA9A9A9);
// TFNaga: naga / serpent — green + gold
        registerEntity(EntityTFNaga.class, "NAGA", modEntityID++, 64, 1, true, false, 0x2E8B57, 0xDAA520);
// SeaSerpent: sea serpent — teal + navy
        registerEntity(EntitySeaSerpent.class, "EntitySeaSerpent", modEntityID++, 80, 1, true, true, 0x008080, 0x000080);
// DeathWormEgg: egg — off-white + brown
        registerEntity(EntityDeathWormEgg.class, "EntityDeathWormEgg", modEntityID++, 80, 1, false, false, 0xF5DEB3, 0x8B4513);

        registerEntity(EntityWormSegment.class, "EntityWyrm", modEntityID++, 512, 1, true, true, 0xF5BEB3, 0x8B4513);
        //registerEntity(EntityMegalodon.class, "EntityMegalodon", modEntityID++, 80, 3, true, true, 0x697B7E, 0x3A4C52);

        registerEntity(EntityHippogryph.class, "EntityHippogryph", modEntityID++, 80, 3, true, true, 0x697B7E, 0x3A4C52);

        // ── Fire dragon entities ──────────────────────────────────────────────
        registerEntity(com.example.examplemod.entities.EntityFireDragon.class,
                "EntityFireDragon", modEntityID++, 300, 3, true, true, 0xAA2200, 0xFF4400);
        registerEntity(com.example.examplemod.entities.EntityIceDragon.class,
                "EntityIceDragon", modEntityID++, 300, 3, true, true, 0x5599FF, 0xAADDFF);
        registerEntity(com.example.examplemod.entities.EntityLightningDragon.class,
                "EntityLightningDragon", modEntityID++, 300, 3, true, true, 0xFFDD00, 0xFFFF88);
        registerEntity(com.example.examplemod.entities.EntityDragonSkull.class,
                "EntityDragonSkull", modEntityID++, 64, 1, false, false, 0, 0);
        registerEntity(com.example.examplemod.entities.EntityFireDragonEgg.class,
                "EntityFireDragonEgg", modEntityID++, 80, 3, true, false, 0xFF6600, 0xFF2200);
        registerEntity(com.example.examplemod.entities.EntityDragonFireCharge.class,
                "EntityDragonFireCharge", modEntityID++, 64, 3, true, false, 0, 0);

        registerEntity(com.example.examplemod.entities.EntityBlackFrostDragon.class,
                         "EntityBlackFrostDragon", modEntityID++, 300, 3, true, true, 0x1A1A2E, 0x4A90D9);
        //net.ilexiconn.llibrary.client.ClientProxy

        registerEntity(com.example.examplemod.entities.EntityDragonBreath.class,
                         "EntityDragonBreath", modEntityID++, 64, 1, false, false, 0, 0);

        registerEntity(com.example.examplemod.entities.EntitySeaSerpentBubble.class,
                         "EntitySeaSerpentBubble", modEntityID++, 64, 3, true, false, 0, 0);

        registerEntity(com.example.examplemod.entities.worm.EntityWyrmSpit.class,
                "EntityWormSpit", modEntityID++, 128, 3, true, false, 0, 0);



        registerEntity(com.example.examplemod.entities.EntityMiniWorm.class,
                "MiniWyrm", modEntityID++, 128, 3, true, false, 0, 0);

        EntityRegistry.registerModEntity(
                EntityWormLaser.class, "WyrmLaser",
                modEntityID++, ExampleMod.instance, 256, 1, false);

    }


    public static void registerEntity(
            Class entityClass,
            String name,
            int modEntityID,
            int trackingRange,
            int updateFrequency,
            boolean sendsVelocityUpdates,
            boolean hasSpawnEgg,
            int eggPrimaryColor,
            int eggSecondaryColor
    ) {
        // Mirrors TF's system: mod-local IDs, no registerGlobalEntityID,
        // no global ID conflicts with Dragon Mounts or any other mod.
        if (hasSpawnEgg) {
            com.example.examplemod.entities.ExampleModCreatures.registerCreature(
                    entityClass, name, modEntityID,
                    trackingRange, updateFrequency, sendsVelocityUpdates,
                    eggPrimaryColor, eggSecondaryColor);
        } else {
            com.example.examplemod.entities.ExampleModCreatures.registerCreature(
                    entityClass, name, modEntityID,
                    trackingRange, updateFrequency, sendsVelocityUpdates);
        }
    }




}