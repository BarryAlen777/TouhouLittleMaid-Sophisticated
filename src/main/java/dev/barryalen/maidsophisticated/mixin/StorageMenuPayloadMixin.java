package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.SbCompat;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.p3pp3rf1y.sophisticatedcore.network.SyncContainerClientDataPayload;
import net.p3pp3rf1y.sophisticatedcore.network.TransferFullSlotPayload;
import net.p3pp3rf1y.sophisticatedcore.network.TransferItemsPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 精妙核心的自定义操作消息在进入菜单前补做访问校验。
 *
 * <p>1.20.1 版注的是三个 {@code *Message.handleMessage}；1.21.1 这三个类都改成了
 * record 形态的 {@code *Payload}，静态处理入口统一叫 {@code handlePayload}，
 * 注入点等价。这些包不走原版的 stillValid：女仆走远后背包窗口还开着时，
 * 光靠 stillValid 关窗的间隙足够恶意客户端把包发上来了。</p>
 */
@Mixin(value = {SyncContainerClientDataPayload.class, TransferFullSlotPayload.class, TransferItemsPayload.class},
        remap = false)
abstract class StorageMenuPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true, require = 1)
    private static void maidSophisticated$checkMaidAccess(@Coerce Object payload, IPayloadContext context,
                                                          CallbackInfo ci) {
        if (context.player() instanceof ServerPlayer player && SbCompat.rejectInvalidMaidMenu(player)) {
            ci.cancel();
        }
    }
}
