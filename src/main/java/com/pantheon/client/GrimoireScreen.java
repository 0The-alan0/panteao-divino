package com.pantheon.client;

import com.pantheon.god.GodType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import java.util.ArrayList;
import java.util.List;

// Grimorio do Panteao: tutoriais de tudo que o mod tem.
public class GrimoireScreen extends Screen {
   private static final String[] CHAPTERS = {"start", "choose", "levels", "cosmos", "eternity", "powers", "weapons", "food", "servants", "build", "realms", "keys"};
   private final GodType god;
   private final int conquered;
   private int chapter, scroll, left, top, w, h;

   public GrimoireScreen(GodType god, int conquered) {
      super(Component.translatable("item.pantheon.pantheon_tome"));
      this.god = god;
      this.conquered = conquered;
   }

   @Override
   protected void init() {
      this.w = Math.min(370, this.width - 8);
      this.h = Math.min(228, this.height - 8);
      this.left = (this.width - this.w) / 2;
      this.top = (this.height - this.h) / 2;
      int bh = Math.min(16, (this.h - 24) / CHAPTERS.length);
      for (int i = 0; i < CHAPTERS.length; i++) {
         int n = i;
         this.addRenderableWidget(Button.builder(Component.translatable("guide.pantheon." + CHAPTERS[i] + ".title"), b -> {
            this.chapter = n;
            this.scroll = 0;
         }).bounds(this.left + 6, this.top + 20 + i * bh, 104, bh - 1).build());
      }
      this.addRenderableWidget(Button.builder(Component.translatable("screen.pantheon.orders"),
         b -> this.minecraft.setScreen(new CommandMenuScreen(this.god, this.conquered))).bounds(this.left + this.w - 86, this.top + 3, 80, 14).build());
   }

   private List<FormattedCharSequence> lines() {
      List<FormattedCharSequence> out = new ArrayList<>();
      for (String part : Component.translatable("guide.pantheon." + CHAPTERS[this.chapter] + ".text").getString().split("\n")) {
         out.addAll(this.font.split(Component.literal(part), this.w - 134));
         out.add(FormattedCharSequence.EMPTY);
      }
      return out;
   }

   @Override
   public boolean mouseScrolled(double mx, double my, double sx, double sy) {
      int max = Math.max(0, lines().size() - (this.h - 40) / 10);
      this.scroll = Math.max(0, Math.min(max, this.scroll - (int) Math.signum(sy) * 2));
      return true;
   }

   @Override
   public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
      super.renderBackground(g, mx, my, delta);
      g.fill(this.left, this.top, this.left + this.w, this.top + this.h, 0xFF2A1638);
      g.renderOutline(this.left, this.top, this.w, this.h, 0xFFE0B23C);
      g.fill(this.left + 116, this.top + 20, this.left + this.w - 6, this.top + this.h - 6, 0xFFEADFC0);
      g.drawString(this.font, this.title, this.left + 8, this.top + 7, 0xFFFFD15C);
   }

   @Override
   public void render(GuiGraphics g, int mx, int my, float delta) {
      super.render(g, mx, my, delta);
      int x = this.left + 122, y = this.top + 26;
      g.drawString(this.font, Component.translatable("guide.pantheon." + CHAPTERS[this.chapter] + ".title"), x, y, 0xFF6A2C8C, false);
      List<FormattedCharSequence> all = lines();
      int max = (this.h - 46) / 10;
      for (int i = this.scroll; i < all.size() && i - this.scroll < max; i++) {
         g.drawString(this.font, all.get(i), x, y + 14 + (i - this.scroll) * 10, 0xFF33241A, false);
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
