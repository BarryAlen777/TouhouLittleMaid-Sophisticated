package dev.barryalen.maidsophisticated;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MaidServerConfig {
    public static final int MIN_DISTANCE = 1;
    public static final int MAX_DISTANCE = 128;
    public static final int DEFAULT_DISTANCE = 8;
    static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.IntValue MAID_BACKPACK_ACCESS_DISTANCE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        MAID_BACKPACK_ACCESS_DISTANCE = builder
                .comment("Distance in blocks for opening and using a maid's Sophisticated Backpacks.",
                        "The player must be closer than this distance and still be tracking the maid.")
                .defineInRange("maidBackpackAccessDistance", DEFAULT_DISTANCE, MIN_DISTANCE, MAX_DISTANCE);
        SPEC = builder.build();
    }

    private MaidServerConfig() {}

    static int backpackAccessDistance() {
        return MAID_BACKPACK_ACCESS_DISTANCE.get();
    }

    public static boolean isValidDistance(int distance) {
        return distance >= MIN_DISTANCE && distance <= MAX_DISTANCE;
    }

    static boolean saveBackpackAccessDistance(int distance) {
        int previousDistance = backpackAccessDistance();
        if (distance == previousDistance) {
            return true;
        }
        try {
            // Forge 的服务端配置启用了自动保存，set 会写入当前存档并刷新读取缓存。
            MAID_BACKPACK_ACCESS_DISTANCE.set(distance);
            return true;
        } catch (RuntimeException saveError) {
            try {
                MAID_BACKPACK_ACCESS_DISTANCE.set(previousDistance);
            } catch (RuntimeException restoreError) {
                saveError.addSuppressed(restoreError);
            }
            MaidSophisticated.LOGGER.error("Could not save maid backpack access distance", saveError);
            return false;
        }
    }
}
