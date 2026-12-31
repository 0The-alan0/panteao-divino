package com.pantheon.god;

import java.util.ArrayList;
import java.util.List;

public enum GodType {
   ANUBIS(
      "anubis",
      "Anúbis",
      GodDomain.DESERT,
      "Deus dos Mortos e do Deserto",
      "Julgamento de Areia (dano massivo, cegueira e wither)",
      "Guerreiro de Anúbis",
      "Força II, Resistência II, Regeração e Fogo",
      45
   ),
   SETH(
      "seth",
      "Seth",
      GodDomain.DESERT,
      "Deus das Tempestades de Areia",
      "Vendaval Árido (tempestade devastadora em área)",
      "Sentinela de Seth",
      "Força II, Velocidade II, Super Pulo e Resistência",
      40
   ),
   KHONSHU(
      "khonshu",
      "Khonshu",
      GodDomain.MOON,
      "Deus da Lua (Cavaleiro da Lua)",
      "Lâminas Lunares (onda prateada + grande cura)",
      "Cavaleiro da Lua",
      "Força II, Regeneração II, Resistência e Visão Noturna",
      40
   ),
   ARTEMIS(
      "artemis",
      "Ártemis",
      GodDomain.MOON,
      "Deusa da Lua e da Caça",
      "Chuva de Flechas Lunares (rajada mortal de prata)",
      "Caçador da Lua",
      "Visão Noturna, Velocidade II, Força II e Pulo",
      35
   ),
   RA(
      "ra",
      "Rá",
      GodDomain.SUN,
      "Deus Supremo do Sol",
      "Raio Solar (explosão ardente devastadora)",
      "Guardião de Rá",
      "Força II, Resistência II e Imunidade ao Fogo",
      45
   ),
   APOLO(
      "apolo",
      "Apolo",
      GodDomain.SUN,
      "Deus da Luz e da Cura",
      "Aura Solar (cura total + Absorção + servos)",
      "Sacerdote Solar",
      "Regeneração II, Força II, Resistência e Luz",
      55
   ),
   POSEIDON(
      "poseidon",
      "Poseidon",
      GodDomain.OCEAN,
      "Deus dos Mares e Oceanos",
      "Maremoto Abissal (onda gigante + raios marinhos)",
      "Guerreiro Tritão",
      "Respiração Aquática, Golfinho, Força II e Resistência",
      40
   ),
   SOBEK(
      "sobek",
      "Sobek",
      GodDomain.OCEAN,
      "Deus dos Rios e das Águas",
      "Fúria do Rio (empurrão brutal + armadura divina)",
      "Guardião de Sobek",
      "Respiração Aquática, Resistência II e Força II",
      45
   ),
   ZEUS(
      "zeus",
      "Zeus",
      GodDomain.SKY,
      "Rei do Olimpo e do Trovão",
      "Julgamento do Olimpo (chuva de raios mortais)",
      "Sentinela do Olimpo",
      "Força II, Resistência II, Velocidade e Voo Olímpico",
      40
   ),
   THOR(
      "thor",
      "Thor",
      GodDomain.SKY,
      "Deus do Trovão e de Asgard",
      "Impacto do Mjölnir (raio gigante + voo relâmpago!)",
      "Guerreiro de Asgard",
      "Força III, Resistência II e Voo com Mjölnir",
      40
   ),
   ODIN(
      "odin",
      "Odin",
      GodDomain.ASGARD,
      "Pai de Todos — Rei de Asgard",
      "Ira de Asgard (raios reais + escudo + dano em área)",
      "Einherjar de Odin",
      "Força III, Resistência II, Regeneração e Visão Noturna",
      45
   ),
   LOKI(
      "loki",
      "Loki",
      GodDomain.ASGARD,
      "Deus da Mentira e da Trapaça",
      "Ilusão Sombria (invisível + teleporte + veneno em área)",
      "Ilusão de Loki",
      "Velocidade II, Força II, Resistência e Super Pulo",
      40
   ),
   HADES(
      "hades",
      "Hades",
      GodDomain.UNDERWORLD,
      "Senhor do Submundo",
      "Chama das Almas (fogo azul devastador + dreno)",
      "Guardião das Almas",
      "Força II, Resistência II, Imunidade ao Fogo e Visão",
      40
   ),
   ARES(
      "ares",
      "Ares",
      GodDomain.UNDERWORLD,
      "Deus da Guerra",
      "Grito de Guerra (exército imortal + fúria total)",
      "Legionário de Ares",
      "Força III, Resistência II e Velocidade II",
      55
   ),
   SKADI(
      "skadi", "Skadi", GodDomain.WINTER, "Deusa do Inverno e da Caça",
      "Avalanche (dano e congelamento em área)", "Caçadora da Neve", "Força II, Velocidade e Resistência", 40
   ),
   QUIONE(
      "quione", "Quione", GodDomain.WINTER, "Deusa da Neve",
      "Nevasca (congela e cega os inimigos)", "Guarda de Gelo", "Força e Regeneração", 40
   ),
   BOREAS(
      "boreas", "Bóreas", GodDomain.WINTER, "Deus do Vento Norte",
      "Vento Gélido (lança inimigos longe)", "Sopro do Norte", "Velocidade II, Força e Voo", 40
   ),
   ATENA(
      "atena", "Atena", GodDomain.SKY, "Deusa da Sabedoria e da Guerra",
      "Égide (escudo e golpe em área)", "Hoplita de Atena", "Força II e Resistência", 45
   ),
   HERMES(
      "hermes", "Hermes", GodDomain.SKY, "Mensageiro dos Deuses",
      "Passo Veloz (avanço relâmpago)", "Corredor de Hermes", "Velocidade III, Pulo e Voo", 20
   ),
   HEFESTO(
      "hefesto", "Hefesto", GodDomain.UNDERWORLD, "Deus da Forja",
      "Erupção (fogo ao redor)", "Ferreiro Autômato", "Força II e Imunidade ao Fogo", 45
   ),
   ETERNITY(
      "eternity", "Eternidade", GodDomain.COSMIC, "O Ser que contém o Universo",
      "Big Bang (atinge tudo ao redor e cura você)", "Fragmento Estelar", "Voo, força e proteção cósmicas", 100
   ),
   GALACTON(
      "galacton", "Galacton", GodDomain.COSMIC, "O Devorador de Mundos",
      "Fome Cósmica (puxa e devora a vida dos inimigos)", "Arauto do Vazio", "Gigante, força e voo", 120
   ),
   SAMSARA(
      "samsara", "Samsara", GodDomain.COSMIC, "O Ciclo da Vida e da Morte",
      "Ceifa das Almas / Florescer", "Alma do Ciclo", "Voo, força e renascimento", 120
   ),
   GOLEM(
      "golem", "Rei Golem", GodDomain.VANILLA, "Rei do Overworld",
      "Soco de Ferro (arremessa os inimigos)", "Golem Guardião", "Muita vida e força", 40
   ),
   BLAZE(
      "blaze", "Rei Blaze", GodDomain.VANILLA, "Rei do Nether",
      "Chuva de Fogo", "Blaze Servo", "Voo e imunidade ao fogo", 35
   ),
   ENDERMAN(
      "enderman", "Deus Enderman", GodDomain.VANILLA, "Deus do The End",
      "Teleporte do Fim", "Enderman Servo", "Velocidade e visão noturna", 15
   ),
   STEVE(
      "steve", "Steve", GodDomain.VANILLA, "Deus da Terra",
      "Terremoto", "Minerador", "Força, resistência e pressa", 45
   ),
   ALEX(
      "alex", "Alex", GodDomain.VANILLA, "Deusa da Água",
      "Onda Gigante (empurra e cura)", "Exploradora", "Respira e nada na água", 40
   );

