package net.scratch221171.astralenchant.datagen.lang;

import com.klikli_dev.modonomicon.api.datagen.ModonomiconLanguageProvider;
import net.minecraft.data.PackOutput;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.config.ConfigID;

public class AEJapaneseLangProvider extends AELangProvider implements ModonomiconLanguageProvider {

    public AEJapaneseLangProvider(PackOutput output) {
        super(output, "ja_jp");
    }

    @Override
    protected void addTranslations() {
        add("modmenu.descriptionTranslation.astralenchant", "まだ見ぬエンチャントを求めて...");

        addItem(AEItems.ENCHANTMENT_SHARD, "エンチャントの欠片");
        addItemWithDesc(AEItems.ARCANE_QUARTZ, "アーケインクォーツ", "おそらくクォーツではない");
        addItemWithDesc(AEItems.GROWN_ARCANE_QUARTZ, "成長したアーケインクォーツ", "正確に言えばクォーツではない");
        addItemWithDesc(AEItems.RESONANT_ARCANE_QUARTZ, "残響のアーケインクォーツ", "確実にクォーツではない");
        addItem(AEItems.ARCANE_QUARTZ_DUST, "アーケインクォーツダスト");
        addItem(AEItems.ARCANE_QUARTZ_TINY_DUST, "小さいアーケインクォーツダスト");
        addItemWithDesc(AEItems.LAVAPROOF_ARCANE_QUARTZ, "耐熱処理済みアーケインクォーツ", "うわぁ！ベトベトだぁ！");
        addItemWithDesc(AEItems.LUMINITE, "ルミナイト", "なんという輝き！");
        addItem(AEItems.ARCANIUM_INGOT, "アルカニウムインゴット");
        addItem(AEItems.BUDDING_ARCANIUM_INGOT, "芽生えたアルカニウムインゴット");
        addItem(AEItems.ENCHANTMENT_VESSEL, "エンチャントの依代");
        addItem(AEItems.RESONANT_VESSEL, "残響の依代");
        addItem(AEItems.ROTTEN_BONE, "朽ちた骨");
        addItemWithDesc(AEItems.ALLAY_WING, "アレイの羽", "なんと非人道的な！");
        addItem(AEItems.VEX_WING, "ヴェックスの羽");
        addItemWithDesc(AEItems.ENCHANTMENT_SEEDS, "エンチャントの種", "プレイヤーのエンチャントシードをリセットします。");
        addItemWithDesc(AEItems.ENDER_HAND, "エンダーハンド", "満腹度を消費して、見ている場所へ瞬間移動します。しゃがむと壁の向こうへ抜けます。");
        add("item." + Constants.MODID + ".ender_hand.too_hungry", "満腹度が足りません！");
        addItemWithDesc(AEItems.GLIMMERING_SEALING_WAX, "きらめく封蝋", "作業台でアイテムと合成すると、エンチャントの輝きを付けたり消したりできます。");
        addItemWithDesc(AEItems.FAMILIAR_SPAWN_EGG, "使い魔のスポーンエッグ", "今に痛い目に遭わせてやるからな、エヴォーカーどもめ");
        add(AEEntityTypes.FAMILIAR.get(), "使い魔");

        addItem(AEItems.ARCANIUM_HELMET, "アルカニウムのヘルメット");
        addItem(AEItems.ARCANIUM_CHESTPLATE, "アルカニウムのチェストプレート");
        addItem(AEItems.ARCANIUM_LEGGINGS, "アルカニウムのレギンス");
        addItem(AEItems.ARCANIUM_BOOTS, "アルカニウムのブーツ");
        addItem(AEItems.ARCANIUM_SWORD, "アルカニウムの剣");
        addItem(AEItems.ARCANIUM_PICKAXE, "アルカニウムのツルハシ");
        addItem(AEItems.ARCANIUM_AXE, "アルカニウムの斧");
        addItem(AEItems.ARCANIUM_SHOVEL, "アルカニウムのシャベル");
        addItem(AEItems.ARCANIUM_HOE, "アルカニウムのクワ");
        add("armorMaterial." + Constants.MODID + ".arcanium.desc", "アイテムが壊れると、付いていたエンチャントが本としてドロップします。");

        addBlock(AEBlocks.ARCANIUM_BLOCK, "アルカニウムブロック");
        addBlock(AEBlocks.ENCHANTERS_WORKBENCH, "エンチャンターのワークベンチ");
        add("container." + Constants.MODID + ".enchanters_workbench", "エンチャントの切り替え");
        add("gui." + Constants.MODID + ".enchanters_workbench.locked_curse", "呪いエンチャントは切り替えられません！");
        add("gui." + Constants.MODID + ".enchanters_workbench.locked_item", "このアイテムのエンチャントは変更できません！");
        add("gui." + Constants.MODID + ".enchanters_workbench.locked_conflict", "他のエンチャントと競合しています！");
        add("container.enchanters_workbench.cost", "エンチャント変更コスト：%1$s");

        addEnchantmentWithDesc(AEEnchantments.NULLIFICATION, "帰無", "攻撃が真のダメージを与えるようにします。");
        addEnchantmentWithDesc(AEEnchantments.LAST_STAND, "ラストスタンド", "経験値を消費して死を回避します。");
        addEnchantmentWithDesc(
                AEEnchantments.ESSENCE_OF_ENCHANTMENT, "エンチャントの極意", "自身を除くエンチャントの合計レベルに応じてステータスを上昇させます。");
        addEnchantmentWithDesc(AEEnchantments.RESILIENCE, "復調", "アイテムの使用クールダウンを短縮します。");
        addEnchantmentWithDesc(AEEnchantments.FEATHER_TOUCH, "フェザータッチ", "様々なデータを保存しながら、あらゆるブロックを採取できるようにします。");
        addEnchantmentWithDesc(AEEnchantments.AFFINITY, "親和", "すべての制限を無視して、あらゆるエンチャントを付与できるようにします。");
        addEnchantmentWithDesc(AEEnchantments.ENDLESS_APPETITE, "果てしない食欲", "満腹度および隠し満腹度の上限を引き上げます。");
        addEnchantmentWithDesc(AEEnchantments.DEXTERITY, "器用", "アイテム使用による速度低下を防ぎます。");
        addEnchantmentWithDesc(AEEnchantments.OVERLOAD, "オーバーロード", "他のエンチャントのレベルを増加させます。");
        addEnchantmentWithDesc(AEEnchantments.EXPANSE, "拡張", "キュリオスロットの数を増加させます。");
        addEnchantmentWithDesc(AEEnchantments.REACTIVE_ARMOR, "反応装甲", "全てのダメージが防具およびエンチャントで軽減できるようにします。");
        addEnchantmentWithDesc(AEEnchantments.MYSTIC_REMNANTS, "神秘の残滓", "一部のモブに特殊ドロップを追加します。");
        addEnchantmentWithDesc(AEEnchantments.CURSE_OF_IGNORANCE, "無知の呪い", "ツールチップを呪われた文字に置き換えます。");
        addEnchantmentWithDesc(AEEnchantments.CURSE_OF_ENCHANTMENT, "エンチャントの呪い", "アイテムのエンチャントを変更できなくします。");
        addEnchantmentWithDesc(AEEnchantments.DISTORTION, "歪曲", "外れた攻撃の判定を近くの敵へ歪めます。");
        addEnchantmentWithDesc(AEEnchantments.ALMIGHTY, "オールマイティ", "ツールの採掘レベルを増加させ、全てのブロックに対して適正にします。");
        addEnchantmentWithDesc(AEEnchantments.CURSE_OF_INTANGIBILITY, "無実体の呪い", "ブロックを貫通します。");
        addEnchantmentWithDesc(AEEnchantments.OVER_MENDING, "過修繕", "経験値オーブを追加の耐久値に変換します。");
        addEnchantmentWithDesc(AEEnchantments.REPRISAL, "擬写", "受けた攻撃をためて、次に攻撃を当てた相手にまとめてそっくり返します。");
        addEnchantmentWithDesc(AEEnchantments.RENOWN, "威名", "達成した進捗の数に応じて、弱いモブが襲ってこなくなります。");
        addEnchantmentWithDesc(AEEnchantments.ENGINEERING, "整備", "他のmodのレンチとしても使えるようにします。");
        addEnchantmentWithDesc(AEEnchantments.ELECTRIFICATION, "通電", "電力をためておき、それを使って性能を大きく引き上げます。");

        addAttributeWithDesc(AEAttributes.COOLDOWN_DURATION, "クールダウン時間", "アイテム使用のクールダウン時間の倍率");
        addAttributeWithDesc(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER, "満腹度上限", "満腹度の上限の倍率");

        add("item.disabled_enchantments", "無効化されたエンチャント: %s個");
        add("item.extra_durability", "追加の耐久値: ");
        add("item.stored_energy", "電力: %s / %s FE");

        add("itemGroup." + Constants.MODID + ".main", "Astral Enchant");
        add("itemGroup." + Constants.MODID + ".enchantment", "Astral Enchant - エンチャント");

        addAdvancementWithDesc(ID.ROOT, "Astral Enchant", "あなたも今日からエンチャンター！");
        addAdvancementWithDesc(ID.ENCHANTMENT_VESSEL, "奇妙な魔導書", "エンチャントの依代を手に入れる。素晴らしいエンチャントを作ろう！");
        addAdvancementWithDesc(ID.BUDDING_ARCANIUM_INGOT, "成長する結晶", "芽生えたアメジストブロックを回収し、アルカニウムインゴットに埋め込む。");
        addAdvancementWithDesc(ID.RESONANT_VESSEL, "神秘的な魔導書", "残響の依代を手に入れる。より素晴らしいエンチャントを作ろう！");
        addAdvancementWithDesc(ID.ENCHANTERS_WORKBENCH, "こいつを待ってたぜ", "エンチャンターのワークベンチを作る。自由に切り替えよう！");
        addAdvancementWithDesc(ID.LUMINITE, "小さな太陽", "ルミナイトを手に入れる。まぶしさは保証付き！");
        addAdvancementWithDesc(ID.MYSTIC_REMNANTS, "おまけつき", "神秘の残滓のエンチャント本を手に入れる。");
        addAdvancementWithDesc(ID.FEATHER_TOUCH, "取扱注意", "フェザータッチのエンチャント本を手に入れる。");
        addAdvancementWithDesc(ID.FAMILIAR, "昨日の敵は今日の使い魔", "使い魔を召喚する。");
        addAdvancementWithDesc(ID.ESSENCE_OF_ENCHANTMENT, "塵も積もれば", "エンチャントの極意のエンチャント本を手に入れる。");
        addAdvancementWithDesc(ID.AFFINITY, "混ぜるな危険？", "親和のエンチャント本を手に入れる。相性の話はもうおしまい！");
        addAdvancementWithDesc(ID.OVERLOAD, "限界は飾り", "オーバーロードのエンチャント本を手に入れる。");
        addAdvancementWithDesc(ID.LAST_STAND, "まだその時ではない", "ラストスタンドで死を回避する。");
        addAdvancementWithDesc(ID.BREAK_UNBREAKABLE, "破壊不能とは何だったのか", "オールマイティで、壊せないはずのブロックを壊す。");

        addConfig("enchantment_settings", "エンチャントの設定");
        addConfigWithDesc(ConfigID.EXTRA_TAG, "適用されるダメージタグ", "攻撃に適用されるタグを管理します。無効な値が存在する場合はデフォルト値が使用されます。");
        addConfigWithDesc(
                ConfigID.IGNORE_BYPASSES_INVULNERABILITY_TAG,
                "無敵貫通を無視",
                "オフの場合、無敵貫通タグ（BYPASSES_INVULNERABILITY）を持つダメージ（/killや奈落など）ではラストスタンドは発動しません。");
        addConfigWithDesc(
                ConfigID.BASE_COST, "レベル消費基本値", "レベルnのとき、消費されるレベルは以下の計算式で表されます：(現在の経験値) * (消費割合) / √n + (消費基本値) / n");
        addConfigWithDesc(
                ConfigID.COST_RATE, "レベル消費割合", "レベルnのとき、消費されるレベルは以下の計算式で表されます：(現在の経験値) * (消費割合) / √n + (消費基本値) / n");
        addConfigWithDesc(ConfigID.MAX_COST, "消費上限", "上二つの設定にかかわらず、これ以上の経験値は消費されません。");
        addConfigWithDesc(ConfigID.RECOVER_HEALTH, "蘇生後の体力", "効果が発動し、プレイヤーが蘇生されたときの体力。0だと次tickに再度死亡します。");
        addConfigWithDesc(
                ConfigID.INCLUDE_OVERLOAD_IN_TOTAL,
                "オーバーロードレベルを含める",
                "他のエンチャントに適用されるオーバーロードによるボーナスを総レベルに含めるかどうか。この設定に関係なく、エンチャントの極意自体にはオーバーロードは適用されます。");
        addConfigWithDesc(ConfigID.MULTIPLIER, "レベルごとのモディファイア倍率（％）", "例：1に設定すると、合計20レベルのときモディファイア倍率が+20%になります。");
        addConfigWithDesc(ConfigID.MAX_TOTAL_LEVEL, "レベル合計の上限", "大量にエンチャントを乗せることでステータスを際限なく増やさせないための上限。");
        addConfigWithDesc(ConfigID.CURIOS_COMPAT, "Curiosアイテム互換性", "Curiosアイテムのモディファイアにもボーナスが適用されます。");
        addConfigWithDesc(ConfigID.SAVE_BLOCK_ENTITY, "ブロックエンティティを保存", "チェストのようなブロックエンティティの中身を含めてアイテム化します。");
        addConfigWithDesc(ConfigID.SAVE_BLOCK_STATE, "ブロック状態を保存", "向きなどのブロックの状態を含めてアイテム化します。");
        addConfigWithDesc(ConfigID.BLACKLIST, "ブラックリスト", "オーバーロードの対象から除外します。");
        addConfigWithDesc(
                ConfigID.STACKABLE,
                "重複可能",
                "オフの場合、同じ種類のスロットの中で最もレベルの高いものだけが効果を発揮します。オンにすると、入れ子状態にすることでスロットを際限なく増やせます。");
        addConfigWithDesc(ConfigID.DISABLED_TAG, "消去されるダメージタグ", "自身への攻撃から消去されるタグを管理します。無効な値が存在する場合はデフォルト値が使用されます。");
        addConfigWithDesc(ConfigID.HIDE_NAME, "アイテムの名前を隠す", "オフにすると、一部のツールチップ装飾modとの互換性が向上する場合があります。");
        addConfigWithDesc(
                ConfigID.ANGLE_PER_LEVEL, "レベルあたりの角度", "レベルnのとき、エンティティへの向きと視線の角度差の許容量は以下の計算式で表されます：n * (角度) * π / 180");
        addConfigWithDesc(
                ConfigID.EFFECTIVE_FOR_ALL_BLOCKS, "全てのブロックに対して適正", "ガラスなど、適正ツールが存在しないブロックにも採掘速度ボーナスが適用されるかどうか。");
        addConfigWithDesc(
                ConfigID.CAN_BREAK_UNBREAKABLE, "破壊不能ブロックを破壊可能", "レベル4で岩盤などを破壊できます。プレイヤー以外が使ったときの効果は保証できません。");
        addConfigWithDesc(ConfigID.UNBREAKABLE_BLOCK_HARDNESS, "破壊不能なブロックの硬さ", "岩盤など破壊不能なブロックを採掘する際に適用される硬さ。");

        addConfigWithDesc(
                ConfigID.RETURNED_DAMAGE_RATIO, "返す攻撃のダメージ割合", "返す攻撃のダメージの割合。飛び道具はその弾自身のダメージ、それ以外は受けたダメージに掛けます。");
        addConfigWithDesc(ConfigID.ATTACKS_PER_LEVEL, "レベルごとの攻撃数", "レベルnのとき、最近受けた順に n * (攻撃数) 回分までためられます。");
        addConfigWithDesc(
                ConfigID.HEALTH_DIVISOR, "最大体力の除数", "レベルnのとき、襲ってこなくなるモブの最大体力の上限は以下の計算式で表されます：n * (進捗の数)^2 / (除数)");
        addConfigWithDesc(
                ConfigID.PERFORMANCE_MULTIPLIERS, "性能の倍率", "レベル1から順に並べた、採掘速度と攻撃力の倍率。耐久値と電力の消費は (倍率)^2 倍になります。");
        addConfigWithDesc(ConfigID.MULTIPLIER_PER_EXTRA_LEVEL, "超過レベルごとの倍率", "上の一覧を超えたレベル1つごとに増える倍率。");
        addConfigWithDesc(ConfigID.ARMOR_DIVISOR, "防具の除数", "受けるダメージは次の値で割られます：1 + (身に着けた防具の(倍率 - 1)の合計) / (除数)");
        addConfigWithDesc(ConfigID.ENERGY_PER_DURABILITY, "耐久値1あたりの電力（FE）", "本来減る耐久値1につき使われる電力：(この値) * (倍率)^2");
        addConfigWithDesc(
                ConfigID.UNBREAKABLE_ENERGY_PER_DURABILITY, "壊れないアイテムの追加電力（FE）", "耐久値が減らないアイテムで、耐久値1あたりの電力に加算される値。");
        addConfigWithDesc(ConfigID.BASE_CAPACITY, "容量の基本値（FE）", "レベルnのときの容量：(容量の基本値) * (容量の増加率)^(n - 1)");
        addConfigWithDesc(ConfigID.CAPACITY_GROWTH, "容量の増加率", "レベルnのときの容量：(容量の基本値) * (容量の増加率)^(n - 1)");
        addConfig("item_settings", "アイテムの設定");
        addConfig(ConfigID.ENDER_HAND, "エンダーハンド");
        addConfigWithDesc(ConfigID.BLOCKS_PER_FOOD, "満腹度1あたりの距離", "満腹度1で移動できるブロック数。端数は切り上げられます。");
        addConfigWithDesc(ConfigID.COOLDOWN_TICKS, "クールダウン（tick）", "再び使えるようになるまでの時間。20で1秒です。");

        addConfigWithDesc("enchantment_toggling", "エンチャントの切り替え", "サーバーの再起動が必要です！");

        addConfig("recipe_toggling", "レシピの切り替え");
        addConfigWithDesc(
                ConfigID.VANILLA_ENCHANTED_BOOKS, "バニラのエンチャント本", "オフにすると、バニラのエンチャント本のレシピをすべて無効にします。サーバーの再起動が必要です！");

        addConfigWithDesc("food_level_display", "満腹度表示", "appleskinと互換性があります！");
        addConfigWithDesc(ConfigID.DISPLAY_CONDITION, "表示条件", "ALWAYS: 常に表示 CONDITIONAL: 満腹度上限倍率が1以外のとき表示 NEVER: 非表示");
        addConfigWithDesc(ConfigID.SHOW_CAP, "上限を表示", "パーセンテージ表示の場合は無視されます！");
        addConfigWithDesc(ConfigID.PERCENTAGE_STYLE, "パーセンテージ表示", "実際の値ではなく、現在の上限を100%%としたときの割合で表示します。");
    }

    @Override
    public void accept(String s, String s2) {
        add(s, s2);
    }
}
