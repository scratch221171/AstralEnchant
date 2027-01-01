package net.scratch221171.astralenchant.common.enchantment;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.scratch221171.astralenchant.common.init.AETags;

/** レンチを追加するmodが無ければ整備は意味を持たないので、設定で無効にしたときと同じ扱いにする */
public final class WrenchAvailability {
    /** タグはアイテムの登録より後に読み込まれる */
    private static volatile boolean present = true;

    private WrenchAvailability() {}

    public static void onTagsUpdated(TagsUpdatedEvent event) {
        // ItemStackを通すと整備の付いたツールまでレンチとして数えてしまうので、タグの中身を直接見る
        present = BuiltInRegistries.ITEM
                        .getTag(AETags.Items.KNOWN_WRENCHES)
                        .map(HolderSet::size)
                        .orElse(0)
                > 0;
    }

    public static boolean isPresent() {
        return present;
    }
}
