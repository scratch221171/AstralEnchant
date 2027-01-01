package net.scratch221171.astralenchant.client.enchantment.handler;

import net.minecraft.util.Mth;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;

public class NullificationClientHandler {

    private static final int BRIGHT = 0xFF;
    private static final int DARK = 0x30;

    /** 白い文字が左から順に暗く沈み、また戻る */
    public static void fade(ItemTooltipEvent event) {
        float time = (System.currentTimeMillis() % 4000) / 4000f;
        EnchantmentNameColorizer.colorize(event, AEEnchantments.NULLIFICATION, (index, length) -> {
            float phase = time - 0.5f * index / length;
            float darkness = 0.5f - 0.5f * (float) Math.cos(phase * Math.PI * 2);
            darkness *= darkness; // 明るい時間を長めにして、読みやすくする
            return Math.round(Mth.lerp(darkness, BRIGHT, DARK)) * 0x010101;
        });
    }
}
