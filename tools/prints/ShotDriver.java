package com.pantheon.client;

import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import com.pantheon.network.PantheonNetwork;
import com.pantheon.world.Bifrost;
import com.pantheon.world.EternityRealm;
import com.pantheon.world.KingdomManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.List;

// Usado so no teste automatico, para tirar prints. Nao vai no mod final.
public class ShotDriver implements ClientModInitializer {
   private record Step(int delay, Runnable action) {}
   private final List<Step> steps = new ArrayList<>();
   private int index, timer, idle;
   private boolean keepScreen;
   private Minecraft mc;

   private void at(int wait, Runnable r) { steps.add(new Step(wait, r)); }
   private void server(Consumer<ServerPlayer> c) {
      var s = mc.getSingleplayerServer();
      s.execute(() -> c.accept(s.getPlayerList().getPlayers().get(0)));
   }
   private void cmd(int wait, String text) {
      at(wait, () -> server(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), text)));
   }
   private void look(int wait, float yaw, float pitch) {
      at(wait, () -> { mc.player.setYRot(yaw); mc.player.setXRot(pitch); mc.player.yBodyRot = yaw; mc.player.yHeadRot = yaw; });
   }
   private void report(String when, ServerPlayer p) {
      var all = com.pantheon.world.KingdomManager.getPlayerServants(p.serverLevel(), p.getUUID());
      System.out.println("ShotDriver " + when + ": servos=" + all.size() + " presos=" + all.stream().filter(e -> e.isInWall()).count()
         + " deus=" + com.pantheon.data.PantheonSavedData.get(p.server).getOrCreate(p.getUUID()).hasChosenGod);
   }

   private void cam(int wait, CameraType type) { at(wait, () -> mc.options.setCameraType(type)); }
   private void shot(int wait, String name) {
      at(wait, () -> { mc.gui.getChat().clearMessages(false); Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), m -> {}); });
   }

   private void open(int wait, java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> sc) {
      at(wait, () -> { keepScreen = true; mc.options.hideGui = false; mc.setScreen(sc.get()); });
   }
   private void close(int wait) { at(wait, () -> { keepScreen = false; mc.setScreen(null); mc.options.hideGui = true; }); }
   private void wear(String god) {
      String[] slots = {"head", "chest", "legs", "feet"}, parts = {"helmet", "chestplate", "leggings", "boots"};
      for (int i = 0; i < 4; i++) cmd(2, "item replace entity @s armor." + slots[i] + " with pantheon:" + god + "_" + parts[i]);
   }

   private void script() {
      at(100, () -> mc.options.hideGui = true);
      cmd(1, "gamemode creative");
      cmd(1, "gamerule doMobSpawning false");
      cmd(1, "time set day");
      cmd(1, "panteaonivel 10");
      at(10, () -> server(PantheonNetwork::openGodScreen));
      at(10, () -> { keepScreen = true; mc.options.hideGui = false; });
      at(2, () -> server(PantheonNetwork::openGodScreen));
      shot(40, "01-tela-deuses");
      close(5);
      cmd(1, "panteaonivel 1");
      at(10, () -> { keepScreen = true; mc.options.hideGui = false; });
      at(2, () -> server(PantheonNetwork::openGodScreen));
      shot(40, "02-cosmos-bloqueado");
      close(5);
      open(5, () -> new GrimoireScreen(GodType.ANUBIS, 0));
      shot(30, "03-grimorio");
      close(5);
      open(5, () -> new CommandMenuScreen(GodType.ETERNITY, 0));
      shot(30, "04-menu-h");
      close(5);
      wear("eternity");
      cmd(1, "item replace entity @s weapon.mainhand with pantheon:eternity_weapon");
      cam(10, CameraType.THIRD_PERSON_FRONT);
      look(10, 0, 5);
      shot(40, "05-eternidade-olho");
      wear("galacton");
      cmd(1, "item replace entity @s weapon.mainhand with pantheon:galacton_weapon");
      cmd(1, "attribute @s minecraft:generic.scale base set 2.5");
      shot(40, "06-galacton");
      cmd(1, "attribute @s minecraft:generic.scale base set 1");
      wear("eternity");
      cmd(1, "item replace entity @s weapon.mainhand with pantheon:eternity_weapon");
      cam(2, CameraType.FIRST_PERSON);
      look(2, 0, 0);
      at(5, () -> { mc.options.keyUse.setDown(true); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); });
      at(20, () -> mc.options.hideGui = false);
      shot(10, "07-arco");
      cam(2, CameraType.THIRD_PERSON_FRONT);
      look(2, 30, 0);
      shot(8, "07b-arco-de-fora");
      cam(2, CameraType.FIRST_PERSON);
      at(5, () -> mc.options.keyUse.setDown(false));
      cam(1, CameraType.THIRD_PERSON_BACK);
      shot(3, "07c-flecha");
      cam(1, CameraType.FIRST_PERSON);
      cmd(30, "item replace entity @s weapon.mainhand with pantheon:eternity_weapon");
      at(5, () -> mc.options.keyShift.setDown(true));
      at(5, () -> { mc.options.keyUse.setDown(true); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); });
      cam(5, CameraType.THIRD_PERSON_FRONT);
      shot(12, "07d-tridente-na-mao");
      cam(1, CameraType.FIRST_PERSON);
      look(2, 0, 0);
      at(3, () -> mc.options.keyUse.setDown(false));
      cmd(4, "tick freeze");
      cmd(3, "execute as @e[type=pantheon:thrown_weapon,limit=1] at @s run tp @p ~3 ~-1.5 ~ facing entity @s");
      shot(10, "07e-tridente-voando");
      cmd(3, "tick unfreeze");
      cmd(3, "tp @s ~-3 ~ ~");
      look(60, 0, 0);
      at(5, () -> mc.options.keyShift.setDown(false));
      cam(1, CameraType.FIRST_PERSON);
      cmd(30, "summon minecraft:husk ~ ~ ~8 {NoAI:1b,Health:200f,attributes:[{id:\"minecraft:generic.max_health\",base:200}]}");
      look(5, 0, 10);
      at(5, () -> server(com.pantheon.god.GodPowers::castPlanets));
      shot(14, "08-planetas");
      cmd(60, "give @s pantheon:food_anubis");
      for (String f : new String[]{"ra", "thor", "hades", "loki", "skadi", "hermes", "ares"}) cmd(1, "give @s pantheon:food_" + f);
      cmd(1, "give @s pantheon:ambrosia");
      at(10, () -> { keepScreen = true; mc.options.hideGui = false; mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); });
      shot(30, "09-frutas");
      close(5);
      cmd(5, "item replace entity @s weapon.mainhand with pantheon:ambrosia");
      at(2, () -> mc.options.hideGui = false);
      cam(5, CameraType.FIRST_PERSON);
      shot(20, "09b-fruta-vazio");
      // escolhe um deus de verdade, constroi e depois renuncia
      at(5, () -> server(p -> com.pantheon.data.PantheonSavedData.get(p.server).setPlayerGod(p.getUUID(), com.pantheon.god.GodType.ETERNITY)));
      look(5, 0, 0);
      at(5, () -> server(p -> com.pantheon.network.PantheonNetwork.handleCommandAction(p, "build_castle")));
      at(700, () -> server(p -> report("apos castelo", p)));
      cmd(2, "tp @s ~ ~14 ~-14 0 30");
      at(2, () -> { mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); });
      shot(20, "10-castelo");
      at(5, () -> server(p -> com.pantheon.network.PantheonNetwork.handleCommandAction(p, "renounce")));
      at(20, () -> server(p -> com.pantheon.network.PantheonNetwork.handleCommandAction(p, "summon_3")));
      at(20, () -> server(p -> report("apos renunciar", p)));
      shot(20, "11-humano");
      // 1.9.0: Eternidade gigante, santuario do Nether e o boss nas duas formas
      cmd(2, "tp @s 0 -60 0 0 0");
      at(5, () -> server(p -> { com.pantheon.data.PantheonSavedData.get(p.server).setPlayerGod(p.getUUID(), com.pantheon.god.GodType.ETERNITY);
         com.pantheon.god.GodPowers.resize(p, com.pantheon.god.GodType.ETERNITY); }));
      cmd(2, "tp @s 300 -60 300 0 0");
      wear("eternity");
      cam(5, CameraType.THIRD_PERSON_BACK);
      shot(30, "12-eternidade-gigante");
      cam(2, CameraType.THIRD_PERSON_FRONT);
      shot(20, "12b-eternidade-frente");
      open(5, () -> new com.pantheon.client.PreferencesScreen(null));
      shot(30, "12c-preferencias");
      close(5);
      at(5, () -> server(p -> com.pantheon.god.GodPowers.resize(p, null)));
      cam(1, CameraType.FIRST_PERSON);
      cmd(2, "gamemode creative");
      cmd(2, "execute in minecraft:the_nether run tp @s 0 80 0");
      at(120, () -> server(p -> { var d = com.pantheon.data.PantheonSavedData.get(p.server);
         var c = d.inferno; System.out.println("ShotDriver santuario " + c);
         p.getAbilities().flying = true; p.onUpdateAbilities();
         p.teleportTo(p.serverLevel(), c.getX() + 0.5, c.getY() + 4, c.getZ() - 33.0, 0, 25); }));
      at(2, () -> { mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); });
      shot(100, "13-puzzle");
      at(5, () -> server(p -> { var d = com.pantheon.data.PantheonSavedData.get(p.server);
         com.pantheon.world.Inferno.openGate(p.serverLevel(), d);
         var c = d.inferno; p.teleportTo(p.serverLevel(), c.getX() + 0.5, c.getY() + 3, c.getZ() - 8.5, 0, 0); }));
      shot(40, "14-trono");
      at(40, () -> server(p -> System.out.println("ShotDriver boss="
         + p.serverLevel().getEntitiesOfClass(com.pantheon.entity.SamsaraBossEntity.class, p.getBoundingBox().inflate(60)).size())));
      shot(10, "15-boss-morte");
      // dano do boss ate virar a Vida
      for (int i = 0; i < 30; i++) at(12, () -> server(p -> p.serverLevel()
         .getEntitiesOfClass(com.pantheon.entity.SamsaraBossEntity.class, p.getBoundingBox().inflate(60))
         .forEach(b -> { if (b.form() == 0) b.hurt(p.damageSources().magic(), 30); })));
      shot(120, "16-boss-vida");
      at(100, () -> server(p -> p.serverLevel().getEntitiesOfClass(com.pantheon.entity.SamsaraBossEntity.class, p.getBoundingBox().inflate(60))
         .forEach(b -> { System.out.println("ShotDriver forma=" + b.form() + " vida=" + b.getHealth()); b.kill(); })));
      at(20, () -> server(p -> System.out.println("ShotDriver liberou="
         + com.pantheon.data.PantheonSavedData.get(p.server).getOrCreate(p.getUUID()).samsara)));
      // escolher o Samsara e trocar de forma
      at(5, () -> server(p -> { com.pantheon.data.PantheonSavedData.get(p.server).setPlayerGod(p.getUUID(), com.pantheon.god.GodType.SAMSARA);
         com.pantheon.item.ModItems.equipGodArmor(p, com.pantheon.god.GodType.SAMSARA);
         p.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(com.pantheon.item.ModItems.SAMSARA_WEAPON)); }));
      cmd(5, "execute in minecraft:overworld run tp @s 40 -60 0 0 0");
      cam(5, CameraType.THIRD_PERSON_FRONT);
      shot(60, "17-samsara-morte");
      at(5, () -> server(com.pantheon.god.GodPowers::changeForm));
      shot(50, "18-samsara-vida");
      at(60, () -> mc.stop());
   }

   @Override
   public void onInitializeClient() {
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         this.mc = client;
         if (client.player == null || client.getSingleplayerServer() == null) {
            // confirma o aviso de recursos experimentais
            if (client.screen != null && ++idle % 40 == 0) {
               for (var child : client.screen.children()) {
                  if (child instanceof Button b) {
                     String t = b.getMessage().getString().toLowerCase();
                     if (t.contains("know") || t.equals("proceed") || t.equals("yes")) { b.onPress(); break; }
                  }
               }
            }
            return;
         }
         if (client.screen != null && !keepScreen) client.setScreen(null);
         if (steps.isEmpty()) script();
         if (index < steps.size() && ++timer >= steps.get(index).delay()) {
            timer = 0;
            steps.get(index++).action().run();
         }
      });
   }
}


