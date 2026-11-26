package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.SbCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 女仆背包的原生界面失配（走远 / 换堆 / 不再被追踪）时，每 tick 的槽位同步也要停掉——
 * 关窗的 stillValid 与这里之间总有一瞬间，别把背包内容继续往已经不该看的客户端推。
 *
 * <p>1.20.1 版注入点写的是 {@code {"m_38946_", "broadcastChanges"}}：前一个是 Forge 的
 * SRG 名。NeoForge 1.21.1 开发和生产环境都用官方映射，只需 {@code broadcastChanges}。</p>
 */
@Mixin(value = StorageContainerMenuBase.class, remap = false)
abstract class StorageMenuSyncMixin {
    @Shadow @Final protected Player player;

    @Inject(method = "broadcastChanges", at = @At("HEAD"), cancellable = true, require = 1)
    private void maidSophisticated$checkBeforeSync(CallbackInfo ci) {
        if (player instanceof ServerPlayer serverPlayer
                && SbCompat.isInvalidMaidMenu(serverPlayer, (AbstractContainerMenu) (Object) this)) {
            ci.cancel();
        }
    }
}
