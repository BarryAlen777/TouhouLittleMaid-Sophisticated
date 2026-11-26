package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.SbCompat;
import net.minecraft.server.level.ServerPlayer;
import net.p3pp3rf1y.sophisticatedcore.network.SyncContainerClientDataMessage;
import net.p3pp3rf1y.sophisticatedcore.network.TransferFullSlotMessage;
import net.p3pp3rf1y.sophisticatedcore.network.TransferItemsMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 精妙核心的自定义操作消息在进入菜单前补做访问校验。 */
@Mixin(value = {SyncContainerClientDataMessage.class, TransferFullSlotMessage.class, TransferItemsMessage.class},
        remap = false)
abstract class StorageMenuMessageMixin {
    @Inject(method = "handleMessage", at = @At("HEAD"), cancellable = true, require = 1)
    private static void maidSophisticated$checkMaidAccess(ServerPlayer player, @Coerce Object message,
                                                         CallbackInfo ci) {
        if (SbCompat.rejectInvalidMaidMenu(player)) {
            ci.cancel();
        }
    }
}
