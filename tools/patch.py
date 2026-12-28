import re,json
J='src/main/java/com/pantheon/'
def rd(f): return open(J+f).read()
def wr(f,s): open(J+f,'w').write(s)
def sub(f,a,b,n=1):
    s=rd(f); assert a in s,(f,a); wr(f,s.replace(a,b,n))
def imp(f,*names):
    s=rd(f); s=s.replace('\nimport ','\n'+''.join(f'import {n};\n' for n in names if f'import {n};' not in s)+'import ',1); wr(f,s)

# ---- dominios e deuses
f='god/GodDomain.java'
def dom(n,i,name,c1,c2,blocks,w,g): return f'''   {n}(
      "{i}", "{name}", {c1}, {c2},
      {", ".join("Blocks."+b for b in blocks)},
      Items.{w}, Items.{g}
   )'''
new=dom('ASGARD','asgard','Asgard',-10496,-14145496,['STRIPPED_SPRUCE_WOOD','DARK_OAK_PLANKS','GOLD_BLOCK','EMERALD_BLOCK','SOUL_LANTERN','DARK_OAK_STAIRS','DARK_OAK_SLAB','GREEN_CARPET','STRIPPED_DARK_OAK_LOG'],'IRON_SWORD','IRON_NUGGET')
new+=',\n'+dom('COSMIC','cosmic','Cosmos',-4149249,-15728604,['BLACK_CONCRETE','CRYING_OBSIDIAN','AMETHYST_BLOCK','SEA_LANTERN','SOUL_LANTERN','PURPUR_STAIRS','PURPUR_SLAB','PURPLE_CARPET','PURPUR_PILLAR'],'NETHERITE_SWORD','AMETHYST_SHARD')
sub(f,'Items.NETHER_BRICK\n   );','Items.NETHER_BRICK\n   ),\n'+new+';')
sub(f,'case UNDERWORLD -> ParticleTypes.SOUL_FIRE_FLAME;','case UNDERWORLD -> ParticleTypes.SOUL_FIRE_FLAME;\n         case ASGARD -> ParticleTypes.HAPPY_VILLAGER;\n         case COSMIC -> ParticleTypes.END_ROD;')
for l in ('Blocks.GLOWSTONE,','Blocks.SEA_LANTERN,\n      Blocks.PRISMARINE','Blocks.LANTERN,'):
    pass
s=rd(f)
for old in ('      Blocks.GLOWSTONE,\n','      Blocks.SEA_LANTERN,\n      Blocks.PRISMARINE_BRICK_STAIRS','      Blocks.LANTERN,\n'):
    s=s.replace(old,old.replace('GLOWSTONE','SOUL_LANTERN').replace('SEA_LANTERN','SOUL_LANTERN').replace('Blocks.LANTERN','Blocks.SOUL_LANTERN'))
s=s.replace('textures/entity/servant_" + this.id','textures/entity/servant_" + this.id')
wr(f,s)
f='god/GodType.java'
for g in('ODIN','LOKI'):
    s=rd(f); a=s.index(f'   {g}(\n'); b=s.index('GodDomain.SKY',a); wr(f,s[:b]+'GodDomain.ASGARD'+s[b+13:])
s=rd(f); a=s.index('"Força III, Resistência II e Velocidade II",\n      55\n   );'); 
sub(f,'55\n   );\n\n   public final String id;','''55
   ),
   ETERNITY(
      "eternity", "Eternidade", GodDomain.COSMIC, "O Ser que contém o Universo",
      "Big Bang (atinge tudo ao redor e cura você)", "Fragmento Estelar", "Voo, força e proteção cósmicas", 100
   );

   public final String id;''')

# ---- armaduras por deus
f='item/GodArmorMaterials.java'
s=rd(f)
s=s.replace('import com.pantheon.god.GodDomain;','import com.pantheon.god.GodType;').replace('GodDomain','GodType').replace('MATERIALS = new EnumMap<>(GodType.class);','MATERIALS = new EnumMap<>(GodType.class);\n   private static final Map<GodType, Holder<ArmorMaterial>> CAPTAIN = new EnumMap<>(GodType.class);')
s=s.replace('register(GodType domain) {\n      String id = "divine_" + domain.id;','register(String id) {').replace('MATERIALS.put(d, register(d));','MATERIALS.put(d, register("divine_" + d.id));\n         CAPTAIN.put(d, register("captain_" + d.id));')
s=s.replace('   public static void init() {','   public static Holder<ArmorMaterial> getCaptain(GodType god) {\n      return CAPTAIN.get(god);\n   }\n\n   public static void init() {')
wr(f,s)
f='item/ModItems.java'
s=rd(f)
s=s.replace('Map<GodDomain, Item[]> ARMOR_SETS = new EnumMap<>(GodDomain.class);','''Map<GodType, Item[]> ARMOR_SETS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Item[]> CAPTAIN_SETS = new EnumMap<>(GodType.class);
   private static final Map<GodType, Item> CAPTAIN_WEAPONS = new EnumMap<>(GodType.class);''')
