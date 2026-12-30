package com.pantheon.client;

import com.pantheon.god.EyeArt;
import com.pantheon.god.GodType;
import com.pantheon.network.PantheonNetwork;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Preferencias: tres olhos prontos em imagem, editor para desenhar o seu e o lado da Eternidade.
public class PreferencesScreen extends Screen {
   private static final int CELL = 32;
   private static final char[] art = EyeArt.PRESETS[0].toCharArray();
   private static int color = 0;
   private final Screen back;

   public PreferencesScreen(Screen back) {
      super(Component.translatable("screen.pantheon.preferences"));
      this.back = back;
   }

   private int top() {
      return Math.max(4, (this.height - 232) / 2);
   }

   @Override
   protected void init() {
      int cx = this.width / 2, y = top() + 206;
      this.addRenderableWidget(Button.builder(Component.translatable("eye.pantheon.left"), b -> send("eye_0"))
         .bounds(cx - 154, y, 100, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("eye.pantheon.right"), b -> send("eye_3"))
         .bounds(cx - 50, y, 100, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> this.minecraft.setScreen(this.back))
         .bounds(cx + 54, y, 100, 20).build());
   }

   private void send(String action) {
      ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload(action));
   }

   private static void eye(GuiGraphics g, int x, int y, String art, int size) {
      for (int i = 0; i < art.length(); i++) {
         if (art.charAt(i) != '.') {
            int px = x + i % EyeArt.W * size, py = y + i / EyeArt.W * size;
            g.fill(px, py, px + size, py + size, 0xFF000000 | EyeArt.PALETTE[art.charAt(i) - '0']);
         }
      }
   }

   // um rosto de 8x8 pixels com os dois olhos no lugar
   private static void face(GuiGraphics g, int x, int y, String art, int p) {
      g.fill(x, y, x + 8 * p, y + 8 * p, 0xFF17112A);
      eye(g, x + p, y + 3 * p, art, p);
      eye(g, x + 5 * p, y + 3 * p, mirror(art), p);
   }

   @Override
   public void render(GuiGraphics g, int mx, int my, float delta) {
      super.render(g, mx, my, delta);
      int cx = this.width / 2, t = top();
      g.drawCenteredString(this.font, this.title, cx, t + 4, 0xFFFFD15C);
      g.drawCenteredString(this.font, Component.translatable("screen.pantheon.preferences.hint"), cx, t + 16, 0xFFD0CCF0);
      for (int i = 0; i < 3; i++) {   // olhos prontos
         int x = cx - 100 + i * 70, y = t + 30;
         g.fill(x, y, x + 60, y + 44, 0xFF141024);
         g.renderOutline(x, y, 60, 44, in(mx, my, x, y, 60, 44) ? 0xFFFFD15C : 0xFF5A5288);
         face(g, x + 14, y + 6, EyeArt.PRESETS[i], 4);
      }
      g.drawCenteredString(this.font, Component.translatable("screen.pantheon.draw_eye"), cx, t + 80, 0xFFD9A8FF);
      int gx = cx - 80, gy = t + 92;
      for (int i = 0; i < art.length; i++) {
         int x = gx + i % EyeArt.W * CELL, y = gy + i / EyeArt.W * CELL;
         g.fill(x, y, x + CELL, y + CELL, 0xFF3D3660);
         g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, art[i] == '.' ? 0xFF17142A : 0xFF000000 | EyeArt.PALETTE[art[i] - '0']);
      }
      // previa: como fica na cabeca
      face(g, cx + 8, gy, new String(art), 8);
      for (int i = 0; i <= EyeArt.PALETTE.length; i++) {   // cores; a ultima e a borracha
         int x = cx - 100 + i * 20, y = t + 180;
         g.fill(x, y, x + 18, y + 18, i == color ? 0xFFFFD15C : 0xFF5A5288);
         g.fill(x + 2, y + 2, x + 16, y + 16, i < EyeArt.PALETTE.length ? 0xFF000000 | EyeArt.PALETTE[i] : 0xFF17142A);
         if (i == EyeArt.PALETTE.length) {
            g.drawString(this.font, "x", x + 6, y + 5, 0xFFFFFFFF);
         }
      }
   }

   private static String mirror(String a) {
      StringBuilder out = new StringBuilder();
      for (int row = 0; row < EyeArt.H; row++) {
         out.append(new StringBuilder(a.substring(row * EyeArt.W, (row + 1) * EyeArt.W)).reverse());
      }
      return out.toString();
   }

   private static boolean in(double mx, double my, int x, int y, int w, int h) {
      return mx >= x && my >= y && mx < x + w && my < y + h;
   }

   private boolean paint(double mx, double my) {
      int gx = this.width / 2 - 80, gy = top() + 92;
      if (!in(mx, my, gx, gy, EyeArt.W * CELL, EyeArt.H * CELL)) {
         return false;
      }
      art[(int) (my - gy) / CELL * EyeArt.W + (int) (mx - gx) / CELL] = color < EyeArt.PALETTE.length ? (char) ('0' + color) : '.';
      return true;
   }

   @Override
   public boolean mouseClicked(double mx, double my, int button) {
      int cx = this.width / 2, t = top();
      for (int i = 0; i < 3; i++) {
         if (in(mx, my, cx - 100 + i * 70, t + 30, 60, 44)) {
            System.arraycopy(EyeArt.PRESETS[i].toCharArray(), 0, art, 0, art.length);
            send("eyeart_" + EyeArt.PRESETS[i]);
            return true;
         }
      }
      for (int i = 0; i <= EyeArt.PALETTE.length; i++) {
         if (in(mx, my, cx - 100 + i * 20, t + 180, 18, 18)) {
            color = i;
            return true;
         }
      }
      return paint(mx, my) || super.mouseClicked(mx, my, button);
   }

   @Override
   public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
      return paint(mx, my) || super.mouseDragged(mx, my, button, dx, dy);
   }

   @Override
   public boolean mouseReleased(double mx, double my, int button) {
      if (in(mx, my, this.width / 2 - 80, top() + 92, EyeArt.W * CELL, EyeArt.H * CELL)) {
         send("eyeart_" + new String(art));   // salva o desenho ao soltar
      }
      return super.mouseReleased(mx, my, button);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
