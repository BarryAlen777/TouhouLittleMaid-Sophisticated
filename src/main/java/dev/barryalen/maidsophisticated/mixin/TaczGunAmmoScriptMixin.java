package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.TaczMaidAmmo;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullFunction;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/** 接上 TaCZ 换弹过程中的剩余弹药检查和实际扣除。 */
@Pseudo
@Mixin(targets = "com.tacz.guns.item.ModernKineticGunScriptAPI", remap = false)
public abstract class TaczGunAmmoScriptMixin {
    @Shadow private LivingEntity shooter;

    @Redirect(method = "hasAmmoToConsume()Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getCapability("
                    + "Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/core/Direction;)"
                    + "Lnet/minecraftforge/common/util/LazyOptional;"), require = 0)
    private <T> LazyOptional<T> maidSophisticated$checkBackpacks(LivingEntity shooter, Capability<T> capability,
                                                                 Direction side) {
        return TaczMaidAmmo.ammoInventory(shooter, capability, side);
    }

    @Redirect(method = "consumeAmmoFromPlayer(I)I", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/common/util/LazyOptional;map("
                    + "Lnet/minecraftforge/common/util/NonNullFunction;)Ljava/util/Optional;"), require = 0)
    private Optional<Integer> maidSophisticated$consumeBackpackAmmo(LazyOptional<IItemHandler> original,
                                                                    NonNullFunction<? super IItemHandler,
                                                                            ? extends Integer> action) {
        return TaczMaidAmmo.consume(shooter, original, action);
    }
}
