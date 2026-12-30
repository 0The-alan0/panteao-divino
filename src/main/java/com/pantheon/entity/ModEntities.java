package com.pantheon.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;

public class ModEntities {
   public static final EntityType<ServantEntity> SERVANT = (EntityType<ServantEntity>)Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("pantheon", "servant"),
      Builder.of(ServantEntity::new, MobCategory.CREATURE).sized(0.6F, 1.95F).clientTrackingRange(12).build()
   );
   public static final EntityType<SeatEntity> SEAT = (EntityType<SeatEntity>)Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("pantheon", "seat"),
      Builder.of(SeatEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).clientTrackingRange(4).build()
   );

   public static final EntityType<ThrownWeaponEntity> THROWN_WEAPON = Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("pantheon", "thrown_weapon"),
      Builder.<ThrownWeaponEntity>of(ThrownWeaponEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(2).build()
   );

   public static final EntityType<PlanetEntity> PLANET = Registry.register(
      BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("pantheon", "planet"),
      EntityType.Builder.<PlanetEntity>of(PlanetEntity::new, net.minecraft.world.entity.MobCategory.MISC)
         .sized(1.6F, 1.6F).clientTrackingRange(8).updateInterval(1).build("planet"));
   public static final EntityType<VoidArrowEntity> VOID_ARROW = Registry.register(
      BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("pantheon", "void_arrow"),
      EntityType.Builder.<VoidArrowEntity>of(VoidArrowEntity::new, net.minecraft.world.entity.MobCategory.MISC)
         .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("void_arrow"));
   public static final EntityType<EternityEntity> ETERNITY = Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("pantheon", "eternity"),
      Builder.<EternityEntity>of(EternityEntity::new, MobCategory.MISC).sized(5.0F, 14.0F).clientTrackingRange(10).build()
   );

   public static final EntityType<SamsaraBossEntity> BOSS = Registry.register(
      BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("pantheon", "samsara_boss"),
      Builder.<SamsaraBossEntity>of(SamsaraBossEntity::new, MobCategory.MONSTER).sized(3.0F, 6.0F).fireImmune().clientTrackingRange(12).updateInterval(2).build("samsara_boss"));
   public static final EntityType<EffectEntity> EFFECT = Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("pantheon", "effect"),
      Builder.<EffectEntity>of(EffectEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(12).updateInterval(20).build()
   );

   public static final EntityType<CitizenEntity> CITIZEN = Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("pantheon", "citizen"),
      Builder.<CitizenEntity>of(CitizenEntity::new, MobCategory.MISC).sized(0.6F, 1.95F).clientTrackingRange(8).build()
   );

   public static void init() {
      FabricDefaultAttributeRegistry.register(CITIZEN, CitizenEntity.attributes());
      FabricDefaultAttributeRegistry.register(ETERNITY, EternityEntity.attributes());
      FabricDefaultAttributeRegistry.register(BOSS, SamsaraBossEntity.attributes());
      FabricDefaultAttributeRegistry.register(SERVANT, ServantEntity.createServantAttributes());
   }
}
