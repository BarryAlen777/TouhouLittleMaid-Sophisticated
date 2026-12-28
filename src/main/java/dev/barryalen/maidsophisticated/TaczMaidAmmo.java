package dev.barryalen.maidsophisticated;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullFunction;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/** 只由 TaCZ 的弹药查询和消耗调用，不改变女仆对外提供的 Forge 物品栏。 */
public final class TaczMaidAmmo {
    private static final AtomicBoolean ERROR_LOGGED = new AtomicBoolean();

    private TaczMaidAmmo() {}

    public static <T> LazyOptional<T> ammoInventory(LivingEntity shooter, Capability<T> capability,
                                                    Direction side) {
        LazyOptional<T> original = shooter.getCapability(capability, side);
        if (capability != ForgeCapabilities.ITEM_HANDLER || side != null
                || !(shooter instanceof EntityMaid) || shooter.level().isClientSide) {
            return original;
        }
        CombinedInvWrapper joined = joinedInventory(shooter, original.orElse(null), false);
        return joined == null ? original : LazyOptional.of(() -> joined).cast();
    }

    public static <T> Optional<T> consume(LivingEntity shooter, LazyOptional<IItemHandler> original,
                                          NonNullFunction<? super IItemHandler, ? extends T> action) {
        return original.map(base -> {
            if (!(joinedInventory(shooter, base, true) instanceof AmmoConsumptionInventory joined)) {
                return action.apply(base);
            }
            T result = action.apply(joined);
            joined.saveUpdatedStacks();
            return result;
        });
    }

    private static CombinedInvWrapper joinedInventory(LivingEntity shooter, Object original, boolean consume) {
        if (!(shooter instanceof EntityMaid maid) || maid.level().isClientSide
                || !(original instanceof IItemHandlerModifiable base)) {
            return null;
        }
        try {
            IItemHandlerModifiable backpacks = MaidBackpackInv.of(maid);
            if (backpacks != null && backpacks.getSlots() > 0) {
                return consume ? new AmmoConsumptionInventory(base, backpacks)
                        : new CombinedInvWrapper(base, backpacks);
            }
        } catch (Exception | LinkageError error) {
            if (ERROR_LOGGED.compareAndSet(false, true)) {
                MaidSophisticated.LOGGER.warn("读取 TaCZ 女仆的精妙背包弹药失败，这次沿用原有物品栏。", error);
            }
        }
        return null;
    }

    /** TaCZ 扣散装弹走 extractItem，但扣弹药盒只改物品数据，必须把改好的盒子写回背包。 */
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
            // 保持原格子不动，让 TaCZ 改副本，好让精妙背包写回时能辨认出变化并保存。
            return inspected.computeIfAbsent(slot, ignored -> stack.copy());
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack extracted = super.extractItem(slot, amount, simulate);
            if (!simulate && !extracted.isEmpty()) {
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
