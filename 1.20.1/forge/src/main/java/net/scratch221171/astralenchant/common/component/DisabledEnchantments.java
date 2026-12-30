package net.scratch221171.astralenchant.common.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

public record DisabledEnchantments(List<Entry> entries) {
    public static final DisabledEnchantments EMPTY = new DisabledEnchantments(List.of());

    public record Entry(ResourceKey<Enchantment> id, int level) {}

    public static DisabledEnchantments load(ListTag list) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            var tag = list.getCompound(i);
            var id = ResourceLocation.tryParse(tag.getString("id"));
            if (id == null || !tag.contains("level", Tag.TAG_ANY_NUMERIC)) continue;
            entries.add(new Entry(ResourceKey.create(Registries.ENCHANTMENT, id), tag.getInt("level")));
        }
        return entries.isEmpty() ? EMPTY : new DisabledEnchantments(List.copyOf(entries));
    }

    public ListTag save() {
        var list = new ListTag();
        for (var entry : entries) {
            var tag = new CompoundTag();
            tag.putString("id", entry.id().location().toString());
            tag.putInt("level", entry.level());
            list.add(tag);
        }
        return list;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public Optional<Entry> get(ResourceKey<Enchantment> key) {
        return entries.stream().filter(e -> e.id().equals(key)).findFirst();
    }

    public DisabledEnchantments with(ResourceKey<Enchantment> key, int level) {
        var existing = get(key);
        if (existing.isPresent() && existing.get().level() >= level) return this;
        List<Entry> list = new ArrayList<>(without(key).entries);
        list.add(new Entry(key, level));
        return new DisabledEnchantments(List.copyOf(list));
    }

    public DisabledEnchantments without(ResourceKey<Enchantment> key) {
        if (get(key).isEmpty()) return this;
        List<Entry> list = entries.stream().filter(e -> !e.id().equals(key)).toList();
        return new DisabledEnchantments(list);
    }
}
