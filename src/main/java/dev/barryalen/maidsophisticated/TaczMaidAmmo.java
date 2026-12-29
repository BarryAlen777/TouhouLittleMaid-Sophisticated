package dev.barryalen.maidsophisticated;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

/** 仅扩展 TaCZ 查弹、扣弹时看到的物品栏，不改女仆对外提供的物品栏。 */
public final class TaczMaidAmmo {
    private static final AtomicBoolean ERROR_LOGGED = new AtomicBoolean();

    private TaczMaidAmmo() {}

    // NeoForge 的 getCapability 直接返回可空对象，不再是 Forge 的 LazyOptional。
    public static <T, C> Object ammoInventory(LivingEntity shooter, EntityCapability<T, C> capability, C context) {
        T original = shooter.getCapability(capability, context);
        if (capability != Capabilities.ItemHandler.ENTITY || context != null) {
            return original;
        }
        CombinedInvWrapper joined = joinedInventory(shooter, original, false);
        return joined == null ? original : joined;
    }

    /** 只包装 TaCZ 原本的扣弹动作，弹种匹配、消耗顺序和实际数量仍由它决定。 */
    public static Function<IItemHandler, Integer> wrapConsumption(LivingEntity shooter,
                                                                  Function<IItemHandler, Integer> consume) {
        if (!(shooter instanceof EntityMaid)) {
            return consume;
        }
        return original -> {
            if (!(joinedInventory(shooter, original, true) instanceof AmmoConsumptionInventory joined)) {
                return consume.apply(original);
            }
            Integer result = consume.apply(joined);
            joined.saveUpdatedStacks();
            return result;
        };
    }

    private static CombinedInvWrapper joinedInventory(LivingEntity shooter, Object original, boolean consume) {
        if (!(shooter instanceof EntityMaid maid) || maid.level().isClientSide
                || !(original instanceof IItemHandlerModifiable base)) {
            return null;
        }
        try {
            IItemHandlerModifiable extra = MaidBackpackInv.of(maid);
            if (extra == null || extra.getSlots() == 0) {
                return null;
            }
            return consume ? new AmmoConsumptionInventory(base, extra) : new CombinedInvWrapper(base, extra);
        } catch (Exception | LinkageError error) {
            if (ERROR_LOGGED.compareAndSet(false, true)) {
                MaidSophisticated.LOGGER.warn("读取 TaCZ 女仆的精妙背包弹药失败，这次沿用原有物品栏。", error);
            }
            return null;
        }
    }

    /** 散装子弹直接提取；弹药盒由 TaCZ 原地改数据，必须改副本再写回，精妙背包才能识别变化。 */
    private static final class AmmoConsumptionInventory extends CombinedInvWrapper {
        private final int backpackStart;
        private final Map<Integer, ItemStack> inspected = new HashMap<>();

        private AmmoConsumptionInventory(IItemHandlerModifiable base, IItemHandlerModifiable backpacks) {
            super(base, backpacks);
            backpackStart = base.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            ItemStack stack = super.getStackInSlot(slot);
            if (slot < backpackStart || stack.isEmpty()) {
                return stack;
            }
            return inspected.computeIfAbsent(slot, ignored -> stack.copy());
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack extracted = super.extractItem(slot, amount, simulate);
            if (!simulate && !extracted.isEmpty()) {
                // 真实提取已经扣过，不能在最后把提取前的副本写回去。
                inspected.remove(slot);
            }
            return extracted;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            super.setStackInSlot(slot, stack);
            inspected.remove(slot);
        }

        private void saveUpdatedStacks() {
            inspected.forEach((slot, changed) -> {
                if (!ItemStack.matches(super.getStackInSlot(slot), changed)) {
                    super.setStackInSlot(slot, changed);
                }
            });
        }
    }
}
