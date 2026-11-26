package dev.barryalen.maidsophisticated;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * 服务端原生菜单使用带校验的上下文，客户端仍按精妙背包自己的格式解包。
 *
 * <p>校验落在 {@link #canInteractWith(Player)}：走远了、不是主人、不再被追踪，
 * 或者槽里的背包堆被换掉（对象身份比对），原生菜单的 {@code stillValid} 下一 tick
 * 就会把窗口关掉；精妙自己那几条自定义操作包由 {@code mixin} 包里的补丁补做同一份校验。</p>
 *
 * <p>与 1.20.1 版的差别只有一个：构造时可以把 {@link SbCompat} 的共享背包包装预填进
 * 父类的 {@code backpackWrapper} 字段（1.21.1 精妙每 tick 自查"存储物品有没有被动过"，
 * 比对的是对象引用，不预填就会被自己的自动路径踢窗）。</p>
 */
final class MaidBackpackContext extends BackpackContext.Item {
    private final ItemStack equippedBackpack;
    /** 这只上下文指向哪位女仆的第几格（{@link SbCompat} 的开窗登记用，免去再拆字符串）。 */
    final UUID maidId;
    final int maidSlot;

    MaidBackpackContext(String maidId, int slot, ItemStack equippedBackpack,
                        @Nullable IBackpackWrapper sharedWrapper) {
        super(SbCompat.HANDLER_NAME, maidId, slot, false);
        this.equippedBackpack = equippedBackpack;
        this.maidId = UUID.fromString(maidId);
        this.maidSlot = slot;
        if (sharedWrapper != null) {
            this.backpackWrapper = sharedWrapper;
        }
    }

    @Override
    public boolean canInteractWith(Player player) {
        return SbCompat.stackOfMaidSlot(player, identifier, backpackSlotIndex) == equippedBackpack;
    }

    @Override
    public BackpackContext getSubBackpackContext(int subSlot, boolean saveAfterOpen) {
        return new SubBackpack(identifier, backpackSlotIndex, this, subSlot, saveAfterOpen);
    }

    static boolean isMaidContext(BackpackContext context) {
        return context instanceof MaidBackpackContext || context instanceof SubBackpack;
    }

    /**
     * 女仆背包里嵌套背包的上下文。校验一路转回主包（{@link #root}）：
     * 子包窗口开着的瞬间主人走远了，子包和它下面的主包都要一并失效。
     */
    private static final class SubBackpack extends BackpackContext.ItemSubBackpack {
        private final MaidBackpackContext root;

        // 构造参数里的 identifier/slot 由主包实例自己（this 限定）读出后传入：
        // 父类的 protected 字段不能经"别的实例"访问（JLS 6.6.2.2），只能这么绕一手。
        private SubBackpack(String identifier, int slot, MaidBackpackContext root,
                            int subSlot, boolean saveAfterOpen) {
            super(SbCompat.HANDLER_NAME, identifier, slot, false, subSlot, saveAfterOpen);
            this.root = root;
        }

        @Override
        public boolean canInteractWith(Player player) {
            return root.canInteractWith(player);
        }

        @Override
        public BackpackContext getParentBackpackContext() {
            // 返回主包时由精妙背包重新生成自己的包装对象，校验仍绑定原来装备的物品，
            // 并继续预填共享包装，免得回到主包那一刻自动界面和菜单又各用一套物品栏。
            return new MaidBackpackContext(identifier, backpackSlotIndex, root.equippedBackpack,
                    SbCompat.sharedWrapperFor(root.equippedBackpack));
        }

        @Override
        public BackpackContext getSubBackpackContext(int subSlot, boolean saveAfterOpen) {
            return new SubBackpack(identifier, backpackSlotIndex, root, subSlot, saveAfterOpen);
        }
    }
}
