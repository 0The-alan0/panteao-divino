package com.pantheon.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.pantheon.entity.ModEntities;
import com.pantheon.god.GodType;
import com.pantheon.network.PantheonNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class PantheonClientMod implements ClientModInitializer {
   private static KeyMapping openGodsKey;
   private static KeyMapping openCommandsKey;
   private static KeyMapping summonKey;
   private static KeyMapping powerKey;
   private static KeyMapping changeKey;
   private static GodType lastKnownGod = GodType.ANUBIS;
   private static int lastConquered = 0;

   private static String levels = "";

   public static String vassals() {
      int i = levels.indexOf('|');
      return i < 0 ? "" : levels.substring(i + 1);
   }

   public static int levelOf(GodType god) {
      String[] parts = levels.split("\\|")[0].split(",");
      return god.ordinal() < parts.length && !parts[god.ordinal()].isEmpty() ? Integer.parseInt(parts[god.ordinal()]) : 1;
   }

   public static boolean cosmosUnlocked() {
      int n = 0;
      for (GodType g : GodType.values()) {
         if (!g.isCosmic() && !g.isVanilla() && levelOf(g) >= 10) {
            n++;
         }
      }
      return n >= 3;
   }

   public static boolean samsaraUnlocked() {
      String[] parts = levels.split("\\|")[0].split(",");
      int i = GodType.values().length;
      return i < parts.length && parts[i].equals("1");
   }

   public static boolean vanillaUnlocked() {
      String[] parts = levels.split("\\|")[0].split(",");
      int i = GodType.values().length + 1;
      return i < parts.length && parts[i].equals("1");
   }

   public static int levelTenCount() {
      int n = 0;
      for (GodType g : GodType.values()) {
         if (!g.isCosmic() && !g.isVanilla() && levelOf(g) >= 10) {
            n++;
         }
      }
      return n;
   }

   public static void setLastKnownGod(GodType god) {
      if (god != null) {
         lastKnownGod = god;
      }
   }

   public void onInitializeClient() {
      EntityRendererRegistry.register(ModEntities.SERVANT, ServantEntityRenderer::new);
      EntityRendererRegistry.register(ModEntities.SEAT, NoopRenderer::new);
      EntityRendererRegistry.register(ModEntities.THROWN_WEAPON, ThrownWeaponRenderer::new);
      EntityRendererRegistry.register(ModEntities.VOID_ARROW, VoidArrowRenderer::new);
      EntityRendererRegistry.register(ModEntities.PLANET, PlanetRenderer::new);
      EntityRendererRegistry.register(ModEntities.ETERNITY, EternityRenderer::new);
      EntityRendererRegistry.register(ModEntities.BOSS, SamsaraBossRenderer::new);
      EntityRendererRegistry.register(ModEntities.EFFECT, EffectRenderer::new);
      CosmicRender.register();
      net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
         if (renderer instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer player) {
            helper.register(new EternityAura(player));
         }
      });
      GodArmor.registerAll();
      EntityRendererRegistry.register(ModEntities.CITIZEN, CitizenRenderer::new);
      openGodsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pantheon.second_power", Type.KEYSYM, 71, "key.categories.pantheon"));
      openCommandsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pantheon.open_commands", Type.KEYSYM, 72, "key.categories.pantheon"));
      summonKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pantheon.summon_servants", Type.KEYSYM, 82, "key.categories.pantheon"));
      powerKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pantheon.use_power", Type.KEYSYM, 88, "key.categories.pantheon"));
      changeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pantheon.change_god", Type.KEYSYM, 89, "key.categories.pantheon"));
      ClientPlayNetworking.registerGlobalReceiver(PantheonNetwork.OpenScreenPayload.ID, (payload, context) -> {
         GodType god = GodType.fromId(payload.currentGodId());
         if (god != null) {
            lastKnownGod = god;
         }

         lastConquered = payload.conquered();
         levels = payload.levels();
         context.client().execute(() -> {
            if ("grimoire".equals(payload.screenName())) {
               context.client().setScreen(new GrimoireScreen(lastKnownGod, lastConquered));
            } else if ("gods".equals(payload.screenName())) {
               context.client().setScreen(new GodSelectionScreen(lastKnownGod, lastConquered));
            } else {
               context.client().setScreen(new CommandMenuScreen(lastKnownGod, lastConquered));
            }
         });
      });
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         if (client.player != null) {
            while (openGodsKey.consumeClick()) {
               ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload("second_power"));
            }

            while (openCommandsKey.consumeClick()) {
               ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload("open_menu"));
            }

            while (summonKey.consumeClick()) {
               ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload("summon_3"));
            }

            while (changeKey.consumeClick()) {
               ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload("change_god"));
            }

            while (powerKey.consumeClick()) {
               ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload("cast_power"));
            }
         }
      });
   }
}
