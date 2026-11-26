package dev.barryalen.maidsophisticated;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;

/** 服务端原生菜单使用带校验的上下文，客户端仍按精妙背包自己的格式解包。 */
final class MaidBackpackContext extends BackpackContext.Item {
    private final ItemStack equippedBackpack;

    MaidBackpackContext(String maidId, int slot, ItemStack equippedBackpack) {
        super(SbCompat.HANDLER_NAME, maidId, slot, false);
        this.equippedBackpack = equippedBackpack;
    }

    @Override
    public boolean canInteractWith(Player player) {
        return SbCompat.stackOfMaidSlot(player, identifier, backpackSlotIndex) == equippedBackpack;
    }

    @Override
    public BackpackContext getSubBackpackContext(int subSlot, boolean saveAfterOpen) {
        return new SubBackpack(this, subSlot, saveAfterOpen);
    }

    static boolean isMaidContext(BackpackContext context) {
        return context instanceof MaidBackpackContext || context instanceof SubBackpack;
    }

    private static final class SubBackpack extends BackpackContext.ItemSubBackpack {
        private final MaidBackpackContext root;

        SubBackpack(MaidBackpackContext root, int subSlot, boolean saveAfterOpen) {
            super(SbCompat.HANDLER_NAME, root.identifier, root.backpackSlotIndex, false, subSlot, saveAfterOpen);
            this.root = root;
        }

        @Override
        public boolean canInteractWith(Player player) {
            return root.canInteractWith(player);
        }

        @Override
        public BackpackContext getParentBackpackContext() {
            // 返回主包时由精妙背包重新生成自己的包装对象，校验仍绑定原来装备的物品。
            return new MaidBackpackContext(identifier, backpackSlotIndex, root.equippedBackpack);
        }

        @Override
        public BackpackContext getSubBackpackContext(int subSlot, boolean saveAfterOpen) {
            return new SubBackpack(root, subSlot, saveAfterOpen);
        }
    }
}
