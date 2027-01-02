package net.scratch221171.astralenchant.common.registry;

import com.klikli_dev.modonomicon.item.ModonomiconCustomItemBase;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.item.AEArmorItem;
import net.scratch221171.astralenchant.common.item.AEItem;
import net.scratch221171.astralenchant.common.item.ArcaniumArmorItem;
import net.scratch221171.astralenchant.common.item.ArcaniumTools;
import net.scratch221171.astralenchant.common.item.EnchantmentSeedsItem;
import net.scratch221171.astralenchant.common.item.EnderHandItem;
import net.scratch221171.astralenchant.common.item.FamiliarSpawnEggItem;
import net.scratch221171.astralenchant.common.item.IEnchantmentKeeper;
import net.scratch221171.astralenchant.common.item.LavaproofArcaneQuartzItem;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AEItems {
    public static final DeferredRegister<Item> REGISTER =
            DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MODID);

    private static final Style GRAY = Style.EMPTY.withColor(ChatFormatting.GRAY);

    public static final RegistryObject<Item> ENCHANTERS_GUIDE = REGISTER.register(
            ID.ENCHANTERS_GUIDE,
            () -> new ModonomiconCustomItemBase(ModUtils.loc(ID.ENCHANTERS_GUIDE), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<AEItem>
            ENCHANTMENT_SHARD =
                    REGISTER.register(
                            ID.ENCHANTMENT_SHARD,
                            () -> new AEItem(new Item.Properties().rarity(Rarity.UNCOMMON), null, null) {
                                @Override
                                public boolean isFoil(@NotNull ItemStack stack) {
                                    return true;
                                }
                            }),
            ARCANE_QUARTZ = registerDescribed(ID.ARCANE_QUARTZ, Item.Properties::new, AEItem::new),
            GROWN_ARCANE_QUARTZ = registerDescribed(ID.GROWN_ARCANE_QUARTZ, Item.Properties::new, AEItem::new),
            RESONANT_ARCANE_QUARTZ =
                    registerDescribed(
                            ID.RESONANT_ARCANE_QUARTZ,
                            () -> new Item.Properties().rarity(Rarity.UNCOMMON),
                            AEItem::new),
            ARCANE_QUARTZ_DUST = registerAEItem(ID.ARCANE_QUARTZ_DUST, Item.Properties::new),
            ARCANE_QUARTZ_TINY_DUST = registerAEItem(ID.ARCANE_QUARTZ_TINY_DUST, Item.Properties::new),
            LAVAPROOF_ARCANE_QUARTZ =
                    registerDescribed(
                            ID.LAVAPROOF_ARCANE_QUARTZ,
                            () -> new Item.Properties().fireResistant(),
                            LavaproofArcaneQuartzItem::new),
            LUMINITE = registerDescribed(ID.LUMINITE, () -> new Item.Properties().fireResistant(), AEItem::new),
            ARCANIUM_INGOT = registerAEItem(ID.ARCANIUM_INGOT, Item.Properties::new),
            BUDDING_ARCANIUM_INGOT = registerAEItem(ID.BUDDING_ARCANIUM_INGOT, Item.Properties::new),
            ENCHANTMENT_VESSEL =
                    registerAEItem(
                            ID.ENCHANTMENT_VESSEL,
                            () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)),
            RESONANT_VESSEL =
                    registerAEItem(
                            ID.RESONANT_VESSEL,
                            () -> new Item.Properties().stacksTo(1).rarity(Rarity.RARE)),
            ROTTEN_BONE = registerAEItem(ID.ROTTEN_BONE, () -> new Item.Properties().rarity(Rarity.UNCOMMON)),
            ALLAY_WING =
                    registerDescribed(ID.ALLAY_WING, () -> new Item.Properties().rarity(Rarity.UNCOMMON), AEItem::new),
            VEX_WING = registerAEItem(ID.VEX_WING, () -> new Item.Properties().rarity(Rarity.UNCOMMON));

    public static final RegistryObject<EnchantmentSeedsItem> ENCHANTMENT_SEEDS = REGISTER.register(
            ID.ENCHANTMENT_SEEDS,
            () -> new EnchantmentSeedsItem(
                    new Item.Properties()
                            .food(new FoodProperties.Builder()
                                    .nutrition(1)
                                    .saturationMod(0.1F)
                                    .alwaysEat()
                                    .fast()
                                    .build()),
                    descKey(ID.ENCHANTMENT_SEEDS),
                    GRAY));

    public static final RegistryObject<EnderHandItem> ENDER_HAND = REGISTER.register(
            ID.ENDER_HAND,
            () -> new EnderHandItem(new Item.Properties().rarity(Rarity.UNCOMMON), descKey(ID.ENDER_HAND), GRAY));

    public static final RegistryObject<AEItem> GLIMMERING_SEALING_WAX = REGISTER.register(
            ID.GLIMMERING_SEALING_WAX,
            () -> new AEItem(new Item.Properties(), descKey(ID.GLIMMERING_SEALING_WAX), GRAY) {
                @Override
                public boolean isFoil(@NotNull ItemStack stack) {
                    return true;
                }
            });

    public static final RegistryObject<FamiliarSpawnEggItem> FAMILIAR_SPAWN_EGG = REGISTER.register(
            ID.FAMILIAR_SPAWN_EGG,
            () -> new FamiliarSpawnEggItem(new Item.Properties(), descKey(ID.FAMILIAR_SPAWN_EGG), null));

    public static final RegistryObject<? extends Item>
            ARCANIUM_SWORD = REGISTER.register(ID.ARCANIUM_SWORD, () -> new ArcaniumTools.Sword(new Item.Properties())),
            ARCANIUM_PICKAXE =
                    REGISTER.register(ID.ARCANIUM_PICKAXE, () -> new ArcaniumTools.Pickaxe(new Item.Properties())),
            ARCANIUM_AXE = REGISTER.register(ID.ARCANIUM_AXE, () -> new ArcaniumTools.Axe(new Item.Properties())),
            ARCANIUM_SHOVEL =
                    REGISTER.register(ID.ARCANIUM_SHOVEL, () -> new ArcaniumTools.Shovel(new Item.Properties())),
            ARCANIUM_HOE = REGISTER.register(ID.ARCANIUM_HOE, () -> new ArcaniumTools.Hoe(new Item.Properties()));
    public static final RegistryObject<AEArmorItem>
            ARCANIUM_HELMET = registerArcaniumArmor(ID.ARCANIUM_HELMET, ArmorItem.Type.HELMET),
            ARCANIUM_CHESTPLATE = registerArcaniumArmor(ID.ARCANIUM_CHESTPLATE, ArmorItem.Type.CHESTPLATE),
            ARCANIUM_LEGGINGS = registerArcaniumArmor(ID.ARCANIUM_LEGGINGS, ArmorItem.Type.LEGGINGS),
            ARCANIUM_BOOTS = registerArcaniumArmor(ID.ARCANIUM_BOOTS, ArmorItem.Type.BOOTS);

    private static String descKey(String name) {
        return CommonUtil.getAEItemLangKey(name) + ".desc";
    }

    private static RegistryObject<AEItem> registerAEItem(String name, Supplier<Item.Properties> properties) {
        return REGISTER.register(name, () -> new AEItem(properties.get(), null, null));
    }

    private static RegistryObject<AEItem> registerDescribed(
            String name, Supplier<Item.Properties> properties, AEItemFactory factory) {
        return REGISTER.register(name, () -> factory.create(properties.get(), descKey(name), null));
    }

    private static RegistryObject<AEArmorItem> registerArcaniumArmor(String name, ArmorItem.Type type) {
        return REGISTER.register(
                name,
                () -> new ArcaniumArmorItem(
                        AEArmorMaterials.ARCANIUM, type, new Item.Properties(), IEnchantmentKeeper.DESC_KEY, GRAY));
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }

    @FunctionalInterface
    public interface AEItemFactory {
        AEItem create(Item.Properties properties, @Nullable String descKey, @Nullable Style style);
    }
}