a=s.index('   public static boolean isGodArmor'); b=s.index('   private static Item registerGodWeapon')
s=s[:a]+'''   public static boolean isGodArmor(ItemStack stack) {
      for (Item[] set : ARMOR_SETS.values()) {
         for (Item item : set) {
            if (stack.is(item)) {
               return true;
            }
         }
      }
      return false;
   }

   public static Item[] getArmorSet(GodType god) {
      return ARMOR_SETS.get(god);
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
         player.setItemSlot(slots[i], new ItemStack(set[i]));
      }
   }

   private static Item[] armorSet(String prefix, Holder<ArmorMaterial> mat) {
      return new Item[]{
         register(prefix + "_helmet", new ArmorItem(mat, Type.HELMET, new Properties().stacksTo(1).rarity(Rarity.EPIC))),
         register(prefix + "_chestplate", new ArmorItem(mat, Type.CHESTPLATE, new Properties().stacksTo(1).rarity(Rarity.EPIC))),
         register(prefix + "_leggings", new ArmorItem(mat, Type.LEGGINGS, new Properties().stacksTo(1).rarity(Rarity.EPIC))),
         register(prefix + "_boots", new ArmorItem(mat, Type.BOOTS, new Properties().stacksTo(1).rarity(Rarity.EPIC)))
      };
   }

'''+s[b:]
a=s.index('      for (GodDomain d : GodDomain.values()) {\n         Holder'); b=s.index('      PANTHEON_GROUP =')
s=s[:a]+'''      for (GodType g : GodType.values()) {
         ARMOR_SETS.put(g, armorSet(g.id, GodArmorMaterials.get(g)));
         CAPTAIN_SETS.put(g, armorSet("captain_" + g.id, GodArmorMaterials.getCaptain(g)));
         CAPTAIN_WEAPONS.put(g, register("captain_" + g.id + "_weapon",
            new SwordItem(Tiers.NETHERITE, new Properties().stacksTo(1).rarity(Rarity.RARE).attributes(SwordItem.createAttributes(Tiers.NETHERITE, 6, -2.4F)))));
      }

'''+s[b:]
a=s.index('               for (GodDomain dx'); b=s.index('            })\n            .build()')
s=s[:a]+'''               for (GodType g : GodType.values()) {
                  for (Item piece : ARMOR_SETS.get(g)) {
                     entries.accept(piece);
                  }
                  entries.accept(CAPTAIN_WEAPONS.get(g));
                  for (Item piece : CAPTAIN_SETS.get(g)) {
                     entries.accept(piece);
                  }
               }
'''+s[b:]
s=s.replace('   private static final Map<GodType, Item> WEAPONS','   public static final Item ETERNITY_WEAPON = registerGodWeapon(GodType.ETERNITY, "eternity_weapon", 16, -2.0F, "O poder de todo o universo");\n   private static final Map<GodType, Item> WEAPONS')
s=s.replace('      WEAPONS.put(GodType.ARES, ARES_WEAPON);','      WEAPONS.put(GodType.ARES, ARES_WEAPON);\n      WEAPONS.put(GodType.ETERNITY, ETERNITY_WEAPON);')
wr(f,s); imp(f,'net.minecraft.world.item.SwordItem','net.minecraft.world.item.Tiers')

# ---- arremesso real
f='item/GodWeaponItem.java'
sub(f,'thrown.setItem(stack.copy());','thrown.setItem(stack.copyWithCount(1));')
sub(f,'level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);\n      }','level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);\n         stack.shrink(1);\n      }')
sub(f,'player.getCooldowns().addCooldown(this, 40);','player.getCooldowns().addCooldown(this, 10);')
f='entity/ThrownWeaponEntity.java'
sub(f,'// Copia voadora da arma: a original continua com o jogador, entao nunca se perde.','// A arma sai da mao de verdade. Ela sempre volta ao dono ou cai como item, para nunca sumir.')
s=rd(f); a=s.index('         Entity owner = this.getOwner();\n         if (owner == null'); b=s.index('   protected void onHitEntity')
s=s[:a]+'''         Entity owner = this.getOwner();
         if (!(owner instanceof Player player) || !owner.isAlive() || owner.level() != world || this.tickCount > 200) {
            this.spawnAtLocation(this.getItem().copy());
            this.discard();
            return;
         }
         if (this.tickCount >= MAX_OUT) {
            this.returning = true;
         }
         if (this.returning) {
            Vec3 back = player.getEyePosition().subtract(this.position());
            if (back.length() < 2.2) {
               this.giveBack(player);
               return;
            }
            this.noPhysics = true;
            this.setDeltaMovement(back.normalize().scale(1.6));
            this.hasImpulse = true;
         }
      }
   }

   private void giveBack(Player player) {
      ItemStack stack = this.getItem().copy();
      if (player.getMainHandItem().isEmpty()) {
         player.setItemInHand(InteractionHand.MAIN_HAND, stack);
      } else if (!player.getInventory().add(stack)) {
         player.drop(stack, false);
      }
      this.level().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RETURN, player.getSoundSource(), 1.0F, 1.0F);
      this.discard();
   }

   @Override
   protected void onBelowWorld() {
      this.returning = true;
      if (this.getOwner() instanceof Player player) {
         this.giveBack(player);
      }
   }

'''+s[b:]
s=s.replace('hit.getEntity() != owner &&','!this.returning && hit.getEntity() != owner &&')
s=s.replace('super.onHitBlock(hit);\n      this.returning = true;','if (!this.returning) {\n         super.onHitBlock(hit);\n         this.returning = true;\n      }')
wr(f,s); imp(f,'net.minecraft.world.entity.player.Player','net.minecraft.world.InteractionHand','net.minecraft.world.item.ItemStack')
open(J+'client/ThrownWeaponRenderer.java','w').write('''package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pantheon.entity.ThrownWeaponEntity;
import com.pantheon.god.GodType;
import com.pantheon.item.GodWeaponItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class ThrownWeaponRenderer extends EntityRenderer<ThrownWeaponEntity> {
   private final ItemRenderer items;

   public ThrownWeaponRenderer(EntityRendererProvider.Context ctx) {
      super(ctx);
      this.items = ctx.getItemRenderer();
   }

   @Override
   public void render(ThrownWeaponEntity entity, float yaw, float delta, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      Vec3 v = entity.getDeltaMovement();
      GodType god = entity.getItem().getItem() instanceof GodWeaponItem w ? w.god : GodType.THOR;
      pose.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(Mth.atan2(v.x, v.z))));
      if (god == GodType.THOR || god == GodType.KHONSHU) {
         pose.mulPose(Axis.XP.rotationDegrees((entity.tickCount + delta) * 40.0F));
      } else {
         float pitch = (float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance()));
         pose.mulPose(Axis.XP.rotationDegrees(90.0F - pitch));
      }
      pose.scale(2.0F, 2.0F, 2.0F);
      this.items.renderStatic(entity.getItem(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), entity.getId());
      pose.popPose();
      super.render(entity, yaw, delta, pose, buffers, light);
   }

   @Override
   public ResourceLocation getTextureLocation(ThrownWeaponEntity entity) {
      return InventoryMenu.BLOCK_ATLAS;
   }
}
''')
f='client/PantheonClientMod.java'
sub(f,'ctx -> new ThrownItemRenderer<>(ctx, 1.6F, true)','ThrownWeaponRenderer::new')
sub(f,'import net.minecraft.client.renderer.entity.ThrownItemRenderer;\n','')

