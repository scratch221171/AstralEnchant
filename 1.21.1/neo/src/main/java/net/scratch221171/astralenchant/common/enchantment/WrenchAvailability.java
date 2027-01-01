package net.scratch221171.astralenchant.common.enchantment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.scratch221171.astralenchant.common.init.AETags;

/** レンチを追加するmodが無ければ整備は意味を持たないので、設定で無効にしたときと同じ扱いにする */
public final class WrenchAvailability {
    private static volatile boolean registered = true;
    private static volatile boolean present = true;

    private WrenchAvailability() {}

    /** エンチャントはアイテムのタグより先に読み込まれるので、必要なタグだけを先に読む */
    public static void beforeEnchantmentsLoad(ResourceManager resources) {
        TagLoader<Item> loader =
                new TagLoader<>(BuiltInRegistries.ITEM::getOptional, Registries.tagsDirPath(Registries.ITEM));
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> needed = new HashMap<>();
        ResourceLocation wrenches = AETags.Items.KNOWN_WRENCHES.location();
        collect(wrenches, loader.load(resources), needed);
        registered = !loader.build(needed).getOrDefault(wrenches, List.of()).isEmpty();
    }

    private static void collect(
            ResourceLocation tag,
            Map<ResourceLocation, List<TagLoader.EntryWithSource>> all,
            Map<ResourceLocation, List<TagLoader.EntryWithSource>> needed) {
        List<TagLoader.EntryWithSource> entries = all.get(tag);
        if (entries == null || needed.putIfAbsent(tag, entries) != null) return;
        for (TagLoader.EntryWithSource entry : entries) {
            if (entry.entry().isTag()) collect(entry.entry().getId(), all, needed);
        }
    }

    public static void onTagsUpdated(TagsUpdatedEvent event) {
        // ItemStackを通すと整備の付いたツールまでレンチとして数えてしまうので、タグの中身を直接見る
        present = BuiltInRegistries.ITEM
                        .getTag(AETags.Items.KNOWN_WRENCHES)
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
