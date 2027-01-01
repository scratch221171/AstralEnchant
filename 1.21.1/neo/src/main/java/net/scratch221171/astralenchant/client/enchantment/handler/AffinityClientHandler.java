package net.scratch221171.astralenchant.client.enchantment.handler;

import net.minecraft.util.Mth;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;

public class AffinityClientHandler {

    /** ルミナイトのテクスチャの色 */
    private static final int[] LUMINITE_COLORS = {0xFFFAD6, 0xFFE75C, 0xF8A030, 0xEB8A8E, 0xEB33BA, 0xFF00B3};

    /** 溶け合ったときの色の位置。黄色にあたる */
    private static final float FUSED = 0.2f;

    /** 左右に分かれたルミナイトの色が、溶け合って1色になり、また分かれる */
    public static void fuse(ItemTooltipEvent event) {
        float time = (System.currentTimeMillis() % 3000) / 3000f;
        float pulse = 0.5f - 0.5f * (float) Math.cos(time * Math.PI * 2);
        float fusion = pulse * pulse; // 分かれている時間を長めにする
        EnchantmentNameColorizer.colorize(event, AEEnchantments.AFFINITY, (index, length) -> {
            float position = length > 1 ? (float) index / (length - 1) : FUSED;
            return luminiteColor(Mth.lerp(fusion, position, FUSED));
        });
    }

    private static int luminiteColor(float position) {
        float scaled = position * (LUMINITE_COLORS.length - 1);
        int index = Mth.clamp((int) scaled, 0, LUMINITE_COLORS.length - 2);
        float delta = scaled - index;
        int from = LUMINITE_COLORS[index];
        int to = LUMINITE_COLORS[index + 1];
        return channel(delta, from, to, 16) | channel(delta, from, to, 8) | channel(delta, from, to, 0);
    }

    private static int channel(float delta, int from, int to, int shift) {
        return Math.round(Mth.lerp(delta, from >> shift & 0xFF, to >> shift & 0xFF)) << shift;
    }
}