# ---- dados: niveis e retorno
f='data/PantheonSavedData.java'
sub(f,'public boolean enemyKingdomAquatic = false;','''public boolean enemyKingdomAquatic = false;
      public final int[] levels = new int[GodType.values().length];
      public final int[] xp = new int[GodType.values().length];
      public String returnDim = "";
      public double returnX, returnY, returnZ;

      public int level(GodType g) {
         return Math.max(1, this.levels[g.ordinal()]);
      }

      public boolean allMaxed() {
         for (GodType g : GodType.values()) {
            if (g != GodType.ETERNITY && this.level(g) < 20) {
               return false;
            }
         }
         return true;
      }''')
sub(f,'         state.players.put(uuid, d);','''         for (GodType t : GodType.values()) {
            d.levels[t.ordinal()] = p.getInt("Lv_" + t.id);
            d.xp[t.ordinal()] = p.getInt("Xp_" + t.id);
         }
         d.returnDim = p.getString("ReturnDim");
         d.returnX = p.getDouble("ReturnX");
         d.returnY = p.getDouble("ReturnY");
         d.returnZ = p.getDouble("ReturnZ");
         state.players.put(uuid, d);''')
sub(f,'         list.add(p);','''         for (GodType t : GodType.values()) {
            p.putInt("Lv_" + t.id, d.levels[t.ordinal()]);
            p.putInt("Xp_" + t.id, d.xp[t.ordinal()]);
         }
         p.putString("ReturnDim", d.returnDim);
         p.putDouble("ReturnX", d.returnX);
         p.putDouble("ReturnY", d.returnY);
         p.putDouble("ReturnZ", d.returnZ);
         list.add(p);''')
open(J+'god/Levels.java','w').write('''package com.pantheon.god;

import com.pantheon.data.PantheonSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class Levels {
   public static final int MAX = 20;

   public static void addXp(ServerPlayer player, int amount) {
      PantheonSavedData data = PantheonSavedData.get(player.server);
      PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
      GodType g = pd.god;
      if (!pd.hasChosenGod || g == GodType.ETERNITY) {
         return;
      }
      int i = g.ordinal();
      int level = pd.level(g);
      if (level >= MAX) {
         return;
      }
      pd.xp[i] += amount;
      boolean up = false;
      while (level < MAX && pd.xp[i] >= level + 1) {
         pd.xp[i] -= level + 1;
         level++;
         up = true;
      }
      pd.levels[i] = level;
      data.setDirty();
      if (up) {
         player.displayClientMessage(Component.literal("✦ " + g.displayName + " subiu para o nível " + level + "/" + MAX + "!").withStyle(ChatFormatting.GOLD), false);
         player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
         if (pd.allMaxed()) {
            player.displayClientMessage(Component.literal("✦✦ Todos os deuses no nível 20! Volte à Eternidade para se tornar ela.").withStyle(ChatFormatting.LIGHT_PURPLE), false);
         }
      } else {
         player.displayClientMessage(Component.literal(g.displayName + " nível " + level + " (" + pd.xp[i] + "/" + (level + 1) + ")").withStyle(ChatFormatting.GRAY), true);
      }
   }
}
''')

# ---- efeitos dos poderes
open(J+'god/PowerFx.java','w').write('''package com.pantheon.god;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Aneis que se expandem e espirais, nas cores de cada deus.
public final class PowerFx {
   private static final List<Fx> ACTIVE = new ArrayList<>();

   private static final class Fx {
      final ServerLevel world;
      final Vec3 at;
      final GodType god;
      final float size;
      int age;

      Fx(ServerLevel world, Vec3 at, GodType god, float size) {
         this.world = world;
         this.at = at;
         this.god = god;
         this.size = size;
      }
   }

   public static void start(ServerPlayer player, GodType god, int level) {
      ACTIVE.add(new Fx(player.serverLevel(), player.position(), god, 0.8F + level / 25.0F));
   }

   private static DustParticleOptions dust(int rgb, float size) {
      return new DustParticleOptions(new Vector3f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F), size);
   }

   public static void tick() {
      Iterator<Fx> it = ACTIVE.iterator();
      while (it.hasNext()) {
         Fx f = it.next();
         DustParticleOptions main = dust(f.god.domain.accentColor, 1.6F * f.size);
         DustParticleOptions white = dust(0xFFFFFF, 1.0F * f.size);
         double r = 0.8 + f.age * 0.45;
         for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40.0;
            f.world.sendParticles(i % 4 == 0 ? white : main, f.at.x + Math.cos(a) * r, f.at.y + 0.2, f.at.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
         }
         for (int i = 0; i < 4; i++) {
            double a = f.age * 0.5 + Math.PI * i / 2.0;
            double h = f.age * 0.22;
            f.world.sendParticles(main, f.at.x + Math.cos(a) * 1.4, f.at.y + h, f.at.z + Math.sin(a) * 1.4, 3, 0.05, 0.05, 0.05, 0);
            f.world.sendParticles(f.god.domain.domainParticle(), f.at.x + Math.cos(-a) * 2.0, f.at.y + h, f.at.z + Math.sin(-a) * 2.0, 2, 0.1, 0.1, 0.1, 0.02);
         }
         if (f.age == 0) {
            f.world.sendParticles(ParticleTypes.FLASH, f.at.x, f.at.y + 1.5, f.at.z, 1, 0, 0, 0, 0);
         }
         if (++f.age >= 20) {
            it.remove();
         }
      }
   }
}
''')
f='god/GodPowers.java'
s=rd(f)
a=s.index('public static void castActivePower(ServerPlayer player, GodType god) {'); b=s.index('\n',a)+1
s=s[:b]+'''      PowerFx.start(player, god, com.pantheon.data.PantheonSavedData.get(player.server).getOrCreate(player.getUUID()).level(god));
      if (god == GodType.ETERNITY) {
         bigBang(player);
         return;
      }
'''+s[b:]
s=s.replace('''         if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
         }
''','''         boolean flies = god == GodType.ZEUS || god == GodType.KHONSHU || god == GodType.RA || god == GodType.APOLO || god == GodType.ETERNITY;
         if (!player.isCreative() && !player.isSpectator() && player.getAbilities().mayfly != flies) {
            player.getAbilities().mayfly = flies;
            if (!flies) {
               player.getAbilities().flying = false;
               player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false));
            }
            player.onUpdateAbilities();
         }
''')
a=s.index('   private static void pushOut(')
s=s[:a]+'''   private static void bigBang(ServerPlayer player) {
      ServerLevel world = player.serverLevel();
      for (LivingEntity t : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(32.0),
            e -> e != player && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof ServantEntity s && s.isEnemy())) {
         world.sendParticles(ParticleTypes.END_ROD, t.getX(), t.getY() + 1.0, t.getZ(), 40, 0.4, 1.0, 0.4, 0.2);
         t.hurt(world.damageSources().indirectMagic(player, player), 200.0F);
      }
      player.heal(player.getMaxHealth());
      world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 6.0, player.getZ(), 1, 0, 0, 0, 0);
      world.playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.0F, 1.0F);
      player.getCooldowns().addCooldown(ModItems.DIVINE_SCEPTER, GodType.ETERNITY.cooldownTicks);
   }

'''+s[a:]
s=s.replace('         switch (god) {\n            case ANUBIS:\n               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));','''         switch (god) {
            case ETERNITY:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 4, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, 3, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, dur, 9, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 3, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               break;
            case ANUBIS:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));''')
