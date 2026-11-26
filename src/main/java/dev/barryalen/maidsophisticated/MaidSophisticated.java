package dev.barryalen.maidsophisticated;

import dev.barryalen.maidsophisticated.advancement.AllMaidBackpacksTrigger;
import dev.barryalen.maidsophisticated.advancement.FirstMaidBackpackTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Touhou Little Maid：Sophisticated（启动器显示名：车万女仆：这很精妙）模组入口。
 *
 * 设计要点：
 * - 女仆拥有一个独立的"精妙背包槽"（最多同时装备 3 个），通过 capability 挂在女仆实体上，
 *   完全不占用女仆自身饰品格（Bauble）或任何玩家装备槽。
 * - 打开女仆界面时，顶部第四个空标签就是本模组的"精妙背包"页：三个专属槽 +
 *   内容网格（解锁后显示精妙背包内部，带滚动条）。原生界面按钮仍可跳到精妙背包自己的双页签。
 * - 精妙背包（sophisticatedbackpacks）或车万女仆（touhou_little_maid）没装时，
 *   所有相关逻辑都会被安全跳过，不会崩溃。
 */
@Mod(MaidSophisticated.MOD_ID)
public final class MaidSophisticated {
    public static final String MOD_ID = "maid_sophisticated";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public static final String SB_MOD_ID = "sophisticatedbackpacks";
    public static final String TLM_MOD_ID = "touhou_little_maid";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);
    /** 自定义进度触发器：NeoForge 1.21.1 起走注册表，不再运行期手动 register */
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, MOD_ID);

    public MaidSophisticated(IEventBus bus) {
        // 服务端配置（女仆精妙背包访问距离）：每个存档一份，进世界时加载，可从游戏内设置界面修改
        net.neoforged.fml.ModLoadingContext.get().getActiveContainer()
                .registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, MaidServerConfig.SPEC);

        // 触发各注册器类的静态初始化，把它们往 DeferredRegister 里塞的注册都建好
        ModItems.init();
        ModMenus.init();

        ITEMS.register(bus);
        ModMenus.MENUS.register(bus);

        // "这就很妙"（第一个背包）与"我什么都不缺了"（三个槽全满）两个自定义进度触发器
        TRIGGERS.register("first_maid_backpack", () -> FirstMaidBackpackTrigger.INSTANCE);
        TRIGGERS.register("all_maid_backpacks", () -> AllMaidBackpacksTrigger.INSTANCE);
        TRIGGERS.register(bus);

        // 向精妙背包注册"女仆背包槽"处理器（只在精妙背包在场时）
        if (ModList.get().isLoaded(SB_MOD_ID)) {
            SbCompat.registerProvider();
        }

        // 网络消息注册挪到 NeoForge 的载荷注册事件（模组总线）
        bus.addListener(ModNetwork::register);
        // 女仆实体的"精妙背包槽"能力注册（按注册表名找女仆，缺席时自动跳过）
        bus.addListener(MaidCaps::register);
        NeoForge.EVENT_BUS.register(Events.class);
        // 拾取相关的挂钩用到了车万女仆自己的事件类，没装女仆模组时不能注册
        if (ModList.get().isLoaded(TLM_MOD_ID)) {
            NeoForge.EVENT_BUS.register(PickupEvents.class);
        }
    }

    /**
     * 模组在场与否运行期永远不会变，查一次存下来。
     *
     * <p>{@code sophisticatedBackpacksLoaded()} 会被 {@link MaidBackpackInv#of} 用到，
     * 而后者跟着女仆 AI 每 tick 跑好几遍——每次都去翻模组列表纯属浪费。</p>
     */
    private static volatile Boolean sbLoadedCache;
    private static volatile Boolean tlmLoadedCache;

    public static boolean sophisticatedBackpacksLoaded() {
        Boolean cached = sbLoadedCache;
        if (cached == null) {
            cached = ModList.get().isLoaded(SB_MOD_ID);
            sbLoadedCache = cached;
        }
        return cached;
    }

    public static boolean touhouLittleMaidLoaded() {
        Boolean cached = tlmLoadedCache;
        if (cached == null) {
            cached = ModList.get().isLoaded(TLM_MOD_ID);
            tlmLoadedCache = cached;
        }
        return cached;
    }
}
