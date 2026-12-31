package com.pantheon.client;

import com.pantheon.god.GodDomain;
import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import com.pantheon.network.PantheonNetwork;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

// Tela de escolha do deus: dominios a esquerda, deuses em cartoes e ficha com texto quebrado.
public class GodSelectionScreen extends Screen {
   private GodDomain selectedDomain;
   private GodType selectedGod;
   private final int conquered;
   private int left, top, w, h;

   public GodSelectionScreen(GodType currentGod, int conquered) {
      super(Component.translatable("screen.pantheon.gods"));
      this.selectedGod = currentGod != null ? currentGod : GodType.ANUBIS;
      this.selectedDomain = this.selectedGod.domain;
      this.conquered = conquered;
   }

   @Override
   protected void init() {
      this.w = Math.min(380, this.width - 8);
      this.h = Math.min(232, this.height - 8);
      this.left = (this.width - this.w) / 2;
      this.top = (this.height - this.h) / 2;
   }

   private boolean locked(GodDomain d) {
      if (d == GodDomain.VANILLA) {
         return !PantheonClientMod.vanillaUnlocked();
      }
      return d == GodDomain.COSMIC && !PantheonClientMod.cosmosUnlocked() && !PantheonClientMod.samsaraUnlocked();
   }

   private static boolean locked(GodType g) {
      if (g.isVanilla()) {
         return !PantheonClientMod.vanillaUnlocked();
      }
      return g == GodType.SAMSARA ? !PantheonClientMod.samsaraUnlocked() : g.isCosmic() && !PantheonClientMod.cosmosUnlocked();
   }

   private static boolean in(double mx, double my, int x, int y, int bw, int bh) {
      return mx >= x && my >= y && mx < x + bw && my < y + bh;
   }

   private void card(GuiGraphics g, int x, int y, int bw, int bh, int accent, boolean on, boolean hover) {
      g.fill(x, y, x + bw, y + bh, on ? 0xFF3A2D5C : hover ? 0xFF2A2442 : 0xFF1B1830);
      g.renderOutline(x, y, bw, bh, on ? accent : hover ? 0xFF8C7BC0 : 0xFF3D3660);
      if (on) {
         g.fill(x, y, x + 3, y + bh, accent);
      }
   }

   private int domainH() {
      return (this.h - 32) / GodDomain.values().length;
   }

   @Override
   public void render(GuiGraphics g, int mx, int my, float delta) {
      this.renderBackground(g, mx, my, delta);
      int accent = this.selectedDomain.accentColor | 0xFF000000;
      g.fill(this.left, this.top, this.left + this.w, this.top + this.h, 0xF0100E1E);
      g.renderOutline(this.left, this.top, this.w, this.h, accent);
      g.drawCenteredString(this.font, this.title, this.width / 2, this.top + 6, 0xFFFFD15C);
      g.drawCenteredString(this.font, Component.translatable("screen.pantheon.conquered", this.conquered), this.width / 2, this.top + 16, 0xFF9C93C4);
      int dh = domainH();
      List<Component> tip = null;
      GodDomain[] domains = GodDomain.values();
      for (int i = 0; i < domains.length; i++) {
         GodDomain d = domains[i];
         int x = this.left + 6, y = this.top + 28 + i * dh;
         boolean hover = in(mx, my, x, y, 100, dh - 2);
         card(g, x, y, 100, dh - 2, d.accentColor | 0xFF000000, d == this.selectedDomain, hover);
         g.drawString(this.font, d.title(), x + 8, y + (dh - 10) / 2, locked(d) ? 0xFF6E6890 : d.accentColor | 0xFF000000);
         if (locked(d)) {
            padlock(g, x + 86, y + (dh - 14) / 2);
            if (hover) {
               tip = d == GodDomain.VANILLA ? List.of(Component.translatable("screen.pantheon.locked"),
                  Component.translatable("screen.pantheon.vanilla_hint")) : List.of(Component.translatable("screen.pantheon.locked"),
                  Component.translatable("screen.pantheon.locked_hint", PantheonClientMod.levelTenCount()));
            }
         }
      }
      List<GodType> gods = GodType.byDomain(this.selectedDomain);
      int gx = this.left + 112, gw = this.w - 118, cw = (gw - 4) / 2;
      for (int i = 0; i < gods.size(); i++) {
         GodType god = gods.get(i);
         int x = gx + (i % 2) * (cw + 4), y = this.top + 28 + (i / 2) * 26;
         card(g, x, y, cw, 24, accent, god == this.selectedGod, in(mx, my, x, y, cw, 24));
         ItemStack icon = new ItemStack(ModItems.getFood(god));
         g.renderItem(icon, x + 6, y + 4);
         if (locked(god)) {
            padlock(g, x + cw - 14, y + 5);
         }
         g.drawString(this.font, god.title1(), x + 26, y + 3, 0xFFFFFFFF);
         int lv = PantheonClientMod.levelOf(god);
         g.drawString(this.font, Component.translatable("screen.pantheon.level", lv), x + 26, y + 13, lv >= 10 ? 0xFFFFD15C : 0xFF9C93C4);
      }
      int iy = this.top + 28 + ((gods.size() + 1) / 2) * 26 + 2;
      int bottom = this.top + this.h - 28;
      g.fill(gx, iy, gx + gw, bottom, 0xFF17142A);
      g.renderOutline(gx, iy, gw, bottom - iy, accent);
      List<FormattedCharSequence> lines = new ArrayList<>();
      List<Integer> colors = new ArrayList<>();
      add(lines, colors, this.selectedGod.title(), gw - 12, accent);
      add(lines, colors, Component.translatable("screen.pantheon.power", this.selectedGod.power()), gw - 12, 0xFF9CD8FF);
      if (this.selectedGod == GodType.SAMSARA && locked(this.selectedGod)) {
         add(lines, colors, Component.translatable("screen.pantheon.samsara_hint"), gw - 12, 0xFFFF8060);
      }
      if (this.selectedGod.isCosmic()) {
         add(lines, colors, Component.translatable("screen.pantheon.second_" + this.selectedGod.id), gw - 12, 0xFFD9A8FF);
      }
      add(lines, colors, Component.translatable("screen.pantheon.passive", this.selectedGod.passive()), gw - 12, 0xFFA8E6B0);
      add(lines, colors, Component.translatable("screen.pantheon.servant", this.selectedGod.servant()), gw - 12, 0xFFE8D9A0);
      g.enableScissor(gx + 1, iy + 1, gx + gw - 1, bottom - 1);
      for (int i = 0; i < lines.size(); i++) {
         g.drawString(this.font, lines.get(i), gx + 6, iy + 5 + i * 10, colors.get(i));
      }
      g.disableScissor();
      int by = this.top + this.h - 24;
      boolean lock = locked(this.selectedDomain) || locked(this.selectedGod);
      card(g, gx, by, gw - 84, 18, accent, !lock, in(mx, my, gx, by, gw - 84, 18));
      g.drawCenteredString(this.font, lock ? Component.translatable("screen.pantheon.locked")
         : Component.translatable("screen.pantheon.become", this.selectedGod.title1()), gx + (gw - 84) / 2, by + 5, lock ? 0xFF8A84A8 : 0xFFFFFFFF);
      card(g, gx + gw - 80, by, 80, 18, accent, false, in(mx, my, gx + gw - 80, by, 80, 18));
      g.drawCenteredString(this.font, Component.translatable("screen.pantheon.orders"), gx + gw - 40, by + 5, 0xFFFFFFFF);
      if (this.selectedDomain == GodDomain.COSMIC) {
         card(g, this.left + this.w - 92, this.top + 4, 86, 14, accent, false, in(mx, my, this.left + this.w - 92, this.top + 4, 86, 14));
         g.drawCenteredString(this.font, Component.translatable("screen.pantheon.preferences"), this.left + this.w - 49, this.top + 7, 0xFFFFFFFF);
      }
      if (tip != null) {
         g.renderComponentTooltip(this.font, tip, mx, my);
      }
   }

