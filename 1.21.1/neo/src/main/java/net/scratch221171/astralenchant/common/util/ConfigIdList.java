package net.scratch221171.astralenchant.common.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.mdk.config.ConfigEntry;

/**
 * IDを並べた設定項目を、実際に使う形(TagKeyなど)へ変換した結果を使い回す。
 * 設定の中身が変わったときだけ変換し直すので、ゲーム中の設定変更もそのまま反映される。
 */
public final class ConfigIdList<T> {
    private final String name;
    private final ConfigEntry.ListEntry<String> entry;
    private final Function<ResourceLocation, T> factory;

    // クライアントスレッドとサーバースレッドの両方から読まれる
    private volatile Parsed<T> parsed;

    public ConfigIdList(String name, ConfigEntry.ListEntry<String> entry, Function<ResourceLocation, T> factory) {
        this.name = name;
        this.entry = entry;
        this.factory = factory;
    }

    public List<T> get() {
        List<String> source = entry.get();
        var current = parsed;
        if (current == null || !current.source().equals(source)) {
            current = new Parsed<>(source, parse(source));
            parsed = current;
        }
        return current.values();
    }

    private List<T> parse(List<String> source) {
        try {
            return convert(source);
        } catch (Exception e) {
            Constants.LOGGER.error("Error while loading {}!", name, e);
            Constants.LOGGER.error("using default value instead...");
            return convert(entry.defaultValue());
        }
    }

    private List<T> convert(List<String> source) {
        List<T> values = new ArrayList<>();
        for (String id : source) {
            var location = ResourceLocation.tryParse(id);
            if (location != null) values.add(factory.apply(location));
        }
        return List.copyOf(values);
    }

    private record Parsed<T>(List<String> source, List<T> values) {}
}