wr(f,s)

# ---- servos e capitao
f='entity/ServantEntity.java'
sub(f,'   private UUID ownerUuid;','   private boolean captain;\n   private UUID ownerUuid;')
sub(f,'      this.setItemSlot(EquipmentSlot.MAINHAND,','      if (!isEnemy) {\n         this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);\n      }\n      this.setItemSlot(EquipmentSlot.MAINHAND,')
s=rd(f); a=s.index('      Item[] armorSet = ModItems.getArmorSet'); b=s.index('      if (isEnemy) {\n         String prefix')
s=s[:a]+'''      this.wear(ModItems.getArmorSet(god));
'''+s[b:]
s=s.replace('   public GodType getGod() {','''   private void wear(Item[] set) {
      EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      for (int i = 0; i < 4; i++) {
         this.setItemSlot(slots[i], new ItemStack(set[i]));
         this.setDropChance(slots[i], 0.0F);
      }
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   public void makeCaptain() {
      this.captain = true;
      GodType god = this.getGod();
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.getCaptainWeapon(god)));
      this.wear(ModItems.getCaptainArmor(god));
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100.0);
      this.setHealth(100.0F);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(11.0);
      this.setOrder(this.getOrder(), this.targetPos);
   }

   public boolean isCaptain() {
      return this.captain;
   }

   public String title() {
      if (!this.captain) {
         return this.getGod().servantName;
      }
      return this.getGod() == GodType.KHONSHU ? "★ Capitão Cavaleiro da Lua" : "★ Capitão de " + this.getGod().displayName;
   }

   public GodType getGod() {''')
s=s.replace('Component.literal(this.getGod().servantName + " [" + order.label + "]")','Component.literal(this.title() + " [" + order.label + "]")')
s=s.replace('nbt.putBoolean("IsBoss", this.isBoss());','nbt.putBoolean("IsBoss", this.isBoss());\n      nbt.putBoolean("Captain", this.captain);').replace('super.readAdditionalSaveData(nbt);','super.readAdditionalSaveData(nbt);\n      this.captain = nbt.getBoolean("Captain");')
wr(f,s)
f='world/KingdomManager.java'
sub(f,'int current = getPlayerServants(world, player.getUUID()).size();','int current = (int) getPlayerServants(world, player.getUUID()).stream().filter(x -> !x.isCaptain()).count();')
sub(f,'   public static void setAllServantsOrder','''   public static void summonCaptain(ServerPlayer player, GodType god) {
      ServerLevel world = player.serverLevel();
      if (getPlayerServants(world, player.getUUID()).stream().anyMatch(ServantEntity::isCaptain)) {
         player.displayClientMessage(Component.literal("✦ Seu capitão já está com você!").withStyle(ChatFormatting.YELLOW), true);
         return;
      }
      ServantEntity captain = ModEntities.SERVANT.create(world);
      if (captain != null) {
         captain.moveTo(player.getX() + 2.0, player.getY(), player.getZ(), player.getYRot(), 0.0F);
         captain.configure(god, player.getUUID(), false, false);
         captain.makeCaptain();
         world.addFreshEntity(captain);
         world.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, captain.getX(), captain.getY() + 1.0, captain.getZ(), 60, 0.4, 0.8, 0.4, 0.3);
         world.playSound(null, player.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.0F, 0.8F);
         player.displayClientMessage(Component.literal("✦ " + captain.title() + " chegou!").withStyle(ChatFormatting.GOLD), false);
      }
   }

   public static void setAllServantsOrder''')
sub(f,'               pd.kingdomsConquered++;','               pd.kingdomsConquered++;\n               if (player != null) {\n                  com.pantheon.god.Levels.addXp(player, 40);\n               }')
sub(f,'if (g != playerGod &&','if (g != playerGod && g != GodType.ETERNITY &&')

