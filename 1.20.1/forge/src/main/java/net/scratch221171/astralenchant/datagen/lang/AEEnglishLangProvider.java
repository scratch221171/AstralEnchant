package net.scratch221171.astralenchant.datagen.lang;

import net.minecraft.data.PackOutput;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.config.ConfigID;

public class AEEnglishLangProvider extends AELangProvider {

    public AEEnglishLangProvider(PackOutput output) {
        super(output, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("modmenu.descriptionTranslation.astralenchant", "In search of enchantments yet to be discovered...");
        addItem(AEItems.ENCHANTMENT_SHARD, "Enchantment Shard");
        addItemWithDesc(AEItems.ARCANE_QUARTZ, "Arcane Quartz", "Probably not quartz.");
        addItemWithDesc(AEItems.GROWN_ARCANE_QUARTZ, "Grown Arcane Quartz", "Not quartz, to be precise.");
        addItemWithDesc(AEItems.RESONANT_ARCANE_QUARTZ, "Resonant Arcane Quartz", "Definitely not quartz.");
        addItem(AEItems.ARCANE_QUARTZ_DUST, "Arcane Quartz Dust");
        addItem(AEItems.ARCANE_QUARTZ_TINY_DUST, "Arcane Quartz Tiny Dust");
        addItemWithDesc(AEItems.LAVAPROOF_ARCANE_QUARTZ, "Lavaproof Arcane Quartz", "Whoa! It's all sticky!");
        addItemWithDesc(AEItems.LUMINITE, "Luminite", "What a brilliant glow!");
        addItem(AEItems.ARCANIUM_INGOT, "Arcanium Ingot");
        addItem(AEItems.BUDDING_ARCANIUM_INGOT, "Budding Arcanium Ingot");
        addItem(AEItems.ENCHANTMENT_VESSEL, "Enchantment Vessel");
        addItem(AEItems.RESONANT_VESSEL, "Resonant Vessel");
        addItem(AEItems.ROTTEN_BONE, "Rotten Bone");
        addItemWithDesc(AEItems.ALLAY_WING, "Allay Wing", "How inhumane!");
        addItem(AEItems.VEX_WING, "Vex Wing");
        addItemWithDesc(AEItems.ENCHANTMENT_SEEDS, "Enchantment Seeds", "Resets the player's enchantment seed.");
        addItemWithDesc(
                AEItems.ENDER_HAND,
                "Ender Hand",
                "Teleports you to where you look at the cost of hunger. Sneak to pass through walls.");
        add("item." + Constants.MODID + ".ender_hand.too_hungry", "You're too hungry to go that far!");
        addItemWithDesc(
                AEItems.GLIMMERING_SEALING_WAX,
                "Glimmering Sealing Wax",
                "Craft together with any item to toggle its enchantment glint.");
        addItemWithDesc(AEItems.FAMILIAR_SPAWN_EGG, "Familiar Spawn Egg", "Just you wait, you wretched evokers!");
        add(AEEntityTypes.FAMILIAR.get(), "Familiar");

        addItem(AEItems.ARCANIUM_HELMET, "Arcanium Helmet");
        addItem(AEItems.ARCANIUM_CHESTPLATE, "Arcanium Chestplate");
        addItem(AEItems.ARCANIUM_LEGGINGS, "Arcanium Leggings");
        addItem(AEItems.ARCANIUM_BOOTS, "Arcanium Boots");
        addItem(AEItems.ARCANIUM_SWORD, "Arcanium Sword");
        addItem(AEItems.ARCANIUM_PICKAXE, "Arcanium Pickaxe");
        addItem(AEItems.ARCANIUM_AXE, "Arcanium Axe");
        addItem(AEItems.ARCANIUM_SHOVEL, "Arcanium Shovel");
        addItem(AEItems.ARCANIUM_HOE, "Arcanium Hoe");
        add(
                "armorMaterial." + Constants.MODID + ".arcanium.desc",
                "When the item breaks, its enchantments are dropped as enchanted books.");

        addBlock(AEBlocks.ARCANIUM_BLOCK, "Arcanium Block");
        addBlock(AEBlocks.ENCHANTERS_WORKBENCH, "Enchanter's Workbench");
        add("container." + Constants.MODID + ".enchanters_workbench", "Switch Enchantments");
        add("gui." + Constants.MODID + ".enchanters_workbench.locked_curse", "Curse enchantments can't be toggled!");
        add(
                "gui." + Constants.MODID + ".enchanters_workbench.locked_item",
                "This item's enchantments can't be changed!");
        add("gui." + Constants.MODID + ".enchanters_workbench.locked_conflict", "Conflicts with another enchantment!");
        add("container.enchanters_workbench.cost", "Switching Cost: %1$s");

        addEnchantmentWithDesc(AEEnchantments.NULLIFICATION, "Nullification", "Makes attacks deal true damage.");
        addEnchantmentWithDesc(AEEnchantments.LAST_STAND, "Last Stand", "Consumes experience points to avoid death.");
        addEnchantmentWithDesc(
                AEEnchantments.ESSENCE_OF_ENCHANTMENT,
                "Essence of Enchantment",
                "Increases stats based on the total level other than this one of your enchantments.");
        addEnchantmentWithDesc(AEEnchantments.RESILIENCE, "Resilience", "Reduces the cooldown of all items.");
        addEnchantmentWithDesc(
                AEEnchantments.FEATHER_TOUCH,
                "Feather Touch",
                "Allows you to harvest any block while preserving various data.");
        addEnchantmentWithDesc(
                AEEnchantments.ENDLESS_APPETITE,
                "Endless Appetite",
                "Increases the maximum FoodLevel and SaturationLevel.");
        addEnchantmentWithDesc(
                AEEnchantments.AFFINITY,
                "Affinity",
                "Ignores all restrictions and allows any enchantment to be applied.");
        addEnchantmentWithDesc(AEEnchantments.DEXTERITY, "Dexterity", "Prevents slowdown when using items.");
        addEnchantmentWithDesc(AEEnchantments.OVERLOAD, "Overload", "Increases the level of other enchantments.");
        addEnchantmentWithDesc(AEEnchantments.EXPANSE, "Expanse", "Increases the number of Curios slots.");
        addEnchantmentWithDesc(
                AEEnchantments.REACTIVE_ARMOR,
                "Reactive Armor",
                "Allows all damage to be mitigated by armor and enchantments.");
        addEnchantmentWithDesc(
                AEEnchantments.MYSTIC_REMNANTS, "Mystic Remnants", "Adds special drops to certain mobs.");
        addEnchantmentWithDesc(
                AEEnchantments.CURSE_OF_IGNORANCE, "Curse of Ignorance", "Replaces the tooltip with cursed text.");
        addEnchantmentWithDesc(
                AEEnchantments.CURSE_OF_ENCHANTMENT,
                "Curse of Enchantment",
                "Locks the item's enchantments, prevents them from being changed.");
        addEnchantmentWithDesc(AEEnchantments.DISTORTION, "Distortion", "Deflects missed attacks to nearby enemies.");
        addEnchantmentWithDesc(
                AEEnchantments.ALMIGHTY,
                "Almighty",
                "Increases the tool's mining level and makes it effective on all blocks.");
        addEnchantmentWithDesc(
                AEEnchantments.CURSE_OF_INTANGIBILITY,
                "Curse Of Intangibility",
                "Makes the player pass through blocks.");
        addEnchantmentWithDesc(
                AEEnchantments.OVER_MENDING, "Over Mending", "Converts experience orbs into extra durability.");
        addEnchantmentWithDesc(
                AEEnchantments.REPRISAL,
                "Reprisal",
                "Stores the attacks you take and returns them all at once to whatever you hit next.");
        addEnchantmentWithDesc(
                AEEnchantments.RENOWN,
                "Renown",
                "Keeps weaker mobs from attacking you, based on the number of advancements you have made.");
        addEnchantmentWithDesc(
                AEEnchantments.ENGINEERING, "Engineering", "Lets the tool also be used as other mods' wrenches.");
        addEnchantmentWithDesc(
                AEEnchantments.ELECTRIFICATION,
                "Electrification",
                "Stores energy and spends it to greatly boost performance.");

        addAttributeWithDesc(
                AEAttributes.COOLDOWN_DURATION,
                "Cooldown Duration",
                "Multiplier applied to item use cooldown duration");
        addAttributeWithDesc(
                AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER, "Food Level Cap", "Multiplier for the Food Level Cap");

        addAttributeWithDesc(AEAttributes.BLOCK_BREAK_SPEED, "Block Break Speed", "Multiplier applied to mining speed");
        addAttributeWithDesc(
                AEAttributes.SAFE_FALL_DISTANCE,
                "Safe Fall Distance",
                "Distance in blocks you can fall without taking damage");

        add("item.disabled_enchantments", "disabled enchantment(s): %s");
        add("item.extra_durability", "Extra Durability: ");
        add("item.stored_energy", "Energy: %s / %s FE");

        add("itemGroup." + Constants.MODID + ".main", "Astral Enchant");
        add("itemGroup." + Constants.MODID + ".enchantment", "Astral Enchant - Enchantment");

        addAdvancementWithDesc(ID.ROOT, "Astral Enchant", "You're an enchanter starting today!");
        addAdvancementWithDesc(
                ID.ENCHANTMENT_VESSEL,
                "A Curious Tome",
                "Obtain an Enchantment Vessel. Let's craft some magnificent enchantments!");
        addAdvancementWithDesc(
                ID.BUDDING_ARCANIUM_INGOT,
                "Growing Crystals",
                "Harvest a Budding Amethyst block and embed it into an Arcanium Ingot.");
        addAdvancementWithDesc(
                ID.RESONANT_VESSEL,
                "Mystical Grimoire",
                "Obtain a Resonant Vessel. Let's craft even greater enchantments!");
        addAdvancementWithDesc(
                ID.ENCHANTERS_WORKBENCH,
                "Just What I Needed!",
                "Craft an Enchanter's Workbench. Swap your enchantments at will!");
        addAdvancementWithDesc(ID.LUMINITE, "Pocket Sun", "Obtain Luminite. Brightness guaranteed!");
        addAdvancementWithDesc(
                ID.MYSTIC_REMNANTS, "A Little Something Extra", "Obtain a Mystic Remnants enchanted book.");
        addAdvancementWithDesc(ID.FEATHER_TOUCH, "Handle with Care", "Obtain a Feather Touch enchanted book.");
        addAdvancementWithDesc(ID.FAMILIAR, "If You Can't Beat Them", "Summon a Familiar.");
        addAdvancementWithDesc(
                ID.ESSENCE_OF_ENCHANTMENT, "It All Adds Up", "Obtain an Essence of Enchantment enchanted book.");
        addAdvancementWithDesc(
                ID.AFFINITY, "Do Not Mix?", "Obtain an Affinity enchanted book. No more talk of incompatibility!");
        addAdvancementWithDesc(ID.OVERLOAD, "Limits Are Decorative", "Obtain an Overload enchanted book.");
        addAdvancementWithDesc(ID.LAST_STAND, "Not Today", "Cheat death with Last Stand.");
        addAdvancementWithDesc(
                ID.BREAK_UNBREAKABLE,
                "Formerly Unbreakable",
                "Use Almighty to break a block that was never meant to break.");

        addConfig("enchantment_settings", "Enchantment Settings");
        addConfigWithDesc(
                ConfigID.EXTRA_TAG,
                "Applied Damage Tags",
                "Manages the tags applied to attacks. If any invalid values are present, the default values will be used.");
        addConfigWithDesc(
                ConfigID.IGNORE_BYPASSES_INVULNERABILITY_TAG,
                "Ignore Invulnerability-Piercing Damage",
                "If disabled, Last Stand will not activate against damage with the BYPASSES_INVULNERABILITY tag (such as /kill or the void).");
        addConfigWithDesc(
                ConfigID.BASE_COST,
                "Base Level Cost",
                "At level n, the consumed experience levels are calculated as: (Current Experience Levels) * (Cost Rate) / √n + (Base Cost) / n");
        addConfigWithDesc(
                ConfigID.COST_RATE,
                "Level Cost Rate",
                "At level n, the consumed experience levels are calculated as: (Current Experience Levels) * (Cost Rate) / √n + (Base Cost) / n");
        addConfigWithDesc(
                ConfigID.MAX_COST,
                "Maximum Cost",
                "Regardless of the two settings above, no more experience than this amount will be consumed.");
        addConfigWithDesc(
                ConfigID.RECOVER_HEALTH,
                "Health After Revival",
                "The player's health after being revived by the effect. If set to 0, the player will die again on the next tick.");
        addConfigWithDesc(
                ConfigID.INCLUDE_OVERLOAD_IN_TOTAL,
                "Include Overload in total",
                "Whether to include bonuses from overloading applied to other enchantments in the total level. Regardless of this setting, Overload levels are always applied to the level of Essence of Enchantment itself.");
        addConfigWithDesc(
                ConfigID.MULTIPLIER,
                "Modifier Bonus per Level (%)",
                "Example: If set to 1, the modifier is increased by +20% at a total level of 20.");
        addConfigWithDesc(
                ConfigID.MAX_TOTAL_LEVEL,
                "Maximum Total Level",
                "Caps the total enchantment level used to prevent unlimited stat scaling from stacking excessive enchantments.");
        addConfigWithDesc(
                ConfigID.CURIOS_COMPAT,
                "Curios Item Compatibility",
                "Bonuses also apply to modifiers on Curios items.");
        addConfigWithDesc(
                ConfigID.SAVE_BLOCK_ENTITY,
                "Preserve Block Entity",
                "Converts blocks into items while preserving their block entity data, such as the contents of a chest.");
        addConfigWithDesc(
                ConfigID.SAVE_BLOCK_STATE,
                "Preserve Block State",
                "Converts blocks into items while preserving their block state, such as orientation.");
        addConfigWithDesc(ConfigID.BLACKLIST, "Blacklist", "Exclude from overload targets.");
        addConfigWithDesc(
                ConfigID.STACKABLE,
                "Can be stacked",
                "When off, only the highest level in each type of slot takes effect. When on, you can increase the number of slots indefinitely by nesting them.");
        addConfigWithDesc(
                ConfigID.DISABLED_TAG,
                "Removed Damage Tags",
                "Manages the tags removed from attacks. If any invalid values are present, the default values will be used.");
        addConfigWithDesc(
                ConfigID.HIDE_NAME,
                "Hide Item Name",
                "Disabling this may improve compatibility with certain tooltip decoration mods.");
        addConfigWithDesc(
                ConfigID.ANGLE_PER_LEVEL,
                "Angle Per Level",
                "At level n, the allowable difference between the orientation toward an entity and the viewing angle is expressed by the following formula: n * (angle) * π / 180");
        addConfigWithDesc(
                ConfigID.EFFECTIVE_FOR_ALL_BLOCKS,
                "Effective for All Blocks",
                "Whether the mining speed bonus is applied to blocks that do not have a preferred tool, such as glass.");
        addConfigWithDesc(
                ConfigID.CAN_BREAK_UNBREAKABLE,
                "Break Unbreakable Blocks",
                "At level 4, allows breaking normally unbreakable blocks such as Bedrock. Behavior is not guaranteed when used by non-player entities.");
        addConfigWithDesc(
                ConfigID.UNBREAKABLE_BLOCK_HARDNESS,
                "Unbreakable Block Hardness",
                "The hardness value applied when mining unbreakable blocks, such as bedrock.");

        addConfigWithDesc(
                ConfigID.RETURNED_DAMAGE_RATIO,
                "Returned Damage Ratio",
                "The damage multiplier of a returned attack. Applies to the projectile's own damage, or to the damage you took for other attacks.");
        addConfigWithDesc(
                ConfigID.ATTACKS_PER_LEVEL,
                "Attacks per Level",
                "At level n, up to the n * (attacks) most recently taken attacks are stored.");
        addConfigWithDesc(
                ConfigID.HEALTH_DIVISOR,
                "Maximum Health Divisor",
                "At level n, mobs stop attacking you if their maximum health is at or below: n * (advancements)^2 / (divisor)");
        addConfigWithDesc(
                ConfigID.PERFORMANCE_MULTIPLIERS,
                "Performance Multipliers",
                "The multipliers for mining speed and attack damage, from level 1 upwards. Durability and energy are used up (multiplier)^2 times as fast.");
        addConfigWithDesc(
                ConfigID.MULTIPLIER_PER_EXTRA_LEVEL,
                "Multiplier per Extra Level",
                "How much the multiplier grows for each level beyond the list above.");
        addConfigWithDesc(
                ConfigID.ARMOR_DIVISOR,
                "Armor Divisor",
                "Damage is divided by: 1 + (sum of (multiplier - 1) over all worn armor) / (divisor)");
        addConfigWithDesc(
                ConfigID.ENERGY_PER_DURABILITY,
                "Energy per Durability (FE)",
                "Energy used per point of durability that would normally be lost: (this value) * (multiplier)^2");
        addConfigWithDesc(
                ConfigID.UNBREAKABLE_ENERGY_PER_DURABILITY,
                "Extra Energy for Unbreakable Items (FE)",
                "Added to the energy per durability for items that do not lose durability.");
        addConfigWithDesc(
                ConfigID.BASE_CAPACITY,
                "Base Capacity (FE)",
                "At level n, the capacity is: (Base Capacity) * (Capacity Growth)^(n - 1)");
        addConfigWithDesc(
                ConfigID.CAPACITY_GROWTH,
                "Capacity Growth",
                "At level n, the capacity is: (Base Capacity) * (Capacity Growth)^(n - 1)");
        addConfig("item_settings", "Item Settings");
        addConfig(ConfigID.ENDER_HAND, "Ender Hand");
        addConfigWithDesc(
                ConfigID.BLOCKS_PER_FOOD,
                "Blocks per Hunger",
                "How many blocks you can travel for 1 hunger. Fractions are rounded up.");
        addConfigWithDesc(
                ConfigID.COOLDOWN_TICKS,
                "Cooldown (ticks)",
                "The time before the item can be used again. 20 ticks is 1 second.");

        addConfigWithDesc("enchantment_toggling", "Enchantment Toggling", "REQUIRES A SERVER RESTART!");

        addConfig("recipe_toggling", "Recipe Toggling");
        addConfigWithDesc(
                ConfigID.VANILLA_ENCHANTED_BOOKS,
                "Vanilla Enchanted Books",
                "Turn off to disable every recipe for vanilla enchanted books. REQUIRES A SERVER RESTART!");

        addConfigWithDesc("food_level_display", "Food Level Display", "Compatible with appleskin!");
        addConfigWithDesc(
                ConfigID.DISPLAY_CONDITION,
                "Display Condition",
                "ALWAYS: Always display CONDITIONAL: Display when the food level cap multiplier is not 1 NEVER: Do not display");
        addConfigWithDesc(ConfigID.SHOW_CAP, "Display the Cap", "Ignored when percentage display is enabled!");
        addConfigWithDesc(
                ConfigID.PERCENTAGE_STYLE,
                "Percentage Display",
                "Displays the current value as a percentage of the current cap, with the cap set to 100%%, rather than displaying the actual value.");
    }
}
