package com.pantheon.client;

import com.pantheon.god.GodType;
import com.pantheon.network.PantheonNetwork;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CommandMenuScreen extends Screen {
   private final GodType god;
   private final int conquered;
   private boolean players;
   private int amount = 1;

   public CommandMenuScreen(GodType god, int conquered) {
      super(Component.translatable("screen.pantheon.orders"));
      this.god = god != null ? god : GodType.ANUBIS;
      this.conquered = conquered;
   }

   private void send(String action) {
      ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload(action));
   }

   private void sendAction(String action) {
      send(action);
      this.onClose();
   }

   private void button(Component label, int x, int y, int w, Button.OnPress press) {
      this.addRenderableWidget(Button.builder(label, press).bounds(x, y, w, 20).build());
   }

   private void action(String key, String action, int x, int y) {
      button(Component.translatable("menu.pantheon." + key), x, y, 150, b -> this.sendAction(action));
   }

   @Override
   protected void init() {
      this.clearWidgets();
      int cx = this.width / 2, l = cx - 154, r = cx + 4, y = 36;
      button(Component.translatable("menu.pantheon.tab_orders"), l, y, 150, b -> { this.players = false; this.init(); });
      button(Component.translatable("menu.pantheon.tab_players"), r, y, 150, b -> { this.players = true; this.init(); });
      y += 26;
      if (this.players) {
         for (String entry : PantheonClientMod.vassals().split(",")) {
            int i = entry.indexOf(':');
            if (i < 1) {
               continue;
            }
            String name = entry.substring(0, i);
            boolean captain = entry.endsWith("1");
            button(Component.literal(name + " - ").append(Component.translatable(captain ? "duel.pantheon.captain" : "duel.pantheon.servant")),
               l, y, 230, b -> this.send("role_" + name));
            button(Component.translatable("menu.pantheon.dismiss_one"), cx + 82, y, 72, b -> this.send("kick_" + name));
            y += 22;
         }
         return;
      }
      action("summon", "summon_3", l, y);
      action("power", "cast_power", r, y);
      y += 22;
      action("throne", "build_throne", l, y);
      action("castle", "build_castle", r, y);
      y += 22;
      action("attack", "attack_kingdom", l, y);
      action("tp_battle", "tp_battle", r, y);
      y += 22;
      action("realm", "go_realm", l, y);
      action("home", "go_overworld", r, y);
      y += 22;
      action("follow", "order_follow", l, y);
      action("guard", "order_guard", r, y);
      y += 22;
      action("gather", "order_gather", l, y);
      action("captain", "summon_captain", r, y);
      y += 22;
      button(Component.translatable("menu.pantheon.renounce"), cx - 75, y + 22, 150, b -> this.minecraft.setScreen(
         new net.minecraft.client.gui.screens.ConfirmScreen(yes -> {
            if (yes) {
               this.send("renounce");
               this.minecraft.setScreen(null);
            } else {
               this.minecraft.setScreen(this);
            }
         }, Component.translatable("menu.pantheon.renounce"), Component.translatable("menu.pantheon.renounce_confirm"))));
      button(Component.literal("-"), l, y, 24, b -> { this.amount = Math.max(1, this.amount - 1); this.init(); });
      button(Component.literal("+"), l + 126, y, 24, b -> { this.amount = Math.min(10, this.amount + 1); this.init(); });
      button(Component.translatable("menu.pantheon.dismiss_n", this.amount), r, y, 150, b -> this.sendAction("dismiss_" + this.amount));
   }

   @Override
   public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
      super.render(ctx, mouseX, mouseY, delta);
      int cx = this.width / 2;
      ctx.drawCenteredString(this.font, Component.translatable("screen.pantheon.orders").append(" - ").append(this.god.title1()), cx, 10, this.god.domain.accentColor);
      ctx.drawCenteredString(this.font, Component.translatable("screen.pantheon.conquered", this.conquered), cx, 22, 0xFFD0CCF0);
      if (this.players) {
         if (PantheonClientMod.vassals().isEmpty()) {
            ctx.drawCenteredString(this.font, Component.translatable("menu.pantheon.no_players"), cx, 70, 0xFFAAAAAA);
         }
      } else {
         ctx.drawCenteredString(this.font, Component.literal(Integer.toString(this.amount)), cx - 79, 36 + 26 + 22 * 6 + 6, 0xFFFFFFFF);
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
