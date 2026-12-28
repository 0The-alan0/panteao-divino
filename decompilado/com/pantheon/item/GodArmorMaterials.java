package com.pantheon.item;

import com.pantheon.god.GodDomain;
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
   private static final Map<GodDomain, Holder<ArmorMaterial>> MATERIALS = new EnumMap<>(GodDomain.class);

   public static Holder<ArmorMaterial> get(GodDomain domain) {
      return MATERIALS.get(domain);
   }

   private static Holder<ArmorMaterial> register(GodDomain domain) {
      String id = "divine_" + domain.id;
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

   public static void init() {
      for (GodDomain d : GodDomain.values()) {
         MATERIALS.put(d, register(d));
      }
   }
}
