package com.pantheon.item;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import com.pantheon.block.ModBlocks;
import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;

public class ModItems {
   public static final Item PANTHEON_TOME = register("pantheon_tome", new PantheonTomeItem(new Properties().stacksTo(1).rarity(Rarity.EPIC)));
   public static final Item ANUBIS_WEAPON = registerGodWeapon(GodType.ANUBIS, "anubis_weapon", 10, -2.1F, "Aplica Wither II e Cegueira");
   public static final Item SETH_WEAPON = registerGodWeapon(GodType.SETH, "seth_weapon", 10, -2.2F, "Empurra forte e aplica Lentidão");
   public static final Item KHONSHU_WEAPON = registerGodWeapon(GodType.KHONSHU, "khonshu_weapon", 10, -1.9F, "Cura ao acertar e revela inimigos");
   public static final Item ARTEMIS_WEAPON = registerGodWeapon(GodType.ARTEMIS, "artemis_weapon", 9, -1.7F, "Ataque veloz + Velocidade");
   public static final Item RA_WEAPON = registerGodWeapon(GodType.RA, "ra_weapon", 10, -2.1F, "Queima inimigos com fogo solar");
   public static final Item APOLO_WEAPON = registerGodWeapon(GodType.APOLO, "apolo_weapon", 9, -2.0F, "Cura você e queima inimigos");
   public static final Item POSEIDON_WEAPON = registerGodWeapon(GodType.POSEIDON, "poseidon_weapon", 11, -2.2F, "Empurrão marinho + raio na água/chuva");
   public static final Item SOBEK_WEAPON = registerGodWeapon(GodType.SOBEK, "sobek_weapon", 11, -2.3F, "Empurrão brutal + Resistência");
   public static final Item ZEUS_WEAPON = registerGodWeapon(GodType.ZEUS, "zeus_weapon", 11, -2.2F, "Invoca raio em cada golpe!");
   public static final Item THOR_WEAPON = registerGodWeapon(GodType.THOR, "thor_weapon", 12, -2.4F, "Dano titânico + raio!");
   public static final Item ODIN_WEAPON = registerGodWeapon(GodType.ODIN, "odin_weapon", 12, -2.2F, "Lança Gungnir: raio + Fraqueza");
   public static final Item LOKI_WEAPON = registerGodWeapon(GodType.LOKI, "loki_weapon", 9, -1.7F, "Veneno + Cegueira + Invisibilidade!");
   public static final Item HADES_WEAPON = registerGodWeapon(GodType.HADES, "hades_weapon", 11, -2.2F, "Wither II, fogo e dreno de vida");
   public static final Item ARES_WEAPON = registerGodWeapon(GodType.ARES, "ares_weapon", 12, -2.2F, "Concede Força III ao atacar");
   public static final Item SKADI_WEAPON = registerGodWeapon(GodType.SKADI, "skadi_weapon", 11, -2.2F, "Congela o alvo");
   public static final Item QUIONE_WEAPON = registerGodWeapon(GodType.QUIONE, "quione_weapon", 9, -2.2F, "Congela e deixa lento");
   public static final Item BOREAS_WEAPON = registerGodWeapon(GodType.BOREAS, "boreas_weapon", 10, -2.2F, "Empurra com vento gelado");
   public static final Item ATENA_WEAPON = registerGodWeapon(GodType.ATENA, "atena_weapon", 11, -2.2F, "Dá Resistência ao atacar");
   public static final Item HERMES_WEAPON = registerGodWeapon(GodType.HERMES, "hermes_weapon", 9, -2.2F, "Muito rápido");
   public static final Item HEFESTO_WEAPON = registerGodWeapon(GodType.HEFESTO, "hefesto_weapon", 12, -2.2F, "Golpe em chamas");
   public static final Item ETERNITY_WEAPON = registerGodWeapon(GodType.ETERNITY, "eternity_weapon", 16, -2.0F, "O poder de todo o universo");
   public static final Item GALACTON_WEAPON = registerGodWeapon(GodType.GALACTON, "galacton_weapon", 15, -2.4F, "Devora a vida dos inimigos");
   public static final Item SAMSARA_WEAPON = registerGodWeapon(GodType.SAMSARA, "samsara_weapon", 15, -2.4F, "Foice: Wither e dreno de vida");
   public static final Item SAMSARA_LIFE_WEAPON = registerGodWeapon(GodType.SAMSARA, "samsara_life_weapon", 13, -2.0F, "Cajado: cura você ao acertar");
   public static final Item GOLEM_WEAPON = registerGodWeapon(GodType.GOLEM, "golem_weapon", 13, -2.6F, "Arremessa o alvo");
   public static final Item BLAZE_WEAPON = registerGodWeapon(GodType.BLAZE, "blaze_weapon", 11, -2.2F, "Incendeia o alvo");
   public static final Item ENDERMAN_WEAPON = registerGodWeapon(GodType.ENDERMAN, "enderman_weapon", 11, -2.0F, "Faz o alvo flutuar");
   public static final Item STEVE_WEAPON = registerGodWeapon(GodType.STEVE, "steve_weapon", 13, -2.4F, "Terra: deixa lento");
   public static final Item ALEX_WEAPON = registerGodWeapon(GodType.ALEX, "alex_weapon", 11, -2.2F, "Água: empurra e cura");
   public static Item[] LIFE_ARMOR;
   private static final Map<GodType, Item> WEAPONS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Item[]> ARMOR_SETS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Item[]> CAPTAIN_SETS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Item> CAPTAIN_WEAPONS = new EnumMap<>(GodType.class);
   public static CreativeModeTab PANTHEON_GROUP;
   public static Item[] GUARD_ARMOR;
   private static final Map<GodType, Item[]> SERVANT_SETS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Item> SERVANT_WEAPONS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Item> FOODS = new EnumMap<>(GodType.class);
   public static final Item HEART = register("heart", new HeartItem());
   public static final Item GUARD_SWORD = register("guard_sword",
      new SwordItem(Tiers.IRON, new Properties().stacksTo(1).attributes(SwordItem.createAttributes(Tiers.IRON, 4, -2.4F))));
   public static final Item AMBROSIA = register("ambrosia", new Item(new Properties().stacksTo(64).rarity(Rarity.EPIC).food(
      new net.minecraft.world.food.FoodProperties.Builder().nutrition(20).saturationModifier(1.2F).alwaysEdible()
         .effect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 600, 3), 1.0F)
         .effect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION, 2400, 4), 1.0F)
         .effect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 1200, 2), 1.0F)
         .build())));

   public static Item getWeaponForGod(GodType god) {
      return WEAPONS.getOrDefault(god, ANUBIS_WEAPON);
   }

   public static boolean isGodWeapon(ItemStack stack) {
      return stack.getItem() instanceof GodWeaponItem;
   }

   public static boolean isGodArmor(ItemStack stack) {
      for (Item[] set : ARMOR_SETS.values()) {
         for (Item item : set) {
            if (stack.is(item)) {
               return true;
            }
         }
      }
      for (Item item : LIFE_ARMOR) {
         if (stack.is(item)) {
            return true;
         }
      }
      return false;
   }

   // Samsara mudou de forma: troca arma e roupa
   public static void swapForm(ServerPlayer player, boolean life) {
      var inv = player.getInventory();
      Item[] from = life ? ARMOR_SETS.get(GodType.SAMSARA) : LIFE_ARMOR, to = life ? LIFE_ARMOR : ARMOR_SETS.get(GodType.SAMSARA);
      Item weapon = life ? SAMSARA_WEAPON : SAMSARA_LIFE_WEAPON;
      for (int i = 0; i < inv.getContainerSize(); i++) {
         ItemStack stack = inv.getItem(i);
         if (stack.is(weapon)) {
            inv.setItem(i, new ItemStack(life ? SAMSARA_LIFE_WEAPON : SAMSARA_WEAPON));
         }
         for (int k = 0; k < 4; k++) {
            if (stack.is(from[k])) {
               inv.setItem(i, new ItemStack(to[k]));
            }
         }
      }
   }

   public static Item[] getArmorSet(GodType god) {
      return ARMOR_SETS.get(god);
   }

   public static Item getFood(GodType god) {
      return god == GodType.ETERNITY ? AMBROSIA : FOODS.get(god);
   }

   public static Item[] getServantArmor(GodType god) {
      return SERVANT_SETS.getOrDefault(god, ARMOR_SETS.get(god));
   }

   public static Item getServantWeapon(GodType god) {
      return SERVANT_WEAPONS.getOrDefault(god, ETERNITY_WEAPON);
   }

   public static Item[] getCaptainArmor(GodType god) {
      return CAPTAIN_SETS.get(god);
   }

   public static Item getCaptainWeapon(GodType god) {
      return CAPTAIN_WEAPONS.get(god);
   }

   public static void equipGodArmor(ServerPlayer player, GodType god) {
      Item[] set = ARMOR_SETS.get(god);
      EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      for (int i = 0; i < 4; i++) {
         ItemStack current = player.getItemBySlot(slots[i]);
         if (!current.isEmpty() && !isGodArmor(current)) {
            player.getInventory().add(current);
         }
         ItemStack piece = new ItemStack(set[i]);
         if (i == 0 && (god == GodType.ETERNITY || god == GodType.GALACTON)) {
            paintEyes(piece, com.pantheon.data.PantheonSavedData.get(player.server).getOrCreate(player.getUUID()));
         }
         player.setItemSlot(slots[i], piece);
      }
   }

   public static void paintEyes(ItemStack helmet, com.pantheon.data.PantheonSavedData.PlayerData pd) {
      helmet.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(pd.eye));
      var tag = new net.minecraft.nbt.CompoundTag();
      tag.putString("eye", pd.eyeArt);
      helmet.set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
   }

   private static Item[] armorSet(String prefix, Holder<ArmorMaterial> mat) {
      return new Item[]{
         register(prefix + "_helmet", new ArmorItem(mat, Type.HELMET, new Properties().stacksTo(1).rarity(Rarity.EPIC))),
         register(prefix + "_chestplate", new ArmorItem(mat, Type.CHESTPLATE, new Properties().stacksTo(1).rarity(Rarity.EPIC))),
         register(prefix + "_leggings", new ArmorItem(mat, Type.LEGGINGS, new Properties().stacksTo(1).rarity(Rarity.EPIC))),
         register(prefix + "_boots", new ArmorItem(mat, Type.BOOTS, new Properties().stacksTo(1).rarity(Rarity.EPIC)))
      };
   }

   private static Item registerGodWeapon(GodType god, String name, int bonusDamage, float speed, String desc) {
      return register(name, new GodWeaponItem(god, bonusDamage, speed, desc, new Properties().stacksTo(1).rarity(Rarity.EPIC)));
   }

   private static Item register(String name, Item item) {
      return (Item)Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath("pantheon", name), item);
   }

   public static void init() {
      GodArmorMaterials.init();

      for (GodType g : GodType.values()) {
         ARMOR_SETS.put(g, armorSet(g.id, GodArmorMaterials.get(g)));
         CAPTAIN_SETS.put(g, armorSet("captain_" + g.id, GodArmorMaterials.getCaptain(g)));
         CAPTAIN_WEAPONS.put(g, register("captain_" + g.id + "_weapon",
            new SwordItem(Tiers.NETHERITE, new Properties().stacksTo(1).rarity(Rarity.RARE).attributes(SwordItem.createAttributes(Tiers.NETHERITE, 6, -2.4F)))));
      }

      for (GodType g : GodType.values()) {
         if (g == GodType.ETERNITY) {
            continue;
         }
         SERVANT_SETS.put(g, armorSet("servant_" + g.id, GodArmorMaterials.servant(g)));
         SERVANT_WEAPONS.put(g, register("servant_" + g.id + "_weapon",
            new SwordItem(Tiers.DIAMOND, new Properties().stacksTo(1).attributes(SwordItem.createAttributes(Tiers.DIAMOND, 4, -2.4F)))));
         FOODS.put(g, register("food_" + g.id, new GodFoodItem(g)));
      }
      LIFE_ARMOR = armorSet("samsara_life", GodArmorMaterials.get(GodType.SAMSARA));
      GUARD_ARMOR = armorSet("guard", GodArmorMaterials.guard());

      PANTHEON_GROUP = (CreativeModeTab)Registry.register(
         BuiltInRegistries.CREATIVE_MODE_TAB,
         ResourceLocation.fromNamespaceAndPath("pantheon", "main"),
         FabricItemGroup.builder()
            .icon(() -> new ItemStack(HEART))
            .title(Component.translatable("itemGroup.pantheon.main"))
            .displayItems((context, entries) -> {
               entries.accept(PANTHEON_TOME);
               entries.accept(HEART);
               entries.accept(AMBROSIA);
               for (GodType g : FOODS.keySet()) {
                  entries.accept(FOODS.get(g));
               }
               entries.accept(ModBlocks.THRONE_SEAT);
            })
            .build()
      );
   }

   static {
      WEAPONS.put(GodType.GOLEM, GOLEM_WEAPON);
      WEAPONS.put(GodType.BLAZE, BLAZE_WEAPON);
      WEAPONS.put(GodType.ENDERMAN, ENDERMAN_WEAPON);
      WEAPONS.put(GodType.STEVE, STEVE_WEAPON);
      WEAPONS.put(GodType.ALEX, ALEX_WEAPON);
      WEAPONS.put(GodType.ANUBIS, ANUBIS_WEAPON);
      WEAPONS.put(GodType.SETH, SETH_WEAPON);
      WEAPONS.put(GodType.KHONSHU, KHONSHU_WEAPON);
      WEAPONS.put(GodType.ARTEMIS, ARTEMIS_WEAPON);
      WEAPONS.put(GodType.RA, RA_WEAPON);
      WEAPONS.put(GodType.APOLO, APOLO_WEAPON);
      WEAPONS.put(GodType.POSEIDON, POSEIDON_WEAPON);
      WEAPONS.put(GodType.SOBEK, SOBEK_WEAPON);
      WEAPONS.put(GodType.ZEUS, ZEUS_WEAPON);
      WEAPONS.put(GodType.THOR, THOR_WEAPON);
      WEAPONS.put(GodType.ODIN, ODIN_WEAPON);
      WEAPONS.put(GodType.LOKI, LOKI_WEAPON);
      WEAPONS.put(GodType.HADES, HADES_WEAPON);
      WEAPONS.put(GodType.ARES, ARES_WEAPON);
      WEAPONS.put(GodType.SKADI, SKADI_WEAPON);
      WEAPONS.put(GodType.QUIONE, QUIONE_WEAPON);
      WEAPONS.put(GodType.BOREAS, BOREAS_WEAPON);
      WEAPONS.put(GodType.ATENA, ATENA_WEAPON);
      WEAPONS.put(GodType.HERMES, HERMES_WEAPON);
      WEAPONS.put(GodType.HEFESTO, HEFESTO_WEAPON);
      WEAPONS.put(GodType.ETERNITY, ETERNITY_WEAPON);
      WEAPONS.put(GodType.GALACTON, GALACTON_WEAPON);
      WEAPONS.put(GodType.SAMSARA, SAMSARA_WEAPON);
   }
}
