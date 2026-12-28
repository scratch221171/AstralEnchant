package net.scratch221171.astralenchant.datagen.tag;

import java.util.Comparator;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.jspecify.annotations.NonNull;

public class AEEnchantmentTagsProvider extends EnchantmentTagsProvider {
    public AEEnchantmentTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Constants.MODID, null);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        // エンチャントは設定や前提modによって読み込まれないことがある。
        // 必須エントリが1つでも欠けるとバニラの分も含めてタグ全体が消えるため、必ずaddOptionalを使う
        tag(EnchantmentTags.CURSE)
                .addOptional(AEEnchantments.CURSE_OF_IGNORANCE.location())
                .addOptional(AEEnchantments.CURSE_OF_ENCHANTMENT.location())
                .addOptional(AEEnchantments.CURSE_OF_INTANGIBILITY.location());
        tag(EnchantmentTags.ON_RANDOM_LOOT)
                .addOptional(AEEnchantments.CURSE_OF_IGNORANCE.location())
                .addOptional(AEEnchantments.CURSE_OF_ENCHANTMENT.location());
        AEEnchantments.getAll().stream()
                .sorted(Comparator.comparing(key -> key.location().getPath()))
                .forEach(enchantment -> tag(EnchantmentTags.TREASURE).addOptional(enchantment.location()));
    }
}
