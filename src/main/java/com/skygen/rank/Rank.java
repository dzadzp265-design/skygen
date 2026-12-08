package com.skygen.rank;

public class Rank {

    public enum Level {
        DEFAULT("§7Gracz", 10, 0.0, 1.0),
        VIP("§a[VIP]", 15, 0.10, 0.85),
        MVP("§b[MVP]", 20, 0.20, 0.70),
        ELITE("§d[ELITE]", 30, 0.30, 0.50),
        LEGEND("§6[LEGEND]", 40, 0.40, 0.35),
        ADMIN("§c[ADMIN]", 50, 0.50, 0.10);

        private final String displayName;
        private final int maxUpgradeLevel;
        private final double shopDiscount;
        private final double kitCooldownMultiplier;

        Level(String displayName, int maxUpgradeLevel, double shopDiscount, double kitCooldownMultiplier) {
            this.displayName = displayName;
            this.maxUpgradeLevel = maxUpgradeLevel;
            this.shopDiscount = shopDiscount;
            this.kitCooldownMultiplier = kitCooldownMultiplier;
        }

        public String getDisplayName() { return displayName; }
        public int getMaxUpgradeLevel() { return maxUpgradeLevel; }
        public double getShopDiscount() { return shopDiscount; }
        public double getKitCooldownMultiplier() { return kitCooldownMultiplier; }
    }
}
