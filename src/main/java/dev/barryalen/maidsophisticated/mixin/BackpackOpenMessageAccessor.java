package dev.barryalen.maidsophisticated.mixin;

import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BackpackOpenMessage.class, remap = false)
public interface BackpackOpenMessageAccessor {
    @Accessor("handlerName")
    String maidSophisticated$getHandlerName();
}
