package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.SbCompat;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.20.1 版这个补丁叫 BackpackOpenMessageMixin，注的是 {@code handleMessage(ServerPlayer, Msg, Context)}。
 * 1.21.1 精妙背包把消息改成了 {@code CustomPacketPayload}，处理入口换成静态
 * {@code handlePayload(BackpackOpenPayload, IPayloadContext)}，玩家从 context 里取；
 * {@code handlerName} 在 record 上本来就是公开访问器，原来那个 Accessor 补丁不再需要。
 */
@Mixin(value = BackpackOpenPayload.class, remap = false)
abstract class BackpackOpenPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true, require = 1)
    private static void maidSophisticated$checkMaidAccess(BackpackOpenPayload payload, IPayloadContext context,
                                                          CallbackInfo ci) {
        // 女仆背包的主窗口只能由已验证的标签页打开。原生请求只负责在现有窗口之间切换。
        if (context.player() instanceof ServerPlayer player
                && (SbCompat.rejectInvalidMaidMenu(player)
                        || SbCompat.HANDLER_NAME.equals(payload.handlerName()))) {
            ci.cancel();
        }
    }
}
