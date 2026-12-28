package com.pantheon.entity;

public enum ServantOrder {
   FOLLOW("Seguindo"),
   GUARD("Protegendo"),
   ATTACK_KINGDOM("Atacando Reino"),
   WORK_BUILD("Construindo"),
   GATHER("Trabalhando");

   public final String label;

   private ServantOrder(String label) {
      this.label = label;
   }

   public static ServantOrder fromName(String name) {
      for (ServantOrder o : values()) {
         if (o.name().equalsIgnoreCase(name)) {
            return o;
         }
      }

      return FOLLOW;
   }
}
