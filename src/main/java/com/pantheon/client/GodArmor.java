package com.pantheon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pantheon.god.GodType;
import com.pantheon.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import java.util.HashMap;
import java.util.Map;

// Armaduras com pecas em 3D (chifres, coroas, asas, ombreiras, capas).
final class GodArmor {
   private static HumanoidModel<LivingEntity> outer, inner;
   private static final Map<String, ModelPart> PARTS = new HashMap<>();

   private static ResourceLocation tex(String s) {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/models/armor/" + s + ".png");
   }

   private static ModelPart part(String key, float... boxes) {
      return PARTS.computeIfAbsent(key, k -> {
         MeshDefinition mesh = new MeshDefinition();
         PartDefinition root = mesh.getRoot();
         for (int i = 0; i < boxes.length; i += 7) {
            root.addOrReplaceChild("b" + i, CubeListBuilder.create().texOffs(0, 0).addBox(0, 0, 0, boxes[i + 3], boxes[i + 4], boxes[i + 5]),
               PartPose.offsetAndRotation(boxes[i], boxes[i + 1], boxes[i + 2], 0.0F, 0.0F, (float) Math.toRadians(boxes[i + 6])));
         }
         return LayerDefinition.create(mesh, 64, 64).bakeRoot();
      });
   }

   // x, y, z, largura, altura, fundo, inclinacao (cabeca vai de y=-8 a 0)
   private static float[] head(GodType g) {
      return switch (g) {
         case LOKI -> new float[]{-4.5F,-9,-5.5F,1.5F,3,1.5F,0, -5,-13,-4.5F,1.5F,5,1.5F,-20, -6,-16,-2.5F,1.5F,4,1.5F,0, 3,-9,-5.5F,1.5F,3,1.5F,0, 3.5F,-13,-4.5F,1.5F,5,1.5F,20, 4.5F,-16,-2.5F,1.5F,4,1.5F,0};
         case ANUBIS -> new float[]{-4.5F,-14,-1,2.5F,6,1.5F,-8, 2,-14,-1,2.5F,6,1.5F,8, -1.5F,-4,-8,3,2.5F,3,0};
         case SETH -> new float[]{-5,-14,-1,3,6,1.5F,-22, 2,-14,-1,3,6,1.5F,22, -1,-4,-8,2,2,3,0};
         case RA -> new float[]{-4,-18,0,8,8,1,0, -5,-16,0.2F,10,4,0.6F,0, -2,-19,0.2F,4,10,0.6F,0};
         case KHONSHU -> new float[]{-6,-15,-1,2,7,1.5F,-25, 4,-15,-1,2,7,1.5F,25, -4,-10,-1,8,2,1.5F,0};
         case ARTEMIS -> new float[]{-3,-11,-5,1.2F,3,1,-30, 2,-11,-5,1.2F,3,1,30, -1,-10,-5,2,2,1,0};
         case POSEIDON, QUIONE, HADES, HEFESTO, ETERNITY -> new float[]{-5,-11,-5,1.5F,4,1.5F,0, -0.75F,-13,-5,1.5F,6,1.5F,0, 3.5F,-11,-5,1.5F,4,1.5F,0, -5,-11,3.5F,1.5F,4,1.5F,0, 3.5F,-11,3.5F,1.5F,4,1.5F,0, -5,-8,-5,10,1.2F,1,0};
         case THOR, ODIN, HERMES, BOREAS -> new float[]{-7,-11,-1,2,5,1,-25, -9,-13,-0.5F,2,5,0.6F,-45, 5,-11,-1,2,5,1,25, 7,-13,-0.5F,2,5,0.6F,45};
         case ARES, ATENA -> new float[]{-1,-13,-5,2,4,10,0, -1,-11,5,2,7,1.5F,0};
         case ZEUS, APOLO -> new float[]{-5.2F,-9,-3,1,2,2,-30, -5.4F,-9,1,1,2,2,30, 4.2F,-9,-3,1,2,2,30, 4.4F,-9,1,1,2,2,-30, -3,-10,-5,6,1,1,0};
         case SOBEK -> new float[]{-2.5F,-4,-10,5,2,5,0, -1,-10,-3,2,2,2,0, -1,-10,1,2,2,2,0};
         case GALACTON -> new float[]{-7,-20,-1,2,14,2,-8, 5,-20,-1,2,14,2,8, -6,-10,-5,12,2,1.5F,0, -9,-12,-1,3,2,2,0, 6,-12,-1,3,2,2,0};
         case SAMSARA -> new float[]{-6,-14,-1,2,7,1.5F,-30, 4,-14,-1,2,7,1.5F,30, -5,-11,-5,10,2,1.5F,0, -1,-15,-4.5F,2,5,1,0, -7,-18,-1,2,5,1.5F,-55, 5,-18,-1,2,5,1.5F,55};
         case GOLEM -> new float[]{-1,-4,-7,2,4,2,0, -4,-11,-4,2,3,2,0, -1,-12,-4,2,4,2,0, 2,-11,-4,2,3,2,0};
         case BLAZE -> new float[]{-8,-10,-1,2,7,2,0, 6,-10,-1,2,7,2,0, -1,-14,5,2,7,2,0, -6,-13,-6,2,5,2,0, 4,-13,-6,2,5,2,0};
         case ENDERMAN -> new float[]{-5,-13,-1,2,6,2,-20, 3,-13,-1,2,6,2,20};
         case STEVE -> new float[]{-4.5F,-8.8F,-4.5F,9,1,9,0};
         case ALEX -> new float[]{2.5F,-6,4,2.5F,9,2,-10};
         case SKADI -> new float[]{-6,-12,-2,2,6,2,-18, 4,-12,-2,2,6,2,18, -5,-9.5F,-5,10,2,1.5F,0};
      };
   }

