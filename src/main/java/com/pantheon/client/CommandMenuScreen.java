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

   public CommandMenuScreen(GodType god, int conquered) {
      super(Component.literal("Ordens Divinas"));
      this.god = god != null ? god : GodType.ANUBIS;
      this.conquered = conquered;
   }

   private void sendAction(String action) {
      ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload(action));
      this.onClose();
   }

   protected void init() {
      int cx = this.width / 2;
      int y = 40;
      int colL = cx - 154;
      int colR = cx + 4;
      int w = 150;
      int h = 21;
      this.addRenderableWidget(Button.builder(Component.literal("✦ Invocar 3 Servos (Máx. 9)"), b -> this.sendAction("summon_3")).bounds(colL, y, w, h).build());
      this.addRenderableWidget(Button.builder(Component.literal("⚡ Usar Poder [X]"), b -> this.sendAction("cast_power")).bounds(colR, y, w, h).build());
      y += 26;
      this.addRenderableWidget(Button.builder(Component.literal("♛ Construir Trono"), b -> this.sendAction("build_throne")).bounds(colL, y, w, h).build());
      String castleLabel = this.god.domain.isAquatic() ? "\ud83c\udff0 Palácio Subaquático" : "\ud83c\udff0 Castelo/Reino";
      this.addRenderableWidget(Button.builder(Component.literal(castleLabel), b -> this.sendAction("build_castle")).bounds(colR, y, w, h).build());
      y += 26;
      String warLabel = this.god.domain.isAquatic() ? "⚔ Atacar Reino Subaquático!" : "⚔ Atacar Reino Inimigo!";
      this.addRenderableWidget(Button.builder(Component.literal(warLabel), b -> this.sendAction("attack_kingdom")).bounds(colL, y, w, h).build());
      this.addRenderableWidget(Button.builder(Component.literal("⚡ Ir para a Batalha (TP)"), b -> this.sendAction("tp_battle")).bounds(colR, y, w, h).build());
      y += 26;

      String realmLabel = switch (this.god.domain) {
         case UNDERWORLD -> "☠ Ir ao Submundo (Nether)";
         case SKY -> this.god == GodType.ZEUS ? "⚡ Ir ao Olimpo (Céu)" : "⚡ Ir a Asgard (Céu)";
         case MOON -> "☾ Ir à Lua (Céu Noturno)";
         case OCEAN -> "≈ Ir ao Reino Oceânico";
         case SUN -> "☀ Invocar Sol Dourado";
         case DESERT -> "✦ Santuário do Deserto";
         case ASGARD -> "⚔ Ir a Asgard";
         case WINTER -> "❄ Ir ao Reino do Inverno";
         case COSMIC -> "✦ Santuário Cósmico";
      };
      this.addRenderableWidget(Button.builder(Component.literal(realmLabel), b -> this.sendAction("go_realm")).bounds(colL, y, w, h).build());
      this.addRenderableWidget(
         Button.builder(Component.literal("↺ Voltar ao Mundo Normal"), b -> this.sendAction("go_overworld")).bounds(colR, y, w, h).build()
      );
      y += 26;
      this.addRenderableWidget(Button.builder(Component.literal("Seguir Você"), b -> this.sendAction("order_follow")).bounds(colL, y, w, h).build());
      this.addRenderableWidget(Button.builder(Component.literal("Proteger Este Local"), b -> this.sendAction("order_guard")).bounds(colR, y, w, h).build());
      y += 26;
      this.addRenderableWidget(Button.builder(Component.literal("Trabalhar / Coletar"), b -> this.sendAction("order_gather")).bounds(colL, y, w, h).build());
      this.addRenderableWidget(Button.builder(Component.literal("Dispensar Servos"), b -> this.sendAction("dismiss")).bounds(colR, y, w, h).build());
      y += 26;
      this.addRenderableWidget(Button.builder(Component.literal("★ Invocar Capitão"), b -> this.sendAction("summon_captain")).bounds(colL, y, w, h).build());
      this.addRenderableWidget(Button.builder(Component.literal("Visitar a Eternidade [G]"), b -> this.sendAction("go_eternity")).bounds(colR, y, w, h).build());
   }

   public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
      this.renderBackground(ctx, mouseX, mouseY, delta);
      super.render(ctx, mouseX, mouseY, delta);
      int cx = this.width / 2;
      ctx.drawCenteredString(this.font, "✦ ORDENS DE " + this.god.displayName.toUpperCase() + " ✦", cx, 12, this.god.domain.accentColor);
      ctx.drawCenteredString(this.font, "Servos: " + this.god.servantName + " (máx. 9 + capitão) • Reinos conquistados: " + this.conquered, cx, 24, -3090192);
   }

   public boolean isPauseScreen() {
      return false;
   }
}
