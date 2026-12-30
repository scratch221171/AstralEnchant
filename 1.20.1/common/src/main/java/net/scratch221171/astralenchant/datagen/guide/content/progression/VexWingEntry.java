package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.guide.content.EnchantmentCategory;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookEntityPageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookTextPageModel;

public class VexWingEntry extends ItemEntry {

    public VexWingEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.VEX_WING;
    }

    @Override
    protected void generatePages() {
        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                The thin wing of a small, spiteful spirit. Perhaps because it never cared about walls or floors, it feels as though it could slip right through your fingers.
                """, """
                　*小さな悪霊の薄い羽。壁も床もお構いなしに飛び回っていたせいか、今にも指の間をすり抜けていきそうだ。*
                """));

        page("entity", () -> BookEntityPageModel.create()
                .withText(pageText(
                        """
                        Rarely dropped when defeating <t>{1}<t> with a weapon enchanted with <t>{0}<t>.
                        """,
                        """
                        <t>{0}<t>を付けた武器で<t>{1}<t>を倒すと稀にドロップします。
                        """,
                        entryLink(
                                CommonUtil.getLangKey(AEEnchantments.MYSTIC_REMNANTS),
                                EnchantmentCategory.CATEGORY_ID,
                                ID.MYSTIC_REMNANTS),
                        EntityType.VEX.getDescriptionId()))
                .withEntityId(
                        BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.VEX).toString()));

        page("familiar_recipe", () -> BookCraftingRecipePageModel.create()
                .withRecipeId1(ModUtils.loc(ID.FAMILIAR_SPAWN_EGG)));

        page("familiar", () -> BookEntityPageModel.create()
                .withText(pageText("""
                        Follows whoever summoned it, and attacks whatever hurts them or gets hurt by them.
                        """, """
                        呼び出した人に付いていき、その人を攻撃した相手や、その人が攻撃した相手に襲いかかります。
                        """))
                .withEntityId(ModUtils.loc(ID.FAMILIAR).toString()));

        page("familiar_notes", () -> BookTextPageModel.create()
                .withTitle("entity." + Constants.MODID + "." + ID.FAMILIAR)
                .withText(pageText("""
                        It can't teleport, so it vanishes if left too far behind.   \s
                        It can't exist on Peaceful, and iron golems still see it as a monster. It drops nothing.
                        """, """
                        　テレポートはできないので、離れすぎると消えてしまいます。   \s
                        　ピースフルでは存在できず、アイアンゴーレムには敵とみなされます。倒されても何も落としません。
                        """)));
    }
}
