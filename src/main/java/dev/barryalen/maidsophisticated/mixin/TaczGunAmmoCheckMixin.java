package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.TaczMaidAmmo;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 接上 TaCZ 开始换弹前的检查，以及背包直读枪械的弹药检查。 */
@Pseudo
@Mixin(targets = "com.tacz.guns.api.item.gun.AbstractGunItem", remap = false)
public abstract class TaczGunAmmoCheckMixin {
    @Redirect(method = {
            "canReload(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z",
            "hasInventoryAmmo(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Z)Z"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getCapability("
            + "Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/core/Direction;)"
            + "Lnet/minecraftforge/common/util/LazyOptional;"), require = 0)
    private <T> LazyOptional<T> maidSophisticated$checkBackpacks(LivingEntity shooter, Capability<T> capability,
                                                                 Direction side) {
        return TaczMaidAmmo.ammoInventory(shooter, capability, side);
    }
}
