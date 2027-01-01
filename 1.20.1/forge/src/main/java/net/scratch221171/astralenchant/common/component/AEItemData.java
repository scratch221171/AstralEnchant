package net.scratch221171.astralenchant.common.component;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.Constants;
import org.jetbrains.annotations.Nullable;

/** 1.21以降のデータコンポーネントの代わり。同じアイテム同士がスタックできるように、空になったら丸ごと取り除く */
public final class AEItemData {
    public static final String ROOT = Constants.MODID;
    public static final String PROCESSING_PROGRESS = "processing_progress";
    public static final String DISABLED_ENCHANTMENTS = "disabled_enchantments";
    public static final String EXTRA_DURABILITY = "extra_durability";
    public static final String GLINT = "glint";
    public static final String STORED_ENERGY = "stored_energy";

    private AEItemData() {}

    public static float getProcessingProgress(ItemStack stack, float defaultValue) {
        var data = stack.getTagElement(ROOT);
        return data != null && data.contains(PROCESSING_PROGRESS, Tag.TAG_ANY_NUMERIC)
                ? data.getFloat(PROCESSING_PROGRESS)
                : defaultValue;
    }

    public static void setProcessingProgress(ItemStack stack, float progress) {
        stack.getOrCreateTagElement(ROOT).putFloat(PROCESSING_PROGRESS, progress);
    }

    public static CompoundTag processingProgressTag(float progress) {
        var data = new CompoundTag();
        data.putFloat(PROCESSING_PROGRESS, progress);
        var tag = new CompoundTag();
        tag.put(ROOT, data);
        return tag;
    }

    public static boolean hasExtraDurability(ItemStack stack) {
        var data = stack.getTagElement(ROOT);
        return data != null && data.contains(EXTRA_DURABILITY, Tag.TAG_ANY_NUMERIC);
    }

    public static int getExtraDurability(ItemStack stack) {
        var data = stack.getTagElement(ROOT);
        return data == null ? 0 : Math.max(0, data.getInt(EXTRA_DURABILITY));
    }

    public static void setExtraDurability(ItemStack stack, int value) {
        if (value > 0) {
            stack.getOrCreateTagElement(ROOT).putInt(EXTRA_DURABILITY, value);
        } else {
            remove(stack, EXTRA_DURABILITY);
        }
    }

    public static int getStoredEnergy(ItemStack stack) {
        var data = stack.getTagElement(ROOT);
        return data == null ? 0 : Math.max(0, data.getInt(STORED_ENERGY));
    }

    public static void setStoredEnergy(ItemStack stack, int value) {
        if (value > 0) {
            stack.getOrCreateTagElement(ROOT).putInt(STORED_ENERGY, value);
        } else {
            remove(stack, STORED_ENERGY);
        }
    }

    public static DisabledEnchantments getDisabledEnchantments(ItemStack stack) {
        var data = stack.getTagElement(ROOT);
        if (data == null || !data.contains(DISABLED_ENCHANTMENTS, Tag.TAG_LIST)) return DisabledEnchantments.EMPTY;
        return DisabledEnchantments.load(data.getList(DISABLED_ENCHANTMENTS, Tag.TAG_COMPOUND));
    }

    public static void setDisabledEnchantments(ItemStack stack, DisabledEnchantments disabled) {
        if (disabled.isEmpty()) {
            remove(stack, DISABLED_ENCHANTMENTS);
        } else {
            stack.getOrCreateTagElement(ROOT).put(DISABLED_ENCHANTMENTS, disabled.save());
        }
    }

    /** nullなら、輝きはアイテム本来のまま */
    public static @Nullable Boolean getGlint(ItemStack stack) {
        var data = stack.getTagElement(ROOT);
        return data != null && data.contains(GLINT, Tag.TAG_ANY_NUMERIC) ? data.getBoolean(GLINT) : null;
    }

    public static void setGlint(ItemStack stack, @Nullable Boolean hasGlint) {
        if (hasGlint != null) {
            stack.getOrCreateTagElement(ROOT).putBoolean(GLINT, hasGlint);
        } else {
            remove(stack, GLINT);
        }
    }

    private static void remove(ItemStack stack, String key) {
        var data = stack.getTagElement(ROOT);
        if (data == null) return;
        data.remove(key);
        if (data.isEmpty()) stack.removeTagKey(ROOT);
    }
}
