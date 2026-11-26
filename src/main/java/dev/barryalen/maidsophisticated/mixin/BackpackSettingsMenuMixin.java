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

@Mixin(value = BackpackSettingsContainerMenu.class, remap = false)
abstract class BackpackSettingsMenuMixin {
    // 发布版依赖使用 SRG 方法名，开发环境则可能使用官方映射。
    @Inject(method = {"m_38946_", "broadcastChanges"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void maidSophisticated$checkBeforeSync(CallbackInfo ci) {
        SettingsContainerMenu<?> menu = (SettingsContainerMenu<?>) (Object) this;
        if (menu.getPlayer() instanceof ServerPlayer player && SbCompat.isInvalidMaidMenu(player, menu)) {
            ci.cancel();
        }
    }
}

@Mixin(value = SettingsContainerMenu.class, remap = false)
abstract class StorageSettingsValidityMixin {
    @Inject(method = {"m_6875_", "stillValid"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void maidSophisticated$checkMaidAccess(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (player instanceof ServerPlayer serverPlayer
                && SbCompat.isInvalidMaidMenu(serverPlayer, (AbstractContainerMenu) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
