package com.pantheon.entity;

import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import com.pantheon.world.KingdomManager;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class ServantEntity extends PathfinderMob {
   private static final EntityDataAccessor<String> GOD_ID = SynchedEntityData.defineId(ServantEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> IS_ENEMY = SynchedEntityData.defineId(ServantEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_BOSS = SynchedEntityData.defineId(ServantEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<String> ORDER_NAME = SynchedEntityData.defineId(ServantEntity.class, EntityDataSerializers.STRING);
   private boolean captain;
   private UUID ownerUuid;
   private BlockPos targetPos;
   private int workTimer = 0;
   private int gatherTimer = 0;
   private int scanTimer = 0;

   public ServantEntity(EntityType<? extends PathfinderMob> entityType, Level world) {
      super(entityType, world);
      this.setPersistenceRequired();
   }

   public static Builder createServantAttributes() {
      return PathfinderMob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 40.0)
         .add(Attributes.MOVEMENT_SPEED, 0.31)
         .add(Attributes.ATTACK_DAMAGE, 7.0)
         .add(Attributes.FOLLOW_RANGE, 48.0)
         .add(Attributes.ARMOR, 6.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(GOD_ID, GodType.ANUBIS.id);
      builder.define(IS_ENEMY, false);
      builder.define(IS_BOSS, false);
      builder.define(ORDER_NAME, ServantOrder.FOLLOW.name());
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector
         .addGoal(
            2,
            new NearestAttackableTargetGoal(
               this,
               ServantEntity.class,
               10,
               true,
               false,
               e -> {
                  if (e instanceof ServantEntity other
                     && other.isEnemy() != this.isEnemy()
                     && (this.isEnemy() || this.ownerUuid == null || !this.ownerUuid.equals(other.getOwnerUuid()))) {
                     return true;
                  }

                  return false;
               }
            )
         );
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Monster.class, 10, true, false, e -> !this.isEnemy()));
   }

   public void configure(GodType god, UUID ownerUuid, boolean isEnemy, boolean isBoss) {
      this.ownerUuid = ownerUuid;
      this.entityData.set(GOD_ID, god.id);
      this.entityData.set(IS_ENEMY, isEnemy);
      this.entityData.set(IS_BOSS, isBoss);
      if (isBoss) {
         AttributeInstance hp = this.getAttribute(Attributes.MAX_HEALTH);
         if (hp != null) {
            hp.setBaseValue(120.0);
         }

         this.setHealth(120.0F);
         AttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (dmg != null) {
            dmg.setBaseValue(12.0);
         }

         AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
         if (armor != null) {
            armor.setBaseValue(14.0);
         }
      }

      if (!isEnemy) {
         this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      }
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(isBoss ? ModItems.getWeaponForGod(god) : ModItems.getServantWeapon(god)));
      this.wear(isBoss ? ModItems.getArmorSet(god) : ModItems.getServantArmor(god));
      if (isEnemy) {
         String prefix = isBoss ? "♛ Rei Inimigo de " : "Guarda Inimigo de ";
         this.setCustomName(
            Component.literal(prefix + god.displayName)
               .withStyle(new ChatFormatting[]{isBoss ? ChatFormatting.DARK_RED : ChatFormatting.RED, isBoss ? ChatFormatting.BOLD : ChatFormatting.RESET})
         );
         this.setCustomNameVisible(true);
         this.setOrder(ServantOrder.GUARD, this.blockPosition());
      } else {
         this.setCustomName(Component.literal(god.servantName).withStyle(ChatFormatting.GOLD));
         this.setCustomNameVisible(true);
         this.setOrder(ServantOrder.FOLLOW, null);
      }
   }

   private void wear(Item[] set) {
      EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      for (int i = 0; i < 4; i++) {
         this.setItemSlot(slots[i], new ItemStack(set[i]));
         this.setDropChance(slots[i], 0.0F);
      }
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   public void makeGuard() {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.GUARD_SWORD));
      this.wear(ModItems.GUARD_ARMOR);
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

   public GodType getGod() {
      GodType g = GodType.fromId((String)this.entityData.get(GOD_ID));
      return g != null ? g : GodType.ANUBIS;
   }

   public GodDomain getDomain() {
      return this.getGod().domain;
   }

   public boolean isEnemy() {
      return (Boolean)this.entityData.get(IS_ENEMY);
   }

   public boolean isBoss() {
      return (Boolean)this.entityData.get(IS_BOSS);
   }

   public UUID getOwnerUuid() {
      return this.ownerUuid;
   }

   public ServantOrder getOrder() {
      return ServantOrder.fromName((String)this.entityData.get(ORDER_NAME));
   }

   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   public void setOrder(ServantOrder order, BlockPos pos) {
      this.entityData.set(ORDER_NAME, order.name());
      this.targetPos = pos;
      if (!this.isEnemy()) {
         this.setCustomName(Component.literal(this.title() + " [" + order.label + "]").withStyle(ChatFormatting.GOLD));
      }
   }

   public boolean isPushedByFluid() {
      return !this.getDomain().isAquatic() && super.isPushedByFluid();
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount % 5 == 0 && this.isInWall()) {
         this.escapeWall();
      }
      if (this.captain && this.tickCount % 100 == 0 && this.level() instanceof net.minecraft.server.level.ServerLevel world) {
         CaptainPower.use(world, this);
      }
      if (!this.level().isClientSide) {
         ServerLevel world = (ServerLevel)this.level();
         if (this.getDomain().isAquatic()) {
            this.setAirSupply(this.getMaxAirSupply());
            this.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 120, 0, true, false));
            this.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 120, 0, true, false));
         }

         if (this.tickCount % 20 == 0) {
            world.sendParticles(this.getDomain().domainParticle(), this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.25, 0.3, 0.25, 0.01);
         }

         if (this.isEnemy()) {
            if (++this.scanTimer >= 25) {
               this.scanTimer = 0;
               if (this.getTarget() == null) {
                  Player p = world.getNearestPlayer(this, 18.0);
                  if (p != null && !p.isCreative() && !p.isSpectator()) {
                     this.setTarget(p);
                  }
               }
            }
         } else {
            ServerPlayer owner = this.ownerUuid != null ? world.getServer().getPlayerList().getPlayer(this.ownerUuid) : null;
            ServantOrder order = this.getOrder();
            switch (order) {
               case FOLLOW:
                  if (owner != null && this.getTarget() == null) {
                     double distSqx = this.distanceToSqr(owner);
                     if (distSqx > 900.0) {
                        this.moveTo(owner.getX() + (this.random.nextDouble() - 0.5) * 3.0, owner.getY(), owner.getZ() + (this.random.nextDouble() - 0.5) * 3.0);
                     } else if (distSqx > 25.0) {
                        this.getNavigation().moveTo(owner, 1.25);
                     }
                  }
                  break;
               case GUARD:
                  if (this.targetPos != null
                     && this.getTarget() == null
                     && this.distanceToSqr((double)this.targetPos.getX(), (double)this.targetPos.getY(), (double)this.targetPos.getZ()) > 49.0) {
                     this.getNavigation().moveTo((double)this.targetPos.getX() + 0.5, (double)this.targetPos.getY(), (double)this.targetPos.getZ() + 0.5, 1.15);
                  }
                  break;
               case ATTACK_KINGDOM:
                  if (this.targetPos != null) {
                     double distSq = this.distanceToSqr((double)this.targetPos.getX(), (double)this.targetPos.getY(), (double)this.targetPos.getZ());
                     if (this.getTarget() == null && distSq > 16.0) {
                        this.getNavigation()
                           .moveTo((double)this.targetPos.getX() + 0.5, (double)this.targetPos.getY(), (double)this.targetPos.getZ() + 0.5, 1.35);
                     }

                     if (++this.scanTimer >= 15) {
                        this.scanTimer = 0;
                        AABB box = this.getBoundingBox().inflate(24.0);
                        List<ServantEntity> enemies = world.getEntitiesOfClass(ServantEntity.class, box, ServantEntity::isEnemy);
                        if (!enemies.isEmpty()) {
                           this.setTarget((LivingEntity)enemies.get(0));
                        }
                     }
                  }
                  break;
               case WORK_BUILD:
                  if (this.targetPos != null) {
                     if (this.distanceToSqr((double)this.targetPos.getX(), (double)this.targetPos.getY(), (double)this.targetPos.getZ()) > 36.0) {
                        this.getNavigation()
                           .moveTo((double)this.targetPos.getX() + 0.5, (double)this.targetPos.getY(), (double)this.targetPos.getZ() + 0.5, 1.3);
                     }

                     if (++this.workTimer >= 14) {
                        this.workTimer = 0;
                        this.swing(InteractionHand.MAIN_HAND);
                        world.sendParticles(this.getDomain().domainParticle(), this.getX(), this.getY() + 1.2, this.getZ(), 3, 0.3, 0.3, 0.3, 0.02);
                     }
                  }
                  break;
               case GATHER:
                  if (++this.gatherTimer >= 200 && owner != null) {
                     this.gatherTimer = 0;
                     ItemStack gift = Loot.roll(this.getDomain(), this.random);
                     if (!owner.getInventory().add(gift)) {
                        owner.drop(gift, false);
                     }

                     owner.displayClientMessage(
                        Component.literal("✦ " + this.getGod().servantName + " trouxe: " + gift.getCount() + "x ")
                           .withStyle(ChatFormatting.GOLD)
                           .append(gift.getHoverName()),
                        true
                     );
                     this.swing(InteractionHand.MAIN_HAND);
                  }
            }
         }
      }
   }

   private void escapeWall() {
      for (int r = 1; r <= 8; r++) {
         for (int dy = 0; dy <= 3; dy++) {
            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  BlockPos p = this.blockPosition().offset(dx, dy, dz);
                  AABB at = this.getDimensions(this.getPose()).makeBoundingBox(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                  if (!this.level().getBlockState(p.below()).isAir() && this.level().noCollision(this, at)) {
                     this.teleportTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                     this.getNavigation().stop();
                     return;
                  }
               }
            }
         }
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
         return false;
      }
      return !this.isEnemy() && this.ownerUuid != null && source.getEntity() instanceof Player p && this.ownerUuid.equals(p.getUUID())
         ? false
         : super.hurt(source, amount);
   }

   public void die(DamageSource damageSource) {
      super.die(damageSource);
      if (!this.level().isClientSide && this.isEnemy() && this.level() instanceof ServerLevel sw) {
         KingdomManager.onEnemyGuardKilled(sw, this.blockPosition(), this.ownerUuid);
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putString("GodId", (String)this.entityData.get(GOD_ID));
      nbt.putBoolean("IsEnemy", this.isEnemy());
      nbt.putBoolean("IsBoss", this.isBoss());
      nbt.putBoolean("Captain", this.captain);
      nbt.putString("Order", this.getOrder().name());
      if (this.ownerUuid != null) {
         nbt.putUUID("OwnerUuid", this.ownerUuid);
      }

      if (this.targetPos != null) {
         nbt.putInt("TargetX", this.targetPos.getX());
         nbt.putInt("TargetY", this.targetPos.getY());
         nbt.putInt("TargetZ", this.targetPos.getZ());
      }
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.captain = nbt.getBoolean("Captain");
      if (nbt.contains("GodId")) {
         this.entityData.set(GOD_ID, nbt.getString("GodId"));
      }

      if (nbt.contains("IsEnemy")) {
         this.entityData.set(IS_ENEMY, nbt.getBoolean("IsEnemy"));
      }

      if (nbt.contains("IsBoss")) {
         this.entityData.set(IS_BOSS, nbt.getBoolean("IsBoss"));
      }

      if (nbt.contains("Order")) {
         this.entityData.set(ORDER_NAME, nbt.getString("Order"));
      }

      if (nbt.contains("OwnerUuid")) {
         this.ownerUuid = nbt.getUUID("OwnerUuid");
      }

      if (nbt.contains("TargetX")) {
         this.targetPos = new BlockPos(nbt.getInt("TargetX"), nbt.getInt("TargetY"), nbt.getInt("TargetZ"));
      }
   }
}
