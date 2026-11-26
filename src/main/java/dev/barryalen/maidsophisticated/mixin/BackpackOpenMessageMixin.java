package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.SbCompat;
import net.minecraft.server.level.ServerPlayer;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BackpackOpenMessage.class, remap = false)
abstract class BackpackOpenMessageMixin {
    @Inject(method = "handleMessage", at = @At("HEAD"), cancellable = true, require = 1)
    private static void maidSophisticated$checkMaidAccess(ServerPlayer player, BackpackOpenMessage message,
                                                         CallbackInfo ci) {
        // 女仆背包的主窗口只能由已验证的标签页打开。原生请求只负责在现有窗口之间切换。
        if (SbCompat.rejectInvalidMaidMenu(player)
                || SbCompat.HANDLER_NAME.equals(((BackpackOpenMessageAccessor) message).maidSophisticated$getHandlerName())) {
            ci.cancel();
        }
    }
}
