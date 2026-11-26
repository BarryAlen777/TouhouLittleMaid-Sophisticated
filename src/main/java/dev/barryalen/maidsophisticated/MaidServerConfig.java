package dev.barryalen.maidsophisticated;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 服务端配置（每个存档一份，写在 {@code world/serverconfig/maid_sophisticated-server.toml}）。
 *
 * <p>目前只有一项：女仆精妙背包的访问距离。1.20.1 版把它从写死的 8 格改成了可配置，
 * 并配套了游戏内设置界面（{@code client.MaidServerConfigScreen}）——普通玩家打开只读，
 * 房主/OP 可以直接在界面里改并保存。</p>
 */
public final class MaidServerConfig {
    public static final int MIN_DISTANCE = 1;
    public static final int MAX_DISTANCE = 128;
    public static final int DEFAULT_DISTANCE = 8;
    static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue MAID_BACKPACK_ACCESS_DISTANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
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
            // NeoForge 的服务端配置启用了自动保存，set 会写入当前存档并刷新读取缓存。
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