# ---- Eternidade
open(J+'entity/EternityEntity.java','w').write('''package com.pantheon.entity;

import com.pantheon.network.PantheonNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EternityEntity extends PathfinderMob {
   public EternityEntity(EntityType<? extends EternityEntity> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.setNoGravity(true);
      this.setNoAi(true);
   }

   public static AttributeSupplier.Builder attributes() {
      return Mob.createMobAttributes();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount % 20 == 0
            && !this.level().getEntitiesOfClass(EternityEntity.class, this.getBoundingBox().inflate(4.0), e -> e.getId() < this.getId()).isEmpty()) {
         this.discard();
      }
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (player instanceof ServerPlayer sp) {
         PantheonNetwork.openGodScreen(sp);
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }
}
''')
open(J+'client/EternityRenderer.java','w').write('''package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pantheon.entity.EternityEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class EternityRenderer extends HumanoidMobRenderer<EternityEntity, HumanoidModel<EternityEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("pantheon", "textures/entity/eternity.png");

   public EternityRenderer(EntityRendererProvider.Context ctx) {
      super(ctx, new Sitting(ctx.bakeLayer(ModelLayers.PLAYER)), 0.0F);
   }

   private static class Sitting extends HumanoidModel<EternityEntity> {
      Sitting(ModelPart root) {
         super(root);
      }

      @Override
      public void setupAnim(EternityEntity e, float swing, float amount, float age, float headYaw, float headPitch) {
         this.riding = true;
         super.setupAnim(e, swing, amount, age, headYaw, headPitch);
      }
   }

   @Override
   public ResourceLocation getTextureLocation(EternityEntity entity) {
      return TEXTURE;
   }

   @Override
   protected void scale(EternityEntity entity, PoseStack pose, float delta) {
      pose.scale(9.0F, 9.0F, 9.0F);
      pose.translate(0.0F, 0.62F, 0.0F);
   }

   @Override
   protected int getBlockLightLevel(EternityEntity entity, BlockPos pos) {
      return 15;
   }
}
''')
open(J+'world/EternityRealm.java','w').write('''package com.pantheon.world;

import com.pantheon.data.PantheonSavedData;
import com.pantheon.entity.EternityEntity;
import com.pantheon.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class EternityRealm {
   public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("pantheon", "eternity"));

   public static void enter(ServerPlayer player) {
      ServerLevel realm = player.server.getLevel(KEY);
      if (realm == null) {
         player.displayClientMessage(Component.literal("A dimensão da Eternidade não carregou. Saia e entre no mundo de novo.").withStyle(ChatFormatting.RED), false);
         return;
      }
      if (player.level().dimension() != KEY) {
         PantheonSavedData data = PantheonSavedData.get(player.server);
         PantheonSavedData.PlayerData pd = data.getOrCreate(player.getUUID());
         pd.returnDim = player.level().dimension().location().toString();
         pd.returnX = player.getX();
         pd.returnY = player.getY();
         pd.returnZ = player.getZ();
         data.setDirty();
      }
      int y = realm.getMinBuildHeight() + 3;
      realm.getChunk(0, 0);
      realm.getChunk(0, 1);
      player.teleportTo(realm, 0.5, y, 0.5, 0.0F, -15.0F);
      if (realm.getEntitiesOfClass(EternityEntity.class, new AABB(-20, y - 10, -4, 20, y + 20, 40)).isEmpty()) {
         EternityEntity being = ModEntities.ETERNITY.create(realm);
         if (being != null) {
            being.moveTo(0.5, y - 1.0, 16.5, 180.0F, 0.0F);
            being.setYBodyRot(180.0F);
            being.setYHeadRot(180.0F);
            realm.addFreshEntity(being);
         }
      }
      realm.sendParticles(ParticleTypes.END_ROD, 0.5, y + 4.0, 12.0, 300, 14.0, 6.0, 8.0, 0.02);
      realm.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.4F, 1.4F);
      player.displayClientMessage(Component.literal("✦ A Eternidade espera por você. Clique nela com o botão direito.").withStyle(ChatFormatting.LIGHT_PURPLE), false);
   }

   public static void leave(ServerPlayer player) {
      PantheonSavedData.PlayerData pd = PantheonSavedData.get(player.server).getOrCreate(player.getUUID());
      ServerLevel target = pd.returnDim.isEmpty() ? null
         : player.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(pd.returnDim)));
      if (target != null) {
         player.teleportTo(target, pd.returnX, pd.returnY, pd.returnZ, player.getYRot(), 0.0F);
      } else {
         GodRealmManager.returnToOverworld(player);
      }
   }
}
''')
js={"ultrawarm":False,"natural":False,"coordinate_scale":1.0,"has_skylight":True,"has_ceiling":False,"ambient_light":0.6,"fixed_time":6000,"monster_spawn_light_level":0,"monster_spawn_block_light_limit":0,"piglin_safe":True,"bed_works":False,"respawn_anchor_works":False,"has_raids":False,"logical_height":256,"min_y":0,"height":256,"infiniburn":"#minecraft:infiniburn_overworld","effects":"minecraft:overworld"}
import os
D='src/main/resources/data/pantheon/'
os.makedirs(D+'dimension_type',exist_ok=True); os.makedirs(D+'dimension',exist_ok=True)
json.dump(js,open(D+'dimension_type/eternity.json','w'),indent=1)
json.dump({"type":"pantheon:eternity","generator":{"type":"minecraft:flat","settings":{"biome":"minecraft:the_void","layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:black_concrete","height":1},{"block":"minecraft:water","height":1}],"structure_overrides":[],"features":False,"lakes":False}}},open(D+'dimension/eternity.json','w'),indent=1)
f='entity/ModEntities.java'
sub(f,'   public static void init() {','''   public static final EntityType<EternityEntity> ETERNITY = Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      ResourceLocation.fromNamespaceAndPath("pantheon", "eternity"),
      Builder.<EternityEntity>of(EternityEntity::new, MobCategory.MISC).sized(5.0F, 14.0F).clientTrackingRange(10).build()
   );

   public static void init() {
      FabricDefaultAttributeRegistry.register(ETERNITY, EternityEntity.attributes());''')
