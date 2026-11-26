package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.SbCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 女仆背包"设置页"的两道闸：窗口同步与有效性判断。设置菜单不挂 our stillValid 校验，
 * 访问失效后它自己每 tick 照同步 —— 这里和 {@link StorageMenuSyncMixin} 一样补上。
 */
@Mixin(value = BackpackSettingsContainerMenu.class, remap = false)
abstract class BackpackSettingsMenuMixin {
    @Inject(method = "broadcastChanges", at = @At("HEAD"), cancellable = true, require = 1)
    private void maidSophisticated$checkBeforeSync(CallbackInfo ci) {
        SettingsContainerMenu<?> menu = (SettingsContainerMenu<?>) (Object) this;
        if (menu.getPlayer() instanceof ServerPlayer player && SbCompat.isInvalidMaidMenu(player, menu)) {
            ci.cancel();
        }
    }
}

/**
 * 所有精妙存储的设置菜单（不只女仆这一路）共用的 {@code stillValid}：
 * 是女仆背包上下文且已失配就直接判否，原版会顺势把窗口关掉。
 * 非女仆的设置菜单 instanceof 不成立，行为原样。
 */
@Mixin(value = SettingsContainerMenu.class, remap = false)
abstract class StorageSettingsValidityMixin {
    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true, require = 1)
    private void maidSophisticated$checkMaidAccess(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (player instanceof ServerPlayer serverPlayer
                && SbCompat.isInvalidMaidMenu(serverPlayer, (AbstractContainerMenu) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
