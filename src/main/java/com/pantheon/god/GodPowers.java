package com.pantheon.god;

import com.pantheon.entity.ServantEntity;
import com.pantheon.item.ModItems;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GodPowers {
   private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

   public static void tryCastActivePower(ServerPlayer player, GodType god) {
      long now = player.level().getGameTime();
      long readyAt = COOLDOWNS.getOrDefault(player.getUUID(), 0L);
      if (now < readyAt) {
         double secs = (double)(readyAt - now) / 20.0;
         player.displayClientMessage(Component.literal(String.format("⏳ Poder recarregando: %.1fs", secs)).withStyle(ChatFormatting.YELLOW), true);
      } else {
         COOLDOWNS.put(player.getUUID(), now + (long)god.cooldownTicks);
         castActivePower(player, god);
      }
   }

   public static void applyPassiveBuffs(ServerPlayer player, GodType god) {
      if (god != null) {
         resize(player, god);
         int dur = 280;
         boolean flies = god == GodType.ZEUS || god == GodType.KHONSHU || god == GodType.RA || god == GodType.APOLO || god.isCosmic()
            || god == GodType.HERMES || god == GodType.BOREAS || god == GodType.BLAZE;
         if (!player.isCreative() && !player.isSpectator() && player.getAbilities().mayfly != flies) {
            player.getAbilities().mayfly = flies;
            if (!flies) {
               player.getAbilities().flying = false;
               player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false));
            }
            player.onUpdateAbilities();
         }

         player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, 1, true, false));
         player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, dur, 1, true, false));
         levelBuffs(player, god, dur);
         switch (god) {
            case GOLEM:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, dur, 3, true, false));
               break;
            case BLAZE:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, dur, 0, true, false));
               break;
            case ENDERMAN:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 2, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               break;
            case STEVE:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, dur, 2, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, 2, true, false));
               break;
            case ALEX:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, dur, 0, true, false));
               break;
            case SKADI:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 0, true, false));
               break;
            case QUIONE:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 0, true, false));
               break;
            case BOREAS:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 1, true, false));
               break;
            case ATENA:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               break;
            case HERMES:
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 2, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 1, true, false));
               break;
            case HEFESTO:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, dur, 0, true, false));
               break;
            case GALACTON:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 3, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, dur, 7, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 2, true, false));
               break;
            case SAMSARA:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 3, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, dur, 8, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 2, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               break;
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
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 0, true, false));
               break;
            case SETH:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 1, true, false));
               break;
            case KHONSHU:
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               break;
            case ARTEMIS:
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               break;
            case RA:
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 0, true, false));
               break;
            case APOLO:
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.GLOWING, dur, 0, true, false));
               break;
            case POSEIDON:
               player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               break;
            case SOBEK:
               player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 0, true, false));
               break;
            case ZEUS:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 1, true, false));
               break;
            case THOR:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 2, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 0, true, false));
               break;
            case ODIN:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 2, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               break;
            case LOKI:
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 1, true, false));
               break;
            case HADES:
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, dur, 0, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 1, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 360, 0, true, false));
               break;
            case ARES:
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 2, true, false));
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 1, true, false));
         }
      }
   }

   // Niveis 10 e 20 dao mais coracoes, regeneracao, forca e defesa
   private static void levelBuffs(ServerPlayer player, GodType god, int dur) {
      if (god.isCosmic()) {
         return;
      }
      int level = com.pantheon.data.PantheonSavedData.get(player.server).getOrCreate(player.getUUID()).level(god);
      if (level < 10) {
         return;
      }
      boolean max = level >= 20;
      player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, dur, max ? 8 : 4, true, false));
      player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, max ? 2 : 1, true, false));
      player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, max ? 3 : 2, true, false));
      player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, max ? 2 : 1, true, false));
      player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, max ? 1 : 0, true, false));
   }

   private static void vanillaPower(ServerPlayer player, GodType god) {
      ServerLevel world = player.serverLevel();
      Vec3 o = player.position();
      if (god == GodType.ENDERMAN) {
         Vec3 eye = player.getEyePosition();
         var hit = world.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(player.getViewVector(1.0F).scale(32.0)),
            net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
         Vec3 to = hit.getLocation().subtract(player.getViewVector(1.0F).scale(1.0));
         world.sendParticles(ParticleTypes.PORTAL, o.x, o.y + 1.0, o.z, 60, 0.4, 0.8, 0.4, 0.3);
         player.teleportTo(to.x, to.y, to.z);
         player.resetFallDistance();
         world.sendParticles(ParticleTypes.PORTAL, to.x, to.y + 1.0, to.z, 60, 0.4, 0.8, 0.4, 0.3);
         world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
      } else {
         var particle = god == GodType.BLAZE ? ParticleTypes.FLAME : god == GodType.ALEX ? ParticleTypes.SPLASH : ParticleTypes.CAMPFIRE_COSY_SMOKE;
         world.sendParticles(particle, o.x, o.y + 0.5, o.z, 150, 5.0, 0.8, 5.0, 0.05);
         world.playSound(null, player.blockPosition(), god == GodType.BLAZE ? SoundEvents.BLAZE_SHOOT
            : god == GodType.ALEX ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2F, 0.7F);
         for (LivingEntity t : enemies(player, 12.0)) {
            t.hurt(world.damageSources().playerAttack(player), god == GodType.GOLEM ? 26.0F : 20.0F);
            if (god == GodType.BLAZE) {
               t.igniteForSeconds(8.0F);
            } else {
               pushOut(o, t, god == GodType.ALEX ? 2.2 : 1.2, god == GodType.ALEX ? 0.5 : 1.1);
            }
         }
         if (god == GodType.ALEX) {
            player.heal(14.0F);
         }
      }
   }

   public static void castActivePower(ServerPlayer player, GodType god) {
      if (god.isVanilla()) {
         vanillaPower(player, god);
         return;
      }
      PowerFx.start(player, god, com.pantheon.data.PantheonSavedData.get(player.server).getOrCreate(player.getUUID()).level(god));
      if (god == GodType.GALACTON) {
         devour(player);
         return;
      }
      if (god == GodType.SAMSARA) {
         cycle(player);
         return;
      }
      if (god == GodType.ETERNITY) {
         bigBang(player);
         return;
      }
      if (god == GodType.SKADI || god == GodType.QUIONE || god == GodType.BOREAS || god == GodType.ATENA || god == GodType.HERMES || god == GodType.HEFESTO) {
         newGodPower(player, god);
         return;
      }
      ServerLevel world = player.serverLevel();
      Vec3 origin = player.position();
      Vec3 look = player.getViewVector(1.0F);
      Vec3 targetCenter = origin.add(look.scale(6.5));
      AABB area = new AABB(targetCenter.x - 9.0, targetCenter.y - 5.0, targetCenter.z - 9.0, targetCenter.x + 9.0, targetCenter.y + 6.0, targetCenter.z + 9.0);
      List<LivingEntity> targets = world.getEntitiesOfClass(
         LivingEntity.class, area, e -> e != player && (!(e instanceof ServantEntity s) || !player.getUUID().equals(s.getOwnerUuid()) || s.isEnemy())
      );
      switch (god) {
         case ANUBIS:
            world.sendParticles(ParticleTypes.SOUL, targetCenter.x, targetCenter.y + 1.0, targetCenter.z, 70, 4.0, 1.5, 4.0, 0.08);
            world.sendParticles(ParticleTypes.LARGE_SMOKE, targetCenter.x, targetCenter.y + 0.5, targetCenter.z, 55, 4.0, 1.0, 4.0, 0.04);
            world.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1.2F, 0.6F);

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().magic(), 20.0F);
               t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 0));
               t.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1));
               pushOut(origin, t, 1.5, 0.55);
            }

            player.displayClientMessage(Component.literal("✦ Anúbis lançou o Julgamento de Areia!").withStyle(ChatFormatting.GOLD), true);
            break;
         case SETH:
            world.sendParticles(ParticleTypes.CLOUD, origin.x, origin.y + 1.0, origin.z, 80, 5.0, 1.5, 5.0, 0.14);
            world.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.2F, 1.1F);

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().magic(), 18.0F);
               pushOut(origin, t, 2.2, 0.8);
            }

            player.displayClientMessage(Component.literal("✦ Seth invocou o Vendaval Árido!").withStyle(ChatFormatting.YELLOW), true);
            break;
         case KHONSHU:
            world.sendParticles(ParticleTypes.END_ROD, targetCenter.x, targetCenter.y + 1.2, targetCenter.z, 85, 4.5, 1.5, 4.5, 0.14);
            world.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.3F, 1.4F);
            player.heal(12.0F);

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().magic(), 22.0F);
               t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            }

            player.displayClientMessage(Component.literal("☾ Khonshu cortou os céus com Lâminas Lunares!").withStyle(ChatFormatting.AQUA), true);
            break;
         case ARTEMIS:
            world.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.2F, 1.3F);

            for (int i = -3; i <= 3; i++) {
               Arrow arrow = new Arrow(world, player, new ItemStack(Items.ARROW), null);
               arrow.pickup = Pickup.CREATIVE_ONLY;
               arrow.shootFromRotation(player, player.getXRot() - 1.0F, player.getYRot() + (float)i * 6.0F, 0.0F, 3.2F, 0.6F);
               arrow.setBaseDamage(12.0);
               world.addFreshEntity(arrow);
            }

            world.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getEyeY(), player.getZ(), 28, 1.0, 0.4, 1.0, 0.05);
            player.displayClientMessage(Component.literal("☾ Ártemis disparou Chuva de Flechas de Prata!").withStyle(ChatFormatting.WHITE), true);
            break;
         case RA:
            world.sendParticles(ParticleTypes.FLAME, targetCenter.x, targetCenter.y + 1.0, targetCenter.z, 90, 4.5, 1.8, 4.5, 0.12);
            world.sendParticles(ParticleTypes.LAVA, targetCenter.x, targetCenter.y + 0.5, targetCenter.z, 30, 3.0, 1.0, 3.0, 0.06);
            world.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.3F, 0.7F);

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().inFire(), 22.0F);
               t.igniteForSeconds(8.0F);
            }

            player.displayClientMessage(Component.literal("☀ Rá liberou o Raio Solar!").withStyle(ChatFormatting.GOLD), true);
            break;
         case APOLO:
            world.sendParticles(ParticleTypes.WAX_ON, player.getX(), player.getY() + 1.0, player.getZ(), 70, 5.0, 1.5, 5.0, 0.1);
            world.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.3F, 1.1F);
            player.heal(20.0F);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 2));
            AABB allyBox = player.getBoundingBox().inflate(18.0);

            for (ServantEntity ally : world.getEntitiesOfClass(ServantEntity.class, allyBox, s -> !s.isEnemy() && player.getUUID().equals(s.getOwnerUuid()))) {
               ally.heal(30.0F);
               ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 2));
            }

            player.displayClientMessage(Component.literal("☀ Apolo abençoou você e seu exército!").withStyle(ChatFormatting.YELLOW), true);
            break;
         case POSEIDON:
            world.sendParticles(ParticleTypes.SPLASH, targetCenter.x, targetCenter.y + 1.0, targetCenter.z, 120, 5.0, 2.0, 5.0, 0.25);
            world.sendParticles(ParticleTypes.BUBBLE_POP, targetCenter.x, targetCenter.y + 1.0, targetCenter.z, 60, 4.0, 2.0, 4.0, 0.15);
            world.playSound(null, player.blockPosition(), (SoundEvent)SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 1.2F, 1.0F);

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().magic(), 22.0F);
               pushOut(origin, t, 2.0, 0.65);
            }

            int n = 0;

            for (LivingEntity t : targets) {
               if (n++ >= 3) {
                  break;
               }

               spawnLightning(world, t.blockPosition());
            }

            player.displayClientMessage(Component.literal("≈ Poseidon invocou um Maremoto Abissal!").withStyle(ChatFormatting.DARK_AQUA), true);
            break;
         case SOBEK:
            world.sendParticles(ParticleTypes.SPLASH, origin.x, origin.y + 1.0, origin.z, 80, 4.0, 1.2, 4.0, 0.22);
            world.playSound(null, player.blockPosition(), SoundEvents.DOLPHIN_SPLASH, SoundSource.PLAYERS, 1.3F, 0.8F);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 2));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 1));

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().magic(), 20.0F);
               pushOut(origin, t, 1.9, 0.5);
            }

            player.displayClientMessage(Component.literal("≈ Sobek liberou a Fúria do Rio!").withStyle(ChatFormatting.AQUA), true);
            break;
         case ZEUS:
            int strikes = 0;

            for (LivingEntity t : targets) {
               if (strikes++ >= 6) {
                  break;
               }

               spawnLightning(world, t.blockPosition());
               t.hurt(world.damageSources().lightningBolt(), 20.0F);
            }

            if (strikes == 0) {
               spawnLightning(world, BlockPos.containing(targetCenter));
            }

            player.displayClientMessage(Component.literal("⚡ Zeus lançou o Julgamento do Olimpo!").withStyle(ChatFormatting.AQUA), true);
            break;
         case THOR:
            Vec3 launch = look.scale(2.1);
            player.setDeltaMovement(launch.x, Math.max(0.35, launch.y + 0.2), launch.z);
            player.hurtMarked = true;
            spawnLightning(world, BlockPos.containing(targetCenter));
            world.sendParticles(ParticleTypes.ELECTRIC_SPARK, targetCenter.x, targetCenter.y + 1.0, targetCenter.z, 90, 4.0, 2.0, 4.0, 0.25);
            world.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.2F, 0.9F);

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().lightningBolt(), 24.0F);
               pushOut(origin, t, 2.0, 0.65);
            }

            player.displayClientMessage(Component.literal("⚡ Thor disparou com o Mjölnir!").withStyle(ChatFormatting.BLUE), true);
            break;
         case ODIN:
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 2));
            int strikes2 = 0;

            for (LivingEntity t : targets) {
               if (strikes2++ >= 5) {
                  break;
               }

               spawnLightning(world, t.blockPosition());
               t.hurt(world.damageSources().magic(), 22.0F);
               t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
            }

            world.sendParticles(ParticleTypes.END_ROD, origin.x, origin.y + 1.2, origin.z, 60, 4.0, 1.5, 4.0, 0.12);
            world.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.8F, 1.2F);
            player.displayClientMessage(Component.literal("⚡ Odin liberou a Ira de Asgard!").withStyle(ChatFormatting.GOLD), true);
            break;
         case LOKI:
            world.sendParticles(ParticleTypes.WITCH, origin.x, origin.y + 1.0, origin.z, 70, 3.0, 1.5, 3.0, 0.1);
            world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.1F, 1.2F);
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 160, 0, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 2, false, false));

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().magic(), 18.0F);
               t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 0));
               t.addEffect(new MobEffectInstance(MobEffects.POISON, 140, 1));
            }

            Vec3 blink = origin.add(look.scale(5.0));
            player.teleportTo(blink.x, Math.max(origin.y, blink.y), blink.z);
            player.displayClientMessage(Component.literal("✦ Loki lançou uma Ilusão Sombria!").withStyle(ChatFormatting.GREEN), true);
            break;
         case HADES:
            world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, targetCenter.x, targetCenter.y + 1.0, targetCenter.z, 100, 4.5, 1.8, 4.5, 0.12);
            world.playSound(null, player.blockPosition(), SoundEvents.GHAST_SCREAM, SoundSource.PLAYERS, 0.8F, 0.6F);
            float healed = 0.0F;

            for (LivingEntity t : targets) {
               t.hurt(world.damageSources().magic(), 22.0F);
               t.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1));
               t.igniteForSeconds(6.0F);
               healed += 3.0F;
            }

            if (healed > 0.0F) {
               player.heal(Math.min(18.0F, healed));
            }

            player.displayClientMessage(Component.literal("☠ Hades liberou as Chamas das Almas!").withStyle(ChatFormatting.DARK_RED), true);
            break;
         case ARES:
            world.sendParticles(ParticleTypes.ANGRY_VILLAGER, player.getX(), player.getY() + 1.5, player.getZ(), 35, 3.0, 1.5, 3.0, 0.06);
            world.playSound(null, player.blockPosition(), (SoundEvent)SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.2F, 1.0F);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 3));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 2));
            AABB allyBox2 = player.getBoundingBox().inflate(24.0);

            for (ServantEntity ally : world.getEntitiesOfClass(ServantEntity.class, allyBox2, s -> !s.isEnemy() && player.getUUID().equals(s.getOwnerUuid()))) {
               ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 2));
               ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 1));
               ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
            }

            player.displayClientMessage(Component.literal("⚔ Ares soltou o Grito de Guerra! Exército imparável!").withStyle(ChatFormatting.RED), true);
      }

      
   }

   private static void newGodPower(ServerPlayer player, GodType god) {
      ServerLevel world = player.serverLevel();
      if (god == GodType.HERMES) {
         Vec3 dash = player.getLookAngle().scale(2.8);
         player.setDeltaMovement(dash.x, Math.max(0.3, dash.y), dash.z);
         player.hurtMarked = true;
         player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 3));
         player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0));
      }
      if (god == GodType.ATENA) {
         player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 3));
         player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 2));
      }
      for (LivingEntity t : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(god == GodType.HERMES ? 4.0 : 12.0),
            e -> e != player && e.isAlive() && (e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof ServantEntity s && s.isEnemy()))) {
         t.hurt(world.damageSources().indirectMagic(player, player), 18.0F);
         if (god == GodType.SKADI || god == GodType.QUIONE || god == GodType.BOREAS) {
            t.setTicksFrozen(400);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 3));
         }
         if (god == GodType.QUIONE) {
            t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 0));
         }
         if (god == GodType.BOREAS) {
            pushOut(player.position(), t, 3.0, 0.8);
         }
         if (god == GodType.HEFESTO) {
            t.igniteForSeconds(8.0F);
         }
         world.sendParticles(god.domain.domainParticle(), t.getX(), t.getY() + 1.0, t.getZ(), 30, 0.4, 0.7, 0.4, 0.05);
      }
      net.minecraft.core.particles.ParticleOptions cloud = god == GodType.HEFESTO ? ParticleTypes.LAVA : god.domain.domainParticle();
      world.sendParticles(cloud, player.getX(), player.getY() + 1.5, player.getZ(), 200, 6.0, 1.5, 6.0, 0.05);
      world.playSound(null, player.blockPosition(), god.domain == com.pantheon.god.GodDomain.WINTER ? SoundEvents.GLASS_BREAK : SoundEvents.FIRECHARGE_USE,
         SoundSource.PLAYERS, 1.2F, 0.7F);
      
   }

   private static void bigBang(ServerPlayer player) {
      ServerLevel world = player.serverLevel();
      for (LivingEntity t : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(32.0),
            e -> e != player && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof ServantEntity s && s.isEnemy())) {
         world.sendParticles(ParticleTypes.END_ROD, t.getX(), t.getY() + 1.0, t.getZ(), 40, 0.4, 1.0, 0.4, 0.2);
         t.hurt(world.damageSources().indirectMagic(player, player), 200.0F);
      }
      player.heal(player.getMaxHealth());
      world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 6.0, player.getZ(), 1, 0, 0, 0, 0);
      world.playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.0F, 1.0F);
      
   }

   private static void devour(ServerPlayer player) {
      ServerLevel world = player.serverLevel();
      for (LivingEntity t : enemies(player, 24.0)) {
         Vec3 pull = player.position().subtract(t.position()).normalize().scale(1.6);
         t.push(pull.x, 0.5, pull.z);
         t.hurtMarked = true;
         t.hurt(world.damageSources().indirectMagic(player, player), 40.0F);
         player.heal(6.0F);
         world.sendParticles(ParticleTypes.REVERSE_PORTAL, t.getX(), t.getY() + 1.0, t.getZ(), 60, 0.3, 0.8, 0.3, 0.2);
      }
      world.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.6F, 0.6F);
   }

   // A Eternidade fica do tamanho dela no trono; Galacton e gigante.
   public static void resize(ServerPlayer player, GodType god) {
      double size = god == GodType.ETERNITY ? 8.0 : god == GodType.GALACTON ? 2.5 : 1.0;
      var a = net.minecraft.world.entity.ai.attributes.Attributes.SCALE;
      set(player, a, size);
      set(player, net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT, size > 4 ? 4.0 : 0.6);
      set(player, net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE, size > 4 ? 24.0 : 4.5);
      set(player, net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE, size > 4 ? 20.0 : 3.0);
      set(player, net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE, size > 4 ? 40.0 : 3.0);
   }

   private static void set(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
      var i = p.getAttribute(a);
      if (i != null) {
         i.setBaseValue(v);
      }
   }

   private static final Map<UUID, Long> RAY_COOLDOWN = new HashMap<>();

   // Segundo poder do Galacton: raio devorador na direcao do olhar
   public static void devourRay(ServerPlayer player) {
      long now = player.level().getGameTime();
      if (now < RAY_COOLDOWN.getOrDefault(player.getUUID(), 0L)) {
         return;
      }
      RAY_COOLDOWN.put(player.getUUID(), now + 120L);
      ServerLevel world = player.serverLevel();
      Vec3 from = player.getEyePosition(), dir = player.getLookAngle();
      java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
      for (double d = 3; d <= 48; d += 1.0) {
         Vec3 p = from.add(dir.scale(d));
         world.sendParticles(ParticleTypes.DRAGON_BREATH, p.x, p.y, p.z, 6, 0.3, 0.3, 0.3, 0.01);
         world.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.02);
         hit.addAll(world.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(2.0),
            e -> e != player && e.isAlive() && !(e instanceof ServantEntity s && player.getUUID().equals(s.getOwnerUuid()))));
      }
      for (LivingEntity t : hit) {
         t.hurt(world.damageSources().indirectMagic(player, player), 60.0F);
         player.heal(8.0F);
      }
      Vec3 end = from.add(dir.scale(48));
      com.pantheon.entity.EffectEntity.spawn(world, end, com.pantheon.entity.EffectEntity.WAVE, 0xB040FF, 30, 8.0F);
      world.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.2F, 0.7F);
   }

   private static final Map<UUID, Long> FORM_COOLDOWN = new HashMap<>();

   public static void changeForm(ServerPlayer player) {
      long now = player.level().getGameTime();
      if (now < FORM_COOLDOWN.getOrDefault(player.getUUID(), 0L)) {
         return;
      }
      FORM_COOLDOWN.put(player.getUUID(), now + 30L);
      var data = com.pantheon.data.PantheonSavedData.get(player.server);
      var pd = data.getOrCreate(player.getUUID());
      pd.form = 1 - pd.form;
      data.setDirty();
      boolean life = pd.form == 1;
      com.pantheon.item.ModItems.swapForm(player, life);
      ServerLevel world = player.serverLevel();
      com.pantheon.entity.EffectEntity.spawn(world, player.position(), com.pantheon.entity.EffectEntity.WAVE, life ? 0x60FF80 : 0xC01030, 30, 6.0F);
      world.sendParticles(life ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.SOUL, player.getX(), player.getY() + 1, player.getZ(), 80, 0.8, 1.0, 0.8, 0.08);
      world.playSound(null, player.blockPosition(), life ? SoundEvents.TOTEM_USE : SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.8F, 1.2F);
      player.displayClientMessage(Component.translatable(life ? "msg.pantheon.form_life" : "msg.pantheon.form_death"), true);
   }

   // X do Samsara: muda com a forma
   private static void cycle(ServerPlayer player) {
      ServerLevel world = player.serverLevel();
      boolean life = com.pantheon.data.PantheonSavedData.get(player.server).getOrCreate(player.getUUID()).form == 1;
      com.pantheon.entity.EffectEntity.spawn(world, player.position(), com.pantheon.entity.EffectEntity.WAVE, life ? 0x80FF60 : 0x900020, 40, 14.0F);
      if (life) {
         player.heal(player.getMaxHealth());
         player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 4));
         for (LivingEntity t : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(16.0),
               e -> e instanceof net.minecraft.world.entity.player.Player || e instanceof ServantEntity s && !s.isEnemy())) {
            t.heal(t.getMaxHealth());
            t.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
         }
         world.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1, player.getZ(), 300, 7, 1.5, 7, 0.1);
         world.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2F, 1.4F);
      }
      for (LivingEntity t : enemies(player, 16.0)) {
         if (life) {
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 6));
            t.hurt(world.damageSources().indirectMagic(player, player), 15.0F);
         } else {
            t.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 3));
            t.hurt(world.damageSources().indirectMagic(player, player), 70.0F);
            player.heal(5.0F);
            world.sendParticles(ParticleTypes.SCULK_SOUL, t.getX(), t.getY() + 1, t.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
         }
      }
      if (!life) {
         world.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1.2F, 0.5F);
      }
   }

   private static List<LivingEntity> enemies(ServerPlayer player, double range) {
      return player.serverLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
         e -> e != player && e.isAlive() && (e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof ServantEntity s && s.isEnemy()));
   }

   // Segundo poder da Eternidade: os quatro planetas, um atras do outro.
   private static final Map<UUID, Long> PLANET_COOLDOWN = new HashMap<>();
   private static final Map<UUID, Integer> VOLLEY = new HashMap<>();

   public static void castPlanets(ServerPlayer player) {
      long now = player.level().getGameTime();
      if (now < PLANET_COOLDOWN.getOrDefault(player.getUUID(), 0L)) {
         return;
      }
      PLANET_COOLDOWN.put(player.getUUID(), now + 100L);
      VOLLEY.put(player.getUUID(), 0);
   }

   public static void tickPlanets(net.minecraft.server.MinecraftServer server) {
      for (var it = VOLLEY.entrySet().iterator(); it.hasNext(); ) {
         var e = it.next();
         ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
         int age = e.getValue();
         if (p == null || age > 24) {
            it.remove();
            continue;
         }
         if (age % 8 == 0) {
            var planet = new com.pantheon.entity.PlanetEntity(p.level(), p, age / 8);
            planet.shootFromRotation(p, p.getXRot(), p.getYRot(), 0.0F, 1.8F, 0.5F);
            p.level().addFreshEntity(planet);
            p.level().playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.0F, 1.4F);
         }
         e.setValue(age + 1);
      }
   }

   private static void pushOut(Vec3 origin, LivingEntity target, double horiz, double vert) {
      Vec3 diff = target.position().subtract(origin);
      if (diff.lengthSqr() < 0.01) {
         diff = new Vec3(1.0, 0.0, 0.0);
      }

      Vec3 push = diff.normalize().scale(horiz);
      target.push(push.x, vert, push.z);
      target.hurtMarked = true;
   }

   private static void spawnLightning(ServerLevel world, BlockPos pos) {
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(world);
      if (bolt != null) {
         bolt.moveTo((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);
         bolt.setVisualOnly(true);
         world.addFreshEntity(bolt);
      }
   }
}
