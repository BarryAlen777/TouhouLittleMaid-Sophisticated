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

@Mixin(value = StorageContainerMenuBase.class, remap = false)
abstract class StorageMenuSyncMixin {
    @Shadow @Final protected Player player;

    @Inject(method = {"m_38946_", "broadcastChanges"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void maidSophisticated$checkBeforeSync(CallbackInfo ci) {
        if (player instanceof ServerPlayer serverPlayer
                && SbCompat.isInvalidMaidMenu(serverPlayer, (AbstractContainerMenu) (Object) this)) {
            ci.cancel();
        }
    }
}
