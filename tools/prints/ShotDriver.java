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
   private void cam(int wait, CameraType type) { at(wait, () -> mc.options.setCameraType(type)); }
   private void shot(int wait, String name) {
      at(wait, () -> { mc.gui.getChat().clearMessages(false); Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), m -> {}); });
   }

   private void script() {
      at(100, () -> mc.options.hideGui = true);
      cmd(1, "gamemode creative");
      cmd(1, "gamerule doMobSpawning false");
      at(10, () -> server(EternityRealm::enter));
      look(80, 0, -22);
      shot(40, "01-eternidade");
      cmd(5, "item replace entity @s armor.head with pantheon:eternity_helmet");
      cmd(1, "item replace entity @s armor.chest with pantheon:eternity_chestplate");
      cmd(1, "item replace entity @s armor.legs with pantheon:eternity_leggings");
      cmd(1, "item replace entity @s armor.feet with pantheon:eternity_boots");
      cmd(1, "item replace entity @s weapon.mainhand with pantheon:eternity_weapon");
      cam(10, CameraType.THIRD_PERSON_FRONT);
      look(10, 180, 5);
      shot(30, "02-armadura-eternidade");
      cam(1, CameraType.FIRST_PERSON);
      look(1, 0, 10);
      at(1, () -> server(p -> Bifrost.travel(p, GodType.THOR)));
      cam(1, CameraType.THIRD_PERSON_BACK);
      look(1, 0, -10);
      shot(18, "03-bifrost");
      cam(100, CameraType.FIRST_PERSON);
      look(100, 180, -5);
      shot(60, "04-asgard-chegada");
      cmd(5, "tp @s 45 140 45 135 30");
      at(2, () -> { mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); });
      shot(100, "05-asgard-ilha");
      cmd(5, "tp @s 0.5 102 30 0 0");
      at(5, () -> server(p -> { KingdomManager.summonServants(p, GodType.HEFESTO, 3); KingdomManager.summonCaptain(p, GodType.KHONSHU); }));
      cmd(30, "execute at @s run tp @e[type=pantheon:servant,distance=..8] ~ ~ ~4 180 0");
      look(2, 0, 10);
      shot(20, "06-servos-e-capitao");
      cmd(2, "kill @e[type=pantheon:servant,distance=..20]");
      cmd(2, "item replace entity @s weapon.mainhand with pantheon:thor_weapon");
      cmd(1, "item replace entity @s armor.head with pantheon:thor_helmet");
      cmd(1, "item replace entity @s armor.chest with pantheon:thor_chestplate");
      cmd(1, "item replace entity @s armor.legs with pantheon:thor_leggings");
      cmd(1, "item replace entity @s armor.feet with pantheon:thor_boots");
      cam(10, CameraType.THIRD_PERSON_BACK);
      look(10, 0, 0);
      at(5, () -> mc.options.keyUse.setDown(true));
      shot(20, "07-mirando");
      at(5, () -> mc.options.keyUse.setDown(false));
      cmd(60, "item replace entity @s weapon.mainhand with pantheon:thor_weapon");
      cmd(2, "tp @s 0 125 60 180 0");
      at(5, () -> { mc.options.keyShift.setDown(true); });
      at(5, () -> { mc.options.keyUse.setDown(true); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); });
      shot(14, "08-voo-do-thor");
      at(5, () -> { mc.options.keyUse.setDown(false); mc.options.keyShift.setDown(false); });
      cam(2, CameraType.FIRST_PERSON);
      at(10, () -> server(p -> Bifrost.travel(p, GodType.ETERNITY)));
      look(150, 180, -5);
      shot(60, "09-santuario-cosmico");
      cam(5, CameraType.THIRD_PERSON_BACK);
      look(2, 180, 25);
      at(2, () -> server(p -> com.pantheon.god.PowerFx.start(p, GodType.ETERNITY, 20)));
      shot(20, "10-poder-da-eternidade");
      cam(60, CameraType.FIRST_PERSON);
      cmd(2, "effect give @s minecraft:night_vision infinite 0 true");
      cmd(2, "tp @s 0.5 7 -9.5 180 -12");
      at(2, () -> { mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); });
      look(5, 180, -12);
      shot(60, "11-quadro-santuario");
      at(10, () -> server(p -> Bifrost.travel(p, GodType.KHONSHU)));
      cmd(220, "tp @s 0.5 103 -12 180 -30");
      at(2, () -> { mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); });
      look(5, 180, -28);
      shot(80, "12-quadro-lua");
      cmd(5, "tp @s 0.5 101 22 0 5");
      cam(5, CameraType.THIRD_PERSON_FRONT);
      cmd(2, "item replace entity @s armor.head with pantheon:khonshu_helmet");
      cmd(1, "item replace entity @s armor.chest with pantheon:khonshu_chestplate");
      cmd(1, "item replace entity @s armor.legs with pantheon:khonshu_leggings");
      cmd(1, "item replace entity @s armor.feet with pantheon:khonshu_boots");
      look(5, 0, 0);
      shot(60, "13-armadura-e-moradores");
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
         if (client.screen != null) client.setScreen(null);
         if (steps.isEmpty()) script();
         if (index < steps.size() && ++timer >= steps.get(index).delay()) {
            timer = 0;
            steps.get(index++).action().run();
         }
      });
   }
}