   private static void draw(ModelPart part, ModelPart follow, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer out, int light) {
      part.copyFrom(follow);
      part.render(pose, out, light, OverlayTexture.NO_OVERLAY);
   }

   private static void register(Item[] set, String material, String acc, GodType g, int tier) {
      ArmorRenderer.register((pose, buffers, stack, entity, slot, light, context) -> {
         if (outer == null) {
            var models = Minecraft.getInstance().getEntityModels();
            outer = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
            inner = new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
         }
         HumanoidModel<LivingEntity> m = slot == EquipmentSlot.LEGS ? inner : outer;
         context.copyPropertiesTo(m);
         m.setAllVisible(false);
         m.head.visible = slot == EquipmentSlot.HEAD;
         m.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
         m.rightArm.visible = m.leftArm.visible = slot == EquipmentSlot.CHEST;
         m.rightLeg.visible = m.leftLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
         boolean cosmic = material == null;
         var base = buffers.getBuffer(cosmic ? RenderType.endPortal()
            : RenderType.armorCutoutNoCull(tex(material + (slot == EquipmentSlot.LEGS ? "_layer_2" : "_layer_1"))));
         m.renderToBuffer(pose, base, light, OverlayTexture.NO_OVERLAY);
         if (slot == EquipmentSlot.HEAD && tier == 0 && (g == GodType.ETERNITY || g == GodType.GALACTON || g == GodType.STEVE || g == GodType.ALEX)) {
            eyes(pose, buffers, m.head, stack, g);
         }
         if (g == GodType.ETERNITY && tier == 0) {
            return;   // o mesmo corpo liso do ser do trono, sem enfeites
         }
         var extra = buffers.getBuffer(RenderType.armorCutoutNoCull(tex("acc_" + acc)));
         String k = g.id + tier;
         if (slot == EquipmentSlot.HEAD) {
            if (tier == 2) {
               draw(part("s" + k, -1, -11, -4, 2, 3, 8, 0), m.head, pose, extra, light);
            } else {
               draw(part("h" + g.id, head(g)), m.head, pose, extra, light);
               if (tier == 1) {
                  draw(part("plume", -1, -16, 0, 2, 8, 2, 0, -1, -15, 2, 2, 3, 6, 0), m.head, pose, extra, light);
               }
            }
         } else if (slot == EquipmentSlot.CHEST) {
            float big = tier == 0 ? 1 : tier == 1 ? 0.8F : 0.5F;
            draw(part("ra" + tier, -5.5F, -4.5F, -3.5F, 5 * big + 1, 2.5F, 7, -12, -6, -2, -3, 3 * big + 1, 2, 6, 0), m.rightArm, pose, extra, light);
            draw(part("la" + tier, -0.5F * big, -5.5F, -3.5F, 5 * big + 1, 2.5F, 7, 12, 1.5F, -2, -3, 3 * big + 1, 2, 6, 0), m.leftArm, pose, extra, light);
            draw(part("col" + tier, -5, -1, -3.2F, 10, 1.5F, 1, 0, -2, 3, -3.6F, 4, 4, 1, 0), m.body, pose, extra, light);
            if (tier < 2) {
               draw(part("cape" + tier, -5, 0, 3.2F, 10, tier == 0 ? 21 : 15, 0.6F, 0), m.body, pose, extra, light);
            }
         } else if (slot == EquipmentSlot.LEGS) {
            draw(part("belt" + tier, -4.8F, 10, -3, 9.6F, 2, 6, 0, -2, 12, -3.3F, 4, tier == 2 ? 4 : 7, 0.8F, 0), m.body, pose, extra, light);
         } else {
            draw(part("rb", -3.3F, 7, -3.3F, 6, 1.5F, 6.6F, 0, -1, 8.5F, -4, 2, 2, 1, 0), m.rightLeg, pose, extra, light);
            draw(part("lb", -2.7F, 7, -3.3F, 6, 1.5F, 6.6F, 0, -1, 8.5F, -4, 2, 2, 1, 0), m.leftLeg, pose, extra, light);
         }
      }, set[0], set[1], set[2], set[3]);
   }

// olhos desenhados e brilhantes: Eternidade mostra um so
   static void eyes(PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers,
         net.minecraft.client.model.geom.ModelPart head, net.minecraft.world.item.ItemStack stack, GodType god) {
      var data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
      var custom = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
      String art = com.pantheon.god.EyeArt.of(god, custom == null ? "" : custom.copyTag().getString("eye"));
      boolean one = god == GodType.ETERNITY, right = data != null && data.value() >= 3;
      pose.pushPose();
      head.translateAndRotate(pose);
      // brilho em volta, na cor do olho
      var glow = buffers.getBuffer(RenderType.entityTranslucentEmissive(tex_white()));
      int tint = 0x2858E8;
      for (char k : art.toCharArray()) {
         if (k != '.') {
            tint = com.pantheon.god.EyeArt.PALETTE[k - '0'];
         }
      }
      float top = art.startsWith("..") ? -4.0F : -5.0F;   // olho de 2 pixels ou de 4
      for (int side = -1; side <= 1; side += 2) {
         if (one && (side > 0) == right) {
            continue;
         }
         float x0 = side < 0 ? -3.0F : 1.0F;
         for (int ring = 1; ring <= 3; ring++) {
            float g = ring * 0.35F, z = (-5.19F + ring * 0.02F) / 16F;
            float[][] v = {{x0 - g, top - g}, {x0 - g, -3.0F + g}, {x0 + 2 + g, -3.0F + g}, {x0 + 2 + g, top - g}};
            for (float[] p : v) {
               glow.addVertex(pose.last(), p[0] / 16F, p[1] / 16F, z).setColor((110 - ring * 28) << 24 | tint).setUv(0.5F, 0.5F)
                  .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose.last(), 0.0F, 0.0F, -1.0F);
            }
         }
      }
      var c = buffers.getBuffer(RenderType.eyes(tex_white()));
      float px = 1.0F / 16F;   // um pixel do rosto
      for (int side = -1; side <= 1; side += 2) {
         if (one && (side > 0) == right) {
            continue;
         }
         float left = side < 0 ? -3.0F / 16F : 1.0F / 16F;
         for (int i = 0; i < art.length(); i++) {
            char k = art.charAt(i);
            if (k == '.') {
               continue;
            }
            int col = i % com.pantheon.god.EyeArt.W, row = i / com.pantheon.god.EyeArt.W;
            if (side > 0) {
               col = com.pantheon.god.EyeArt.W - 1 - col;   // o outro olho e espelhado
            }
            float x = left + col * px, y = -5.0F / 16F + row * px;
            quad(pose.last(), c, x, y, x + px, y + px, -5.2F / 16F, com.pantheon.god.EyeArt.PALETTE[k - '0']);
         }
      }
      pose.popPose();
   }

   private static ResourceLocation tex_white() {
      return ResourceLocation.fromNamespaceAndPath("pantheon", "textures/fx/white.png");
   }

   private static void quad(PoseStack.Pose p, com.mojang.blaze3d.vertex.VertexConsumer c, float x0, float y0, float x1, float y1, float z, int rgb) {
      float[][] q = {{x0, y0}, {x0, y1}, {x1, y1}, {x1, y0}};
      for (int i = 0; i < 8; i++) {   // as duas faces
         float[] a = q[i < 4 ? i : 7 - i];
         c.addVertex(p, a[0], a[1], z).setColor(0xFF000000 | rgb).setUv(0, 0)
            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 0, -1);
      }
   }

   static void registerAll() {
      for (GodType g : GodType.values()) {
         boolean e = g == GodType.ETERNITY;
         register(ModItems.getArmorSet(g), e ? null : "divine_" + g.id, g.id, g, 0);
         register(ModItems.getCaptainArmor(g), e ? null : "captain_" + g.id, "c_" + g.id, g, 1);
         if (!e) {
            register(ModItems.getServantArmor(g), "servant_" + g.id, "s_" + g.id, g, 2);
         }
      }
      register(ModItems.LIFE_ARMOR, "divine_samsara_life", "samsara_life", GodType.SAMSARA, 0);
      register(ModItems.GUARD_ARMOR, "divine_guard", "guard", GodType.ARES, 1);
   }
}
