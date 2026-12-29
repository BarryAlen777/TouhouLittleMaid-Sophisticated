package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.TaczMaidAmmo;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.capabilities.EntityCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 接入换弹前检查，以及直接从物品栏供弹的枪械检查。 */
@Pseudo
@Mixin(targets = "com.tacz.guns.api.item.gun.AbstractGunItem", remap = false)
public abstract class TaczGunAmmoCheckMixin {
    @Redirect(method = {
            "canReload(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z",
            "hasInventoryAmmo(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Z)Z"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getCapability("
            + "Lnet/neoforged/neoforge/capabilities/EntityCapability;Ljava/lang/Object;)Ljava/lang/Object;"), require = 0)
    private <T, C> Object maidSophisticated$checkBackpacks(LivingEntity shooter, EntityCapability<T, C> capability,
                                                          C context) {
        return TaczMaidAmmo.ammoInventory(shooter, capability, context);
    }
}