f='client/PantheonClientMod.java'
sub(f,'      openGodsKey =','      EntityRendererRegistry.register(ModEntities.ETERNITY, EternityRenderer::new);\n      openGodsKey =')
sub(f,'client.setScreen(new GodSelectionScreen(lastKnownGod, lastConquered));\n            }\n\n            while (openCommandsKey','ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload("go_eternity"));\n            }\n\n            while (openCommandsKey')
sub(f,'lastConquered = payload.conquered();','lastConquered = payload.conquered();\n         levels = payload.levels();')
sub(f,'   public static void setLastKnownGod','''   private static String levels = "";

   public static int levelOf(GodType god) {
      String[] parts = levels.split(",");
      return god.ordinal() < parts.length && !parts[god.ordinal()].isEmpty() ? Integer.parseInt(parts[god.ordinal()]) : 1;
   }

   public static boolean eternityUnlocked() {
      for (GodType g : GodType.values()) {
         if (g != GodType.ETERNITY && levelOf(g) < 20) {
            return false;
         }
      }
      return true;
   }

   public static void setLastKnownGod''')

# ---- rede
f='network/PantheonNetwork.java'
s=rd(f)
a=s.index('                        if (!player.isCreative()) {'); b=s.index('                        KingdomManager.dismissServants(player);')
s=s[:a]+'''                        if (!player.isCreative() && player.level().dimension() != EternityRealm.KEY) {
                           player.displayClientMessage(Component.literal("✦ Só a Eternidade pode mudar o seu deus. Aperte [G] para ir até ela.").withStyle(ChatFormatting.RED), false);
                           return;
                        }
                        PantheonSavedData.PlayerData chosen = PantheonSavedData.get(context.server()).getOrCreate(player.getUUID());
                        if (god == GodType.ETERNITY && !player.isCreative() && !chosen.allMaxed()) {
                           return;
                        }

'''+s[b:]
s=s.replace('GodPowers.applyPassiveBuffs(player, god);\n                        player.displayClientMessage','GodPowers.applyPassiveBuffs(player, god);\n                        if (player.level().dimension() == EternityRealm.KEY) {\n                           EternityRealm.leave(player);\n                        }\n                        player.displayClientMessage',1)
s=s.replace('Você recebeu sua Armadura Divina, Voo e ','Você recebeu sua Armadura Divina e ')
for scr in('gods','commands'):
    s=s.replace(f'new PantheonNetwork.OpenScreenPayload("{scr}", pd.god.id, pd.kingdomsConquered)',f'new PantheonNetwork.OpenScreenPayload("{scr}", pd.god.id, pd.kingdomsConquered, levels(pd))')
s=s.replace('   public static void handleCommandAction','''   private static String levels(PantheonSavedData.PlayerData pd) {
      StringBuilder out = new StringBuilder();
      for (GodType g : GodType.values()) {
         out.append(pd.level(g)).append(',');
      }
      return out.toString();
   }

   public static void handleCommandAction''')
s=s.replace('         case "summon_3":','''         case "go_eternity":
            EternityRealm.enter(player);
            break;
         case "summon_captain":
            KingdomManager.summonCaptain(player, god);
            break;
         case "summon_3":''')
s=s.replace('OpenScreenPayload(String screenName, String currentGodId, int conquered)','OpenScreenPayload(String screenName, String currentGodId, int conquered, String levels)')
s=s.replace('PantheonNetwork.OpenScreenPayload::conquered,\n','PantheonNetwork.OpenScreenPayload::conquered,\n         ByteBufCodecs.STRING_UTF8,\n         PantheonNetwork.OpenScreenPayload::levels,\n')
wr(f,s); imp(f,'com.pantheon.world.EternityRealm')
f='item/PantheonTomeItem.java'
sub(f,'PantheonNetwork.openGodScreen(serverPlayer);','com.pantheon.world.EternityRealm.enter(serverPlayer);')
sub(f,'Clique direito para escolher seu Domínio e Deus','Clique direito para visitar a Eternidade')

# ---- telas
f='client/GodSelectionScreen.java'
sub(f,'GodDomain[] domains = GodDomain.values();','GodDomain[] domains = java.util.Arrays.stream(GodDomain.values())\n         .filter(x -> x != GodDomain.COSMIC || PantheonClientMod.eternityUnlocked()).toArray(GodDomain[]::new);')
sub(f,'String label = (g == this.selectedGod ? "★ " : "") + g.displayName;','String label = (g == this.selectedGod ? "★ " : "") + g.displayName + " (" + PantheonClientMod.levelOf(g) + ")";')
s=rd(f).replace('infoOffset + 86','infoOffset + 90'); wr(f,s)
f='client/CommandMenuScreen.java'
sub(f,'case DESERT -> "✦ Santuário do Deserto";','case DESERT -> "✦ Santuário do Deserto";\n         case ASGARD -> "⚔ Ir a Asgard";\n         case COSMIC -> "✦ Santuário Cósmico";')
sub(f,'int y = 46;','int y = 40;')
sub(f,'y += 29;\n      this.addRenderableWidget(Button.builder(Component.literal("Trocar Deus [G]"), b -> {\n         if (this.minecraft != null) {\n            this.minecraft.setScreen(new GodSelectionScreen(this.god, this.conquered));\n         }\n      }).bounds(cx - 75, y, 150, 20).build());',
 'y += 26;\n      this.addRenderableWidget(Button.builder(Component.literal("★ Invocar Capitão"), b -> this.sendAction("summon_captain")).bounds(colL, y, w, h).build());\n      this.addRenderableWidget(Button.builder(Component.literal("Visitar a Eternidade [G]"), b -> this.sendAction("go_eternity")).bounds(colR, y, w, h).build());')
s=rd(f).replace('ctx, "✦ ORDENS','ctx, "✦ ORDENS').replace('(máx. 9)','(máx. 9 + capitão)').replace('Construir Castelo/Reino','Castelo/Reino'); s=s.replace(', cx, 16,',', cx, 12,').replace(', cx, 29,',', cx, 24,'); wr(f,s)
f='world/GodRealmManager.java'
sub(f,'         case SUN: {','''         case ASGARD:
         case COSMIC: {
            ServerLevel world = player.server.getLevel(Level.OVERWORLD);
            if (world == null) {
               return;
            }
            BlockPos at = new BlockPos(player.getBlockX(), 220, player.getBlockZ());
            buildSafePlatform(world, at, god.domain, true);
            player.teleportTo(world, at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 0.5, 0.0F, 0.0F);
            player.displayClientMessage(Component.literal("✦ Bem-vindo a " + god.domain.displayName + ", " + god.displayName + "!").withStyle(ChatFormatting.GOLD), false);
            break;
         }
         case SUN: {''')
