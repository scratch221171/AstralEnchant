package net.scratch221171.astralenchant.common.registry;

import com.klikli_dev.modonomicon.item.ModonomiconItem;
import com.klikli_dev.modonomicon.registry.DataComponentRegistry;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.item.AEItem;
import net.scratch221171.astralenchant.common.item.ArcaniumArmorItem;
import net.scratch221171.astralenchant.common.item.ArcaniumTools;
import net.scratch221171.astralenchant.common.item.EnchantmentSeedsItem;
import net.scratch221171.astralenchant.common.item.EnderHandItem;
import net.scratch221171.astralenchant.common.item.FamiliarSpawnEggItem;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import org.jspecify.annotations.Nullable;

public class AEItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(Constants.MODID);

    public static final DeferredItem<ModonomiconItem> ENCHANTERS_GUIDE =
            REGISTER.registerItem(ID.ENCHANTERS_GUIDE, ModonomiconItem::new, p -> p.stacksTo(1)
                    .component(DataComponentRegistry.BOOK_ID.get(), ModUtils.loc(ID.ENCHANTERS_GUIDE)));

    public static final DeferredItem<AEItem>
            ENCHANTMENT_SHARD =
                    registerAEItem(ID.ENCHANTMENT_SHARD, p -> p.rarity(Rarity.UNCOMMON)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)),
            ARCANE_QUARTZ = registerAEItem(ID.ARCANE_QUARTZ, Desc.defaultKey(), null),
            GROWN_ARCANE_QUARTZ = registerAEItem(ID.GROWN_ARCANE_QUARTZ, Desc.defaultKey(), null),
            RESONANT_ARCANE_QUARTZ =
                    registerAEItem(ID.RESONANT_ARCANE_QUARTZ, p -> p.rarity(Rarity.UNCOMMON), Desc.defaultKey(), null),
            ARCANE_QUARTZ_DUST = registerAEItem(ID.ARCANE_QUARTZ_DUST),
            ARCANE_QUARTZ_TINY_DUST = registerAEItem(ID.ARCANE_QUARTZ_TINY_DUST),
            LAVAPROOF_ARCANE_QUARTZ =
                    registerAEItem(ID.LAVAPROOF_ARCANE_QUARTZ, Item.Properties::fireResistant, Desc.defaultKey(), null),
            LUMINITE = registerAEItem(ID.LUMINITE, Item.Properties::fireResistant, Desc.defaultKey(), null),
            ARCANIUM_INGOT = registerAEItem(ID.ARCANIUM_INGOT),
            BUDDING_ARCANIUM_INGOT = registerAEItem(ID.BUDDING_ARCANIUM_INGOT),
            ENCHANTMENT_VESSEL =
                    registerAEItem(ID.ENCHANTMENT_VESSEL, p -> p.stacksTo(1).rarity(Rarity.UNCOMMON)),
            RESONANT_VESSEL =
                    registerAEItem(ID.RESONANT_VESSEL, p -> p.stacksTo(1).rarity(Rarity.RARE)),
            ROTTEN_BONE = registerAEItem(ID.ROTTEN_BONE, p -> p.rarity(Rarity.UNCOMMON)),
            ALLAY_WING = registerAEItem(ID.ALLAY_WING, p -> p.rarity(Rarity.UNCOMMON), Desc.defaultKey(), null),
            VEX_WING = registerAEItem(ID.VEX_WING, p -> p.rarity(Rarity.UNCOMMON));

    public static final DeferredItem<EnchantmentSeedsItem> ENCHANTMENT_SEEDS = registerAEItem(
            ID.ENCHANTMENT_SEEDS,
            p -> p.food(
                    new FoodProperties.Builder()
                            .nutrition(1)
                            .saturationModifier(0.1F)
                            .alwaysEdible()
                            .build(),
                    Consumables.defaultFood().consumeSeconds(0.8F).build()),
            Desc.defaultKey(),
            Style.EMPTY.withColor(ChatFormatting.GRAY),
            EnchantmentSeedsItem::new);

    public static final DeferredItem<EnderHandItem> ENDER_HAND = registerAEItem(
            ID.ENDER_HAND,
            p -> p.rarity(Rarity.UNCOMMON),
            Desc.defaultKey(),
            Style.EMPTY.withColor(ChatFormatting.GRAY),
            EnderHandItem::new);

    public static final DeferredItem<AEItem> GLIMMERING_SEALING_WAX = registerAEItem(
            ID.GLIMMERING_SEALING_WAX,
            p -> p.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true),
            Desc.defaultKey(),
            Style.EMPTY.withColor(ChatFormatting.GRAY));

    public static final DeferredItem<FamiliarSpawnEggItem> FAMILIAR_SPAWN_EGG = registerAEItem(
            ID.FAMILIAR_SPAWN_EGG, UnaryOperator.identity(), Desc.defaultKey(), null, FamiliarSpawnEggItem::new);

    public static final DeferredItem<? extends Item>
            ARCANIUM_SWORD = REGISTER.registerItem(ID.ARCANIUM_SWORD, ArcaniumTools.Sword::new),
            ARCANIUM_PICKAXE = REGISTER.registerItem(ID.ARCANIUM_PICKAXE, ArcaniumTools.Pickaxe::new),
            ARCANIUM_AXE = REGISTER.registerItem(ID.ARCANIUM_AXE, ArcaniumTools.Axe::new),
            ARCANIUM_SHOVEL = REGISTER.registerItem(ID.ARCANIUM_SHOVEL, ArcaniumTools.Shovel::new),
            ARCANIUM_HOE = REGISTER.registerItem(ID.ARCANIUM_HOE, ArcaniumTools.Hoe::new);
    public static final DeferredItem<ArcaniumArmorItem>
            ARCANIUM_HELMET = registerArcaniumArmor(ID.ARCANIUM_HELMET, ArmorType.HELMET),
            ARCANIUM_CHESTPLATE = registerArcaniumArmor(ID.ARCANIUM_CHESTPLATE, ArmorType.CHESTPLATE),
            ARCANIUM_LEGGINGS = registerArcaniumArmor(ID.ARCANIUM_LEGGINGS, ArmorType.LEGGINGS),
            ARCANIUM_BOOTS = registerArcaniumArmor(ID.ARCANIUM_BOOTS, ArmorType.BOOTS);

    private static DeferredItem<AEItem> registerAEItem(String name) {
        return registerAEItem(name, UnaryOperator.identity());
    }

    private static DeferredItem<AEItem> registerAEItem(String name, Desc key, @Nullable Style style) {
        return registerAEItem(name, UnaryOperator.identity(), key, style);
    }

    private static DeferredItem<AEItem> registerAEItem(String name, UnaryOperator<Item.Properties> properties) {
        return registerAEItem(name, properties, Desc.none(), null);
    }

    private static DeferredItem<AEItem> registerAEItem(
            String name, UnaryOperator<Item.Properties> properties, Desc desc, @Nullable Style style) {
        return registerAEItem(name, properties, desc, style, AEItem::new);
    }

    private static <T extends AEItem> DeferredItem<T> registerAEItem(
            String name,
            UnaryOperator<Item.Properties> properties,
            Desc desc,
            @Nullable Style style,
            AEItemFactory<T> factory) {
        return switch (desc.mode) {
            case NONE -> REGISTER.registerItem(name, p -> factory.create(p, null, null), properties);
            case DEFAULT ->
                REGISTER.registerItem(
                        name, p -> factory.create(p, CommonUtil.getAEItemLangKey(name) + ".desc", style), properties);
        };
    }

    private static DeferredItem<ArcaniumArmorItem> registerArcaniumArmor(String name, ArmorType type) {
        return REGISTER.registerItem(
                name,
                p -> new ArcaniumArmorItem(
                        p, "armorMaterial.astralenchant.arcanium.desc", Style.EMPTY.withColor(ChatFormatting.GRAY)),
                p -> ArcaniumArmorItem.applyArmor(p, type));
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }

    private record Desc(Mode mode) {
        enum Mode {
            DEFAULT,
            NONE
        }

        static Desc defaultKey() {
            return new Desc(Mode.DEFAULT);
        }

        static Desc none() {
            return new Desc(Mode.NONE);
        }
    }

    @FunctionalInterface
    public interface AEItemFactory<T extends AEItem> {
        T create(Item.Properties properties, @Nullable String descKey, @Nullable Style style);
    }
}