   public final String id;
   public final String displayName;
   public final GodDomain domain;
   public final String title;
   public final String powerDesc;
   public final String servantName;
   public final String passiveDesc;
   public final int cooldownTicks;

   private GodType(String id, String displayName, GodDomain domain, String title, String powerDesc, String servantName, String passiveDesc, int cooldownTicks) {
      this.id = id;
      this.displayName = displayName;
      this.domain = domain;
      this.title = title;
      this.powerDesc = powerDesc;
      this.servantName = servantName;
      this.passiveDesc = passiveDesc;
      this.cooldownTicks = cooldownTicks;
   }

   public boolean isCosmic() {
      return this == ETERNITY || this == GALACTON || this == SAMSARA;
   }

   public boolean isVanilla() {
      return this.domain == GodDomain.VANILLA;
   }

   public net.minecraft.network.chat.MutableComponent title1() {
      return tr("name");
   }

   public net.minecraft.network.chat.MutableComponent title() {
      return tr("title");
   }

   public net.minecraft.network.chat.MutableComponent power() {
      return tr("power");
   }

   public net.minecraft.network.chat.MutableComponent passive() {
      return tr("passive");
   }

   public net.minecraft.network.chat.MutableComponent servant() {
      return tr("servant");
   }

   private net.minecraft.network.chat.MutableComponent tr(String what) {
      return net.minecraft.network.chat.Component.translatable("god.pantheon." + this.id + "." + what);
   }

   public static GodType fromId(String id) {
      if (id == null) {
         return null;
      } else {
         for (GodType g : values()) {
            if (g.id.equalsIgnoreCase(id)) {
               return g;
            }
         }

         return null;
      }
   }

   public static List<GodType> byDomain(GodDomain domain) {
      List<GodType> list = new ArrayList<>();

      for (GodType g : values()) {
         if (g.domain == domain) {
            list.add(g);
         }
      }

      return list;
   }
}
