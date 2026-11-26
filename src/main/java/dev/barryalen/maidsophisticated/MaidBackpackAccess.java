package dev.barryalen.maidsophisticated;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** 女仆精妙背包窗口的服务端访问规则。 */
public final class MaidBackpackAccess {
    // 追踪事件与窗口操作都在服务端线程处理。用玩家实例区分重连或重生前后的会话。
    private static final Map<ServerPlayer, Set<UUID>> TRACKED_MAIDS = new WeakHashMap<>();

    private MaidBackpackAccess() {}

    static void startTracking(ServerPlayer player, LivingEntity maid) {
        TRACKED_MAIDS.computeIfAbsent(player, ignored -> new HashSet<>()).add(maid.getUUID());
    }

    static void stopTracking(ServerPlayer player, LivingEntity maid) {
        Set<UUID> maids = TRACKED_MAIDS.get(player);
        if (maids != null) {
            maids.remove(maid.getUUID());
            if (maids.isEmpty()) {
                TRACKED_MAIDS.remove(player);
            }
        }
    }

    static void clearTracking(ServerPlayer player) {
        TRACKED_MAIDS.remove(player);
    }

    /**
     * 打开/操作女仆背包的统一校验：实体可用 → 是主人 → 在 {@link MaidServerConfig} 配的
     * 距离内 → 该玩家当前确实在追踪这只女仆（服务端追踪名单，见 Events 的追踪事件）。
     */
    public static Result check(ServerPlayer player, @Nullable LivingEntity maid) {
        if (maid == null || !maid.isAlive() || maid.isRemoved() || maid.level() != player.level()
                || player.serverLevel().getEntity(maid.getId()) != maid || !Events.isMaid(maid)) {
            return Result.UNAVAILABLE;
        }
        if (!(maid instanceof TamableAnimal tamable) || !player.getUUID().equals(tamable.getOwnerUUID())) {
            return Result.NOT_OWNER;
        }
        double distance = MaidServerConfig.backpackAccessDistance();
        if (maid.distanceToSqr(player) >= distance * distance) {
            return Result.TOO_FAR;
        }
        Set<UUID> maids = TRACKED_MAIDS.get(player);
        return maids != null && maids.contains(maid.getUUID()) && MaidBackpackData.of(maid).isPresent()
                ? Result.ALLOWED : Result.UNAVAILABLE;
    }

    public enum Result {
        ALLOWED(null),
        UNAVAILABLE("maid_unavailable"),
        NOT_OWNER("maid_not_owner"),
        TOO_FAR("maid_too_far");

        @Nullable
        private final String message;

        Result(@Nullable String message) {
            this.message = message;
        }

        public boolean allowed() {
            return this == ALLOWED;
        }

        /** 被拒时给玩家一行热栏提示（ALLOWED 无提示，静默返回）。 */
        public void notifyPlayer(ServerPlayer player) {
            if (message != null) {
                player.displayClientMessage(Component.translatable("gui.maid_sophisticated." + message), true);
            }
        }
    }
}
