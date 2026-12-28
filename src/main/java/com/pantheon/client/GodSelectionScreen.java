package com.pantheon.client;

import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import com.pantheon.network.PantheonNetwork;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class GodSelectionScreen extends Screen {
   private GodDomain selectedDomain;
   private GodType selectedGod;
   private final int conquered;

   public GodSelectionScreen(GodType currentGod, int conquered) {
      super(Component.literal("Panteão Divino — Escolha seu Deus"));
      this.selectedGod = currentGod != null ? currentGod : GodType.ANUBIS;
      this.selectedDomain = this.selectedGod.domain;
      this.conquered = conquered;
   }

   protected void init() {
      this.clearWidgets();
      int cx = this.width / 2;
      int startY = 44;
      GodDomain[] domains = java.util.Arrays.stream(GodDomain.values())
         .filter(x -> x != GodDomain.COSMIC || PantheonClientMod.eternityUnlocked()).toArray(GodDomain[]::new);

      for (int i = 0; i < domains.length; i++) {
         GodDomain d = domains[i];
         String label = (d == this.selectedDomain ? "▶ " : "") + d.displayName;
         this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
            this.selectedDomain = d;
            List<GodType> list = GodType.byDomain(d);
            if (!list.isEmpty()) {
               this.selectedGod = list.get(0);
            }

            this.init();
         }).bounds(cx - 190, startY + i * 24, 118, 20).build());
      }

      List<GodType> gods = GodType.byDomain(this.selectedDomain);
      int rows = (gods.size() + 1) / 2;

      for (int i = 0; i < gods.size(); i++) {
         GodType g = gods.get(i);
         int col = i % 2;
         int row = i / 2;
         String label = (g == this.selectedGod ? "★ " : "") + g.displayName + " (" + PantheonClientMod.levelOf(g) + ")";
         this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
            this.selectedGod = g;
            this.init();
         }).bounds(cx - 60 + col * 128, startY + row * 23, 122, 20).build());
      }

      int infoOffset = rows * 23 + 4;
      this.addRenderableWidget(Button.builder(Component.literal("✦ Tornar-se " + this.selectedGod.displayName + "!"), btn -> {
         PantheonClientMod.setLastKnownGod(this.selectedGod);
         ClientPlayNetworking.send(new PantheonNetwork.SelectGodPayload(this.selectedGod.id));
         this.onClose();
      }).bounds(cx - 60, startY + infoOffset + 90, 178, 22).build());
      this.addRenderableWidget(Button.builder(Component.literal("Ordens [H]"), btn -> {
         if (this.minecraft != null) {
            this.minecraft.setScreen(new CommandMenuScreen(this.selectedGod, this.conquered));
         }
      }).bounds(cx + 124, startY + infoOffset + 90, 70, 22).build());
   }

   public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
      this.renderBackground(ctx, mouseX, mouseY, delta);
      super.render(ctx, mouseX, mouseY, delta);
      int cx = this.width / 2;
      int startY = 44;
      ctx.drawCenteredString(this.font, "✦ PANTEÃO DIVINO ✦", cx, 16, -11940);
      ctx.drawCenteredString(this.font, "Escolha o domínio e o deus que você quer ser • Reinos conquistados: " + this.conquered, cx, 28, -4139777);
      int rows = (GodType.byDomain(this.selectedDomain).size() + 1) / 2;
      int bx = cx - 60;
      int by = startY + rows * 23 + 4;
      int bw = 254;
      int bh = 78;
      ctx.fill(bx, by, bx + bw, by + bh, -871229914);
      ctx.renderOutline(bx, by, bw, bh, this.selectedDomain.accentColor);
      ctx.drawString(this.font, this.selectedGod.displayName + " — " + this.selectedDomain.displayName, bx + 8, by + 8, this.selectedDomain.accentColor);
      ctx.drawString(this.font, this.selectedGod.title, bx + 8, by + 21, -1381654);
      ctx.drawString(this.font, "Servo: " + this.selectedGod.servantName, bx + 8, by + 36, -8062);
      ctx.drawString(this.font, "Passiva: " + this.selectedGod.passiveDesc, bx + 8, by + 49, -5705530);
      String power = "Poder: " + this.selectedGod.powerDesc;
      if (power.length() > 44) {
         ctx.drawString(this.font, power.substring(0, 44), bx + 8, by + 62, -6498049);
         ctx.drawString(this.font, power.substring(44).trim(), bx + 8, by + 72, -6498049);
      } else {
         ctx.drawString(this.font, power, bx + 8, by + 62, -6498049);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}