s=rd(f); a=s.index('   private static void buildSafePlatform'); b=s.index('   private static void buildMoonPlatform')
s=s[:a]+'''   private static void buildSafePlatform(ServerLevel world, BlockPos center, GodDomain d, boolean clouds) {
      int R = 11;
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double dist = Math.sqrt(x * x + z * z);
            if (dist > R + 0.4) {
               continue;
            }
            BlockState floor = dist > R - 1 || Math.abs(dist - 6) < 0.5 ? d.trimBlock.defaultBlockState()
               : x == 0 || z == 0 ? d.detailBlock.defaultBlockState() : d.primaryBlock.defaultBlockState();
            world.setBlock(center.offset(x, 0, z), floor, 3);
            world.setBlock(center.offset(x, -1, z), d.secondaryBlock.defaultBlockState(), 3);
            for (int y = 1; y <= 8; y++) {
               world.setBlock(center.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
            }
         }
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + Math.PI / 8;
         BlockPos p = center.offset((int) Math.round(Math.cos(a) * 9), 0, (int) Math.round(Math.sin(a) * 9));
         for (int y = 1; y <= 5; y++) {
            world.setBlock(p.above(y), d.pillarBlock.defaultBlockState(), 3);
         }
         world.setBlock(p.above(6), d.trimBlock.defaultBlockState(), 3);
         world.setBlock(p.above(7), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
      }
   }

'''+s[b:]
wr(f,s); imp(f,'net.minecraft.world.level.block.state.BlockState')

# ---- principal
f='PantheonMod.java'
sub(f,'         StructureBuilder.tick(server);','         StructureBuilder.tick(server);\n         com.pantheon.god.PowerFx.tick();')
sub(f,'      CommandRegistrationCallback.EVENT','''      net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, victim) -> {
         if (killer instanceof ServerPlayer player) {
            int xp = victim.getMaxHealth() >= 150.0F ? 40
               : victim instanceof com.pantheon.entity.ServantEntity s && s.isEnemy() ? 5
               : victim instanceof net.minecraft.world.entity.monster.Enemy ? 2 : 1;
            com.pantheon.god.Levels.addXp(player, xp);
         }
      });
      // Atalho para testar (so com cheats): /panteaonivel 20 poe todos os deuses nesse nivel.
      CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
         Commands.literal("panteaonivel").requires(src -> src.hasPermission(2))
            .then(Commands.argument("nivel", IntegerArgumentType.integer(1, 20)).executes(ctx -> {
               ServerPlayer p = ctx.getSource().getPlayerOrException();
               PantheonSavedData data = PantheonSavedData.get(p.server);
               java.util.Arrays.fill(data.getOrCreate(p.getUUID()).levels, IntegerArgumentType.getInteger(ctx, "nivel"));
               data.setDirty();
               return 1;
            }))));
      CommandRegistrationCallback.EVENT''')

