package com.pantheon.client;

import com.pantheon.network.PantheonNetwork;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Preferencias: formato do olho brilhante e o lado (Eternidade).
public class PreferencesScreen extends Screen {
   private final Screen back;

   public PreferencesScreen(Screen back) {
      super(Component.translatable("screen.pantheon.preferences"));
      this.back = back;
   }

   @Override
   protected void init() {
      int cx = this.width / 2;
      for (int i = 0; i < 6; i++) {
         int v = i;
         this.addRenderableWidget(Button.builder(Component.translatable("eye.pantheon.style" + i % 3)
               .append(" - ").append(Component.translatable(i < 3 ? "eye.pantheon.left" : "eye.pantheon.right")),
            b -> ClientPlayNetworking.send(new PantheonNetwork.CommandActionPayload("eye_" + v)))
            .bounds(cx - 154 + (i / 3) * 158, 60 + (i % 3) * 24, 150, 20).build());
      }
      this.addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> this.minecraft.setScreen(this.back))
         .bounds(cx - 50, 140, 100, 20).build());
   }

   @Override
   public void render(GuiGraphics g, int mx, int my, float delta) {
      super.render(g, mx, my, delta);
      g.drawCenteredString(this.font, this.title, this.width / 2, 24, 0xFFFFD15C);
      g.drawCenteredString(this.font, Component.translatable("screen.pantheon.preferences.hint"), this.width / 2, 40, 0xFFD0CCF0);
   }
}
