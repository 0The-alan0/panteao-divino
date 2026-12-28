package com.pantheon.item;

import com.pantheon.god.GodType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class GodArmorMaterials {
   private static final Map<GodType, Holder<ArmorMaterial>> MATERIALS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Holder<ArmorMaterial>> CAPTAIN = new EnumMap<>(GodType.class);

   public static Holder<ArmorMaterial> get(GodType domain) {
      return MATERIALS.get(domain);
   }

   private static Holder<ArmorMaterial> register(String id) {
      EnumMap<Type, Integer> defense = new EnumMap<>(Type.class);
      defense.put(Type.BOOTS, 4);
      defense.put(Type.LEGGINGS, 7);
      defense.put(Type.CHESTPLATE, 9);
      defense.put(Type.HELMET, 4);
      defense.put(Type.BODY, 11);
      ArmorMaterial mat = new ArmorMaterial(
         defense,
         22,
         SoundEvents.ARMOR_EQUIP_NETHERITE,
         () -> Ingredient.of(new ItemLike[]{Items.GOLD_INGOT}),
         List.of(new Layer(ResourceLocation.fromNamespaceAndPath("pantheon", id))),
         4.0F,
         0.2F
      );
      return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, ResourceLocation.fromNamespaceAndPath("pantheon", id), mat);
   }

   public static Holder<ArmorMaterial> getCaptain(GodType god) {
      return CAPTAIN.get(god);
   }

   private static Holder<ArmorMaterial> guard;

   public static Holder<ArmorMaterial> guard() {
      return guard;
   }

   private static final Map<GodType, Holder<ArmorMaterial>> SERVANT = new EnumMap<>(GodType.class);

   public static Holder<ArmorMaterial> servant(GodType god) {
      return SERVANT.computeIfAbsent(god, g -> register("servant_" + g.id));
   }

   public static void init() {
      guard = register("divine_guard");
      for (GodType d : GodType.values()) {
         MATERIALS.put(d, register("divine_" + d.id));
         CAPTAIN.put(d, register("captain_" + d.id));
      }
   }
}