# ---- castelos
f='world/StructureBuilder.java'
s=rd(f)
s=s.replace('BlockState b = x == 0 && y == 4 ? light :','BlockState b = x == 0 && y == 4 ? Blocks.SEA_LANTERN.defaultBlockState() :')
s=s.replace('list.add(new StructureBuilder.BlockPlacement(center.offset(0, 6, -1), light));','list.add(new StructureBuilder.BlockPlacement(center.offset(0, 6, -1), trim));')
a=s.index('   public static List<StructureBuilder.BlockPlacement> generateCastle'); b=s.index('   public static List<StructureBuilder.BlockPlacement> generateEnemyFortress')
s=s[:a]+'''   private static void put(List<BlockPlacement> list, BlockPos c, int x, int y, int z, BlockState state) {
      list.add(new BlockPlacement(c.offset(x, y, z), state));
   }

   private static void hangingLantern(List<BlockPlacement> list, BlockPos c, int x, int top, int z, int chain) {
      for (int i = 0; i < chain; i++) {
         put(list, c, x, top - i, z, Blocks.CHAIN.defaultBlockState());
      }
      put(list, c, x, top - chain, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   public static List<BlockPlacement> generateCastle(BlockPos c, GodDomain d, Direction face) {
      List<BlockPlacement> list = new ArrayList<>();
      BlockState primary = d.primaryBlock.defaultBlockState();
      BlockState secondary = d.secondaryBlock.defaultBlockState();
      BlockState trim = d.trimBlock.defaultBlockState();
      BlockState pillar = d.pillarBlock.defaultBlockState();
      BlockState carpet = d.carpetBlock.defaultBlockState();
      BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState();
      BlockState air = Blocks.AIR.defaultBlockState();
      BlockState glass = (d == GodDomain.UNDERWORLD ? Blocks.RED_STAINED_GLASS : d == GodDomain.OCEAN ? Blocks.CYAN_STAINED_GLASS
         : d == GodDomain.ASGARD ? Blocks.LIME_STAINED_GLASS : d == GodDomain.COSMIC ? Blocks.PURPLE_STAINED_GLASS
         : d == GodDomain.MOON || d == GodDomain.SKY ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS).defaultBlockState();
      int R = 11;

      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            put(list, c, x, -1, z, secondary);
            put(list, c, x, 0, z, (x + z) % 2 == 0 ? primary : secondary);
            for (int y = 1; y <= 20; y++) {
               put(list, c, x, y, z, air);
            }
         }
      }
      // muralhas com pilares, janelas e ameias
      for (int i = -R; i <= R; i++) {
         for (int y = 1; y <= 9; y++) {
            BlockState b = y == 9 || y == 1 ? trim : Math.abs(i) % 5 == 0 ? pillar
               : y >= 4 && y <= 6 && Math.abs(i) % 5 >= 2 && Math.abs(i) % 5 <= 3 ? glass : primary;
            put(list, c, i, y, -R, b);
            put(list, c, -R, y, i, b);
            put(list, c, R, y, i, b);
            boolean gate = Math.abs(i) <= 2 && y <= 5 - (Math.abs(i) == 2 ? 1 : 0);
            put(list, c, i, y, R, gate ? air : Math.abs(i) == 3 && y < 8 ? trim : b);
         }
         if (i % 2 == 0) {
            put(list, c, i, 10, -R, primary);
            put(list, c, i, 10, R, primary);
            put(list, c, -R, 10, i, primary);
            put(list, c, R, 10, i, primary);
         }
      }
      // tapete da entrada ao trono e postes com lanternas
      for (int z = 3; z <= R; z++) {
         for (int x = -1; x <= 1; x++) {
            put(list, c, x, 1, z, carpet);
         }
      }
      for (int z = 3; z <= R - 3; z += 3) {
         for (int x : new int[]{-4, 4}) {
            put(list, c, x, 1, z, trim);
            put(list, c, x, 2, z, pillar);
            put(list, c, x, 3, z, lantern);
         }
      }
      hangingLantern(list, c, -3, 8, R + 1, 1);
      hangingLantern(list, c, 3, 8, R + 1, 1);
      put(list, c, -3, 9, R + 1, trim);
      put(list, c, 3, 9, R + 1, trim);
      // torres redondas com telhado em cone
      for (int sx : new int[]{-R, R}) {
         for (int sz : new int[]{-R, R}) {
            for (int dx = -3; dx <= 3; dx++) {
               for (int dz = -3; dz <= 3; dz++) {
                  double dist = Math.sqrt(dx * dx + dz * dz);
                  for (int y = 1; y <= 14; y++) {
                     if (dist > 2.2 && dist <= 3.3) {
                        boolean window = (dx == 0 || dz == 0) && (y == 7 || y == 11);
                        put(list, c, sx + dx, y, sz + dz, window ? glass : y == 14 || y == 9 ? trim : secondary);
                     }
                  }
                  for (int h = 0; h <= 4; h++) {
                     double r = 3.8 - h * 0.85;
                     if (dist <= r && dist > r - 1.3) {
                        put(list, c, sx + dx, 15 + h, sz + dz, h % 2 == 0 ? trim : primary);
                     }
                  }
               }
            }
            put(list, c, sx, 19, sz, pillar);
            put(list, c, sx, 20, sz, lantern);
         }
      }
      // salao do trono
      for (int x : new int[]{-6, 6}) {
         for (int z : new int[]{-8, -3, 2}) {
            for (int y = 1; y <= 10; y++) {
               put(list, c, x, y, z, y == 1 || y == 10 ? trim : pillar);
            }
         }
      }
      for (int x = -7; x <= 7; x++) {
         for (int z = -9; z <= 3; z++) {
            boolean rim = Math.abs(x) == 7 || z == -9 || z == 3;
            put(list, c, x, 11, z, rim ? trim : (x == 0 || z == -3) ? secondary : d.isAquatic() ? glass : primary);
         }
      }
      list.addAll(generateGiantThrone(c.offset(0, 0, -5), d, Direction.SOUTH));
      for (int x : new int[]{-4, 4}) {
         hangingLantern(list, c, x, 10, -5, 2);
         hangingLantern(list, c, x, 10, 0, 2);
      }
      crown(list, c, d, trim, glass);
      return list;
   }

   // Topo diferente para cada area.
   private static void crown(List<BlockPlacement> list, BlockPos c, GodDomain d, BlockState trim, BlockState glass) {
      for (int x = -6; x <= 6; x++) {
         for (int z = -9; z <= 3; z++) {
            int zz = z + 3;
            double dist = Math.sqrt(x * x + zz * zz);
            int h = switch (d) {
               case DESERT -> 6 - Math.max(Math.abs(x), Math.abs(zz));
               case OCEAN, COSMIC -> dist <= 6 ? (int) Math.round(Math.sqrt(36 - dist * dist)) : -1;
               case ASGARD -> Math.abs(zz) <= 6 ? 6 - Math.abs(x) : -1;
               default -> -1;
            };
            if (h >= 0) {
               put(list, c, x, 12 + h, z, d == GodDomain.OCEAN || d == GodDomain.COSMIC ? glass : h % 2 == 0 ? trim : d.primaryBlock.defaultBlockState());
            }
         }
      }
      if (d == GodDomain.MOON || d == GodDomain.SUN) {
         for (int x = -5; x <= 5; x++) {
            for (int y = -5; y <= 5; y++) {
               double dist = Math.sqrt(x * x + y * y);
               boolean shape = d == GodDomain.SUN ? dist <= 3.5 || (dist <= 5.5 && (x == 0 || y == 0 || Math.abs(x) == Math.abs(y)))
                  : dist <= 5 && Math.sqrt((x - 2) * (x - 2) + (y - 1) * (y - 1)) > 3.8;
               if (shape) {
                  put(list, c, x, 18 + y, -3, trim);
               }
            }
         }
         put(list, c, 0, 12, -3, trim);
      }
      if (d == GodDomain.SKY || d == GodDomain.UNDERWORLD) {
         int[][] spikes = {{0, -3, 8}, {-5, -8, 5}, {5, -8, 5}, {-5, 2, 5}, {5, 2, 5}};
         for (int[] s : spikes) {
            for (int y = 0; y < s[2]; y++) {
               put(list, c, s[0], 12 + y, s[1], d.pillarBlock.defaultBlockState());
            }
            put(list, c, s[0], 12 + s[2], s[1], Blocks.SOUL_LANTERN.defaultBlockState());
         }
      }
   }

'''+s[b:]
s=s.replace('BlockPos flag = center.offset(0, 11, 9);','BlockPos flag = center.offset(0, 11, 11);')
wr(f,s); imp(f,'net.minecraft.world.level.block.LanternBlock')
p='src/main/resources/fabric.mod.json'
m=json.load(open(p)); m['authors']=['Claude','0The_Alan0']; m['version']='1.2.0'
json.dump(m,open(p,'w'),indent=1,ensure_ascii=False)
for p in('build.gradle','.github/workflows/build.yml'):
    s=open(p).read().replace('1.1.0','1.2.0'); open(p,'w').write(s)
