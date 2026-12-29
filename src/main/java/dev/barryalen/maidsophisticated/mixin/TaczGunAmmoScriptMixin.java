package dev.barryalen.maidsophisticated.mixin;

import dev.barryalen.maidsophisticated.TaczMaidAmmo;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.function.Function;

/** 接入 TaCZ 换弹脚本的余弹检查和实际扣除。 */
@Pseudo
@Mixin(targets = "com.tacz.guns.item.ModernKineticGunScriptAPI", remap = false)
public abstract class TaczGunAmmoScriptMixin {
    @Shadow private LivingEntity shooter;

    @Redirect(method = "hasAmmoToConsume()Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getCapability("
                    + "Lnet/neoforged/neoforge/capabilities/EntityCapability;Ljava/lang/Object;)Ljava/lang/Object;"),
            require = 0)
    private <T, C> Object maidSophisticated$checkBackpacks(LivingEntity entity, EntityCapability<T, C> capability,
                                                          C context) {
        return TaczMaidAmmo.ammoInventory(entity, capability, context);
    }

    // 只包装取出物品栏后的第一个 Optional.map，保留原本无物品栏、无限弹药和虚拟弹药的处理。
    @ModifyArg(method = "consumeAmmoFromPlayer(I)I",
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getCapability("
                    + "Lnet/neoforged/neoforge/capabilities/EntityCapability;Ljava/lang/Object;)Ljava/lang/Object;")),
            at = @At(value = "INVOKE", target = "Ljava/util/Optional;map(Ljava/util/function/Function;)Ljava/util/Optional;",
                    ordinal = 0), index = 0, require = 0)
    private Function<IItemHandler, Integer> maidSophisticated$consumeBackpackAmmo(Function<IItemHandler, Integer> action) {
        return TaczMaidAmmo.wrapConsumption(shooter, action);
    }
}
