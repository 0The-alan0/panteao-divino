package com.pantheon.entity;

import com.pantheon.data.PantheonSavedData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Samsara: luta como a Morte e, na metade da vida, renasce como a Vida.
public class SamsaraBossEntity extends Monster {
   public static final int IDLE = 0, SOULS = 1, SCYTHE = 2, GRAVES = 3, ARMY = 4, DIVE = 5,
      ROOTS = 6, PETALS = 7, PILLARS = 8, BLOOM = 9, TRANSFORM = 10;
   private static final EntityDataAccessor<Integer> FORM = SynchedEntityData.defineId(SamsaraBossEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(SamsaraBossEntity.class, EntityDataSerializers.INT);

   private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("boss.pantheon.death"),
      BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_12);
   private BlockPos home;
   private int timer, attackT, lastAttack, alone;
   private float bloomDamage;
   private final List<Vec3[]> bolts = new ArrayList<>();   // {posicao, velocidade}
   private final List<Vec3> marks = new ArrayList<>();

   public SamsaraBossEntity(EntityType<? extends SamsaraBossEntity> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
      this.xpReward = 500;
   }

   public static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 800.0).add(Attributes.ARMOR, 8.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 48.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FORM, 0);
      builder.define(ATTACK, IDLE);
   }

   public int form() { return this.entityData.get(FORM); }
   public int attack() { return this.entityData.get(ATTACK); }

   public void setHome(BlockPos pos) { this.home = pos; }

   // usado pelas fotos de teste
   public void show(int form, int attack) {
      this.entityData.set(FORM, form);
      this.entityData.set(ATTACK, attack);
   }

   @Override
   protected void registerGoals() {}

   @Override
   public boolean removeWhenFarAway(double d) { return false; }

   @Override
   public boolean shouldBeSaved() { return false; }

   @Override
   public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean kill = source.is(DamageTypes.GENERIC_KILL);
      if (!kill && (this.attack() == TRANSFORM || source.is(DamageTypes.IN_WALL) || source.getEntity() == this)) {
         return false;
      }
      if (!kill) {
         amount = Math.min(amount, 30.0F);   // ninguem derruba o ciclo num golpe so
         float half = this.getMaxHealth() / 2;
         if (this.form() == 0 && this.getHealth() - amount * 0.8F <= half) {
            this.setHealth(half);
            this.begin(TRANSFORM);
            return false;
         }
      }
      float before = this.getHealth();
      boolean hit = super.hurt(source, amount);
      this.bloomDamage += Math.max(0, before - this.getHealth());
      return hit;
   }

   @Override
   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bar.addPlayer(player);
   }

   @Override
   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bar.removePlayer(player);
   }

   private List<ServerPlayer> foes(ServerLevel w) {
      return w.players().stream().filter(p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(this) < 48 * 48).toList();
   }

   private void begin(int attack) {
      this.entityData.set(ATTACK, attack);
      this.attackT = 0;
      this.bolts.clear();
      this.marks.clear();
      this.bloomDamage = 0;
   }

   private void sound(SoundEvent s, float pitch) {
      this.level().playSound(null, this.blockPosition(), s, SoundSource.HOSTILE, 2.0F, pitch);
   }

   private void puff(ServerLevel w, ParticleOptions p, Vec3 at, int n, double spread, double speed) {
      w.sendParticles(p, at.x, at.y, at.z, n, spread, spread, spread, speed);
   }

   private void circle(ServerLevel w, ParticleOptions p, Vec3 c, double r) {
      for (int i = 0; i < 32; i++) {
         double a = Math.PI * 2 * i / 32;
         w.sendParticles(p, c.x + Math.cos(a) * r, c.y + 0.2, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
      }
   }

   private void damage(ServerPlayer p, float amount) {
      p.hurt(this.damageSources().indirectMagic(this, this), amount);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!(this.level() instanceof ServerLevel w)) {
         return;
      }
      this.timer++;
      if (this.home == null) {
         this.home = this.blockPosition().below(3);
      }
      this.bar.setProgress(this.getHealth() / this.getMaxHealth());
      List<ServerPlayer> foes = this.foes(w);
      if (foes.isEmpty()) {
         if (++this.alone > 200) {
            this.discard();
         }
         return;
      }
      this.alone = 0;
      ServerPlayer target = foes.get((this.timer / 200) % foes.size());
      this.lookAt(target, 30.0F, 30.0F);
      this.yBodyRot = this.getYRot();

      // flutua em volta do centro da arena
      double a = this.timer * 0.015;
      Vec3 want = Vec3.atBottomCenterOf(this.home).add(Math.cos(a) * 6, this.attack() == TRANSFORM ? 6 : 2.5 + Math.sin(a * 3), Math.sin(a) * 6);
      if (this.attack() == DIVE && this.attackT > 20 && this.attackT < 45) {
         want = target.position();
      }
      Vec3 step = want.subtract(this.position()).scale(this.attack() == DIVE ? 0.18 : 0.06);
      this.setDeltaMovement(step);

      Vec3 mid = this.position().add(0, 3, 0);
      if (this.timer % 4 == 0) {
         this.puff(w, this.form() == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.CHERRY_LEAVES, mid, 6, 1.6, 0.02);
      }
      boolean rage = this.getHealth() < this.getMaxHealth() * (this.form() == 0 ? 0.75F : 0.25F);
      if (this.attack() == IDLE) {
         if (++this.attackT >= (rage ? 25 : 45)) {
            int[] pool = this.form() == 0 ? (rage ? new int[]{SOULS, SCYTHE, GRAVES, ARMY, DIVE} : new int[]{SOULS, SCYTHE, GRAVES})
               : (rage ? new int[]{ROOTS, PETALS, PILLARS, BLOOM} : new int[]{ROOTS, PETALS, PILLARS});
            int next;
            do {
               next = pool[this.random.nextInt(pool.length)];
            } while (next == this.lastAttack);
            this.lastAttack = next;
            this.begin(next);
         }
         return;
      }
      int t = this.attackT++;
      switch (this.attack()) {
         case SOULS -> {   // almas teleguiadas
            if (t < 40 && t % 8 == 0) {
               Vec3 side = new Vec3(this.random.nextDouble() - 0.5, 0.6, this.random.nextDouble() - 0.5);
               this.bolts.add(new Vec3[]{mid.add(side.scale(4)), side.scale(0.5)});
               this.sound(SoundEvents.SOUL_ESCAPE.value(), 0.6F);
            }
            for (var it = this.bolts.iterator(); it.hasNext(); ) {
               Vec3[] b = it.next();
               b[1] = b[1].scale(0.9).add(target.getEyePosition().subtract(b[0]).normalize().scale(0.07));
               b[0] = b[0].add(b[1]);
               this.puff(w, ParticleTypes.SCULK_SOUL, b[0], 3, 0.15, 0.0);
               this.puff(w, ParticleTypes.SOUL_FIRE_FLAME, b[0], 4, 0.1, 0.01);
               for (ServerPlayer p : foes) {
                  if (p.getBoundingBox().inflate(0.6).contains(b[0])) {
                     this.damage(p, 8.0F);
                     p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                     it.remove();
                     break;
                  }
               }
            }
            if (t > 100) {
               this.begin(IDLE);
            }
         }
         case SCYTHE -> {   // ceifada em area, com aviso no chao
            Vec3 feet = new Vec3(this.getX(), this.home.getY() + 1, this.getZ());
            if (t < 25 && t % 3 == 0) {
               this.circle(w, ParticleTypes.FLAME, feet, 9);
            }
            if (t == 25) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.4F);
               for (double r = 2; r <= 9; r += 1.4) {
                  this.circle(w, ParticleTypes.SWEEP_ATTACK, feet, r);
               }
               EffectEntity.spawn(w, feet, EffectEntity.WAVE, 0xC01030, 25, 9.0F);
               for (ServerPlayer p : foes) {
                  if (p.position().subtract(feet).horizontalDistance() < 9 && p.getY() < feet.y + 4) {
                     this.damage(p, 14.0F);
                     Vec3 out = p.position().subtract(feet).normalize();
                     p.push(out.x * 1.6, 0.6, out.z * 1.6);
                     p.hurtMarked = true;
                  }
               }
            }
            if (t > 40) {
               this.begin(IDLE);
            }
         }
         case GRAVES -> {   // covas abrindo debaixo dos pes
            if (t == 0 || t == 30) {
               this.marks.clear();
               for (ServerPlayer p : foes) {
                  Vec3 m = new Vec3(p.getX(), this.home.getY() + 1, p.getZ());
                  this.marks.add(m);
                  EffectEntity.spawn(w, m, EffectEntity.PORTAL, 0x900020, 30, 3.0F);
               }
            }
            if (t == 20 || t == 50) {
               this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 0.6F);
               for (Vec3 m : this.marks) {
                  for (int i = 0; i < 9; i++) {
                     double ang = i * Math.PI / 4, r = i == 8 ? 0 : 1.8;
                     w.addFreshEntity(new EvokerFangs(w, m.x + Math.cos(ang) * r, m.y, m.z + Math.sin(ang) * r, (float) ang, 0, this));
                  }
                  this.puff(w, ParticleTypes.SOUL, m.add(0, 1, 0), 40, 1.2, 0.08);
               }
            }
            if (t > 65) {
               this.begin(IDLE);
            }
         }
         case ARMY -> {   // exercito de ossos
            if (t == 10 && w.getEntitiesOfClass(WitherSkeleton.class, new AABB(this.home).inflate(20)).size() < 4) {
               this.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 0.5F);
               for (int i = 0; i < 3; i++) {
                  WitherSkeleton s = EntityType.WITHER_SKELETON.create(w);
                  if (s != null) {
                     s.moveTo(this.home.getX() + 0.5 + (i - 1) * 5, this.home.getY() + 1, this.home.getZ() - 4, 0, 0);
                     s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
                     s.setDropChance(EquipmentSlot.MAINHAND, 0);
                     s.setTarget(target);
                     w.addFreshEntity(s);
                     this.puff(w, ParticleTypes.SOUL_FIRE_FLAME, s.position().add(0, 1, 0), 40, 0.5, 0.05);
                  }
               }
            }
            if (t > 30) {
               this.begin(IDLE);
            }
         }
         case DIVE -> {   // mergulho
            if (t < 20) {
               this.puff(w, ParticleTypes.LARGE_SMOKE, mid, 12, 1.5, 0.02);
            }
            if (t == 20) {
               this.sound(SoundEvents.PHANTOM_SWOOP, 0.4F);
            }
            if (t > 20 && t < 45) {
               this.puff(w, ParticleTypes.SOUL_FIRE_FLAME, mid, 20, 1.2, 0.05);
               for (ServerPlayer p : foes) {
                  if (p.getBoundingBox().intersects(this.getBoundingBox().inflate(0.5))) {
                     this.damage(p, 12.0F);
                  }
               }
            }
            if (t > 55) {
               this.begin(IDLE);
            }
         }
         case ROOTS -> {   // raizes que prendem
            if (t == 5 || t == 25 || t == 45) {
               this.sound(SoundEvents.ROOTS_BREAK, 0.6F);
               for (ServerPlayer p : foes) {
                  Vec3 from = new Vec3(this.getX(), this.home.getY() + 1, this.getZ());
                  Vec3 dir = new Vec3(p.getX() - from.x, 0, p.getZ() - from.z).normalize();
                  double len = Math.hypot(p.getX() - from.x, p.getZ() - from.z) + 2;
                  for (double d = 1.5; d < len; d += 1.2) {
                     Vec3 at = from.add(dir.scale(d));
                     w.addFreshEntity(new EvokerFangs(w, at.x, at.y, at.z, (float) Math.atan2(dir.z, dir.x), (int) (d / 1.2), this));
                     this.puff(w, ParticleTypes.HAPPY_VILLAGER, at.add(0, 0.5, 0), 5, 0.3, 0.0);
                  }
                  p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
               }
            }
            if (t > 70) {
               this.begin(IDLE);
            }
         }
         case PETALS -> {   // tempestade de petalas em espiral
            for (int i = 0; i < 6; i++) {
               double r = 2 + (t % 60) * 0.2, ang = t * 0.3 + i * Math.PI / 3;
               Vec3 at = new Vec3(this.getX() + Math.cos(ang) * r, this.home.getY() + 2, this.getZ() + Math.sin(ang) * r);
               this.puff(w, ParticleTypes.CHERRY_LEAVES, at, 6, 0.4, 0.05);
               this.puff(w, ParticleTypes.END_ROD, at, 1, 0.1, 0.0);
               for (ServerPlayer p : foes) {
                  if (t % 10 == 0 && p.position().add(0, 1, 0).distanceTo(at) < 2.5) {
                     this.damage(p, 7.0F);
                     p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 1));
                  }
               }
            }
            if (t % 15 == 0) {
               this.sound(SoundEvents.CHERRY_LEAVES_BREAK, 0.5F);
            }
            if (t > 90) {
               this.begin(IDLE);
            }
         }
         case PILLARS -> {   // pilares de luz
            if (t == 0 || t == 35) {
               this.marks.clear();
               for (ServerPlayer p : foes) {
                  this.marks.add(new Vec3(p.getX(), this.home.getY() + 1, p.getZ()));
               }
               for (int i = 0; i < (rage ? 8 : 4); i++) {
                  this.marks.add(Vec3.atBottomCenterOf(this.home).add(this.random.nextInt(25) - 12, 1, this.random.nextInt(22) - 11));
               }
               for (Vec3 m : this.marks) {
                  EffectEntity.spawn(w, m, EffectEntity.MARK, 0xFFE060, 25, 2.5F);
               }
               this.sound(SoundEvents.BEACON_AMBIENT, 1.8F);
            }
            if (t == 25 || t == 60) {
               this.sound(SoundEvents.BEACON_POWER_SELECT, 1.5F);
               for (Vec3 m : this.marks) {
                  EffectEntity.spawn(w, m, EffectEntity.BEAM, 0x90FF70, 20, 1.6F);
                  for (ServerPlayer p : foes) {
                     if (p.position().subtract(m).horizontalDistance() < 2.5) {
                        this.damage(p, 13.0F);
                        p.igniteForSeconds(2.0F);
                     }
                  }
               }
            }
            if (t > 75) {
               this.begin(IDLE);
            }
         }
         case BLOOM -> {   // se cura; bata forte para interromper
            if (t == 0) {
               this.sound(SoundEvents.TOTEM_USE, 0.8F);
               EffectEntity.spawn(w, new Vec3(this.getX(), this.home.getY() + 1, this.getZ()), EffectEntity.MARK, 0x60FF80, 100, 7.0F);
            }
            this.puff(w, ParticleTypes.HAPPY_VILLAGER, mid, 8, 2.2, 0.0);
            this.puff(w, ParticleTypes.HEART, mid.add(0, 2, 0), t % 10 == 0 ? 4 : 0, 1.5, 0.0);
            if (t % 10 == 0) {
               this.heal(6.0F);
            }
            if (this.bloomDamage >= 40) {
               this.sound(SoundEvents.GLASS_BREAK, 0.5F);
               this.puff(w, ParticleTypes.EXPLOSION, mid, 5, 1.5, 0.0);
               this.begin(IDLE);
            } else if (t > 100) {
               this.begin(IDLE);
            }
         }
         case TRANSFORM -> {
            this.puff(w, ParticleTypes.SOUL, mid, 20, 2.5, 0.1);
            this.puff(w, ParticleTypes.END_ROD, mid, 10, 0.5, 0.25);
            if (t == 0) {
               this.sound(SoundEvents.WITHER_DEATH, 0.7F);
               EffectEntity.spawn(w, this.position(), EffectEntity.COSMOS, 0, 60, 8.0F);
               for (WitherSkeleton s : w.getEntitiesOfClass(WitherSkeleton.class, new AABB(this.home).inflate(24))) {
                  s.discard();
               }
            }
            if (t == 50) {
               this.entityData.set(FORM, 1);
               this.bar.setName(Component.translatable("boss.pantheon.life"));
               this.bar.setColor(BossEvent.BossBarColor.GREEN);
               this.sound(SoundEvents.TOTEM_USE, 0.6F);
               EffectEntity.spawn(w, new Vec3(this.getX(), this.home.getY() + 1, this.getZ()), EffectEntity.WAVE, 0x80FF80, 40, 16.0F);
               this.puff(w, ParticleTypes.TOTEM_OF_UNDYING, mid, 300, 1.0, 0.8);
            }
            if (t > 80) {
               this.begin(IDLE);
            }
         }
         default -> this.begin(IDLE);
      }
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.level() instanceof ServerLevel w) {
         PantheonSavedData data = PantheonSavedData.get(w.getServer());
         for (ServerPlayer p : w.players()) {
            if (p.distanceToSqr(this) < 64 * 64) {
               data.getOrCreate(p.getUUID()).samsara = true;
               p.displayClientMessage(Component.translatable("msg.pantheon.samsara_won").withStyle(ChatFormatting.LIGHT_PURPLE), false);
            }
         }
         data.setDirty();
         this.spawnAtLocation(new ItemStack(Items.NETHER_STAR));
         EffectEntity.spawn(w, this.position(), EffectEntity.COSMOS, 0, 80, 14.0F);
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
   }
}
