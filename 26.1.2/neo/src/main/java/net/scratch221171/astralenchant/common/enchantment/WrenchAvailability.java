package net.scratch221171.astralenchant.common.enchantment;

import java.util.List;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.scratch221171.astralenchant.common.init.AETags;

/** レンチを追加するmodが無ければ整備は意味を持たないので、設定で無効にしたときと同じ扱いにする */
public final class WrenchAvailability {
    private static volatile boolean registered = true;
    private static volatile boolean present = true;

    private WrenchAvailability() {}

    /** この時点ではアイテムのタグはまだ反映されていないので、反映待ちのものを見る */
    public static void beforeEnchantmentsLoad(List<Registry.PendingTags<?>> pendingTags) {
        registered = pendingTags.stream()
                .map(tags -> tags.contents().get(AETags.Items.KNOWN_WRENCHES))
                .anyMatch(wrenches -> wrenches != null && !wrenches.isEmpty());
    }

    public static void onTagsUpdated() {
        // ItemStackを通すと整備の付いたツールまでレンチとして数えてしまうので、タグの中身を直接見る
        present = BuiltInRegistries.ITEM
                        .get(AETags.Items.KNOWN_WRENCHES)
                        .map(HolderSet::size)
                        .orElse(0)
                > 0;
    }

    /** ワールドを読み込んだときにレンチがあり、整備が登録されたか。/reloadでは変わらない */
    public static boolean isRegistered() {
        return registered;
    }

    public static boolean isPresent() {
        return present;
    }
}