   private void add(List<FormattedCharSequence> lines, List<Integer> colors, Component text, int width, int color) {
      for (FormattedCharSequence line : this.font.split(text, width)) {
         lines.add(line);
         colors.add(color);
      }
   }

   private static void padlock(GuiGraphics g, int x, int y) {
      g.fill(x + 2, y, x + 8, y + 2, 0xFFC9C3E0);
      g.fill(x + 2, y + 2, x + 4, y + 6, 0xFFC9C3E0);
      g.fill(x + 6, y + 2, x + 8, y + 6, 0xFFC9C3E0);
      g.fill(x, y + 6, x + 10, y + 14, 0xFFE0B23C);
      g.fill(x + 4, y + 8, x + 6, y + 12, 0xFF5A3D0A);
   }

   @Override
   public boolean mouseClicked(double mx, double my, int button) {
      if (this.selectedDomain == GodDomain.COSMIC && in(mx, my, this.left + this.w - 92, this.top + 4, 86, 14)) {
         this.minecraft.setScreen(new PreferencesScreen(this));
         return true;
      }
      int dh = domainH();
      for (GodDomain d : GodDomain.values()) {
         if (in(mx, my, this.left + 6, this.top + 28 + d.ordinal() * dh, 100, dh - 2) && !locked(d)) {
            this.selectedDomain = d;
            this.selectedGod = GodType.byDomain(d).get(0);
            return true;
         }
      }
      List<GodType> gods = GodType.byDomain(this.selectedDomain);
      int gx = this.left + 112, gw = this.w - 118, cw = (gw - 4) / 2;
      for (int i = 0; i < gods.size(); i++) {
         if (in(mx, my, gx + (i % 2) * (cw + 4), this.top + 28 + (i / 2) * 26, cw, 24)) {
            this.selectedGod = gods.get(i);
            return true;
         }
      }
      int by = this.top + this.h - 24;
      if (in(mx, my, gx, by, gw - 84, 18) && !locked(this.selectedDomain) && !locked(this.selectedGod)) {
         PantheonClientMod.setLastKnownGod(this.selectedGod);
         ClientPlayNetworking.send(new PantheonNetwork.SelectGodPayload(this.selectedGod.id));
         this.onClose();
         return true;
      }
      if (in(mx, my, gx + gw - 80, by, 80, 18)) {
         this.minecraft.setScreen(new CommandMenuScreen(this.selectedGod, this.conquered));
         return true;
      }
      return super.mouseClicked(mx, my, button);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
