package net.scratch221171.astralenchant.datagen.lang;

import com.klikli_dev.modonomicon.api.datagen.AbstractModonomiconLanguageProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.util.CommonUtil;

public abstract class AELangProvider extends AbstractModonomiconLanguageProvider {
    public AELangProvider(PackOutput output, String locale) {
        super(output, Constants.MODID, locale);
    }

    protected void addItemWithDesc(RegistryObject<? extends Item> holder, String name, String desc) {
        addItem(holder, name);
        add(holder.get().getDescriptionId() + ".desc", desc);
    }

    protected void addEnchantmentWithDesc(ResourceKey<Enchantment> key, String name, String desc) {
        add(CommonUtil.getLangKey(key), name);
        add(CommonUtil.getDescLangKey(key), desc);
        add(Constants.MODID + ".configuration." + key.location().getPath(), name);
    }

    protected void addAttributeWithDesc(RegistryObject<Attribute> holder, String name, String desc) {
        add(holder.getId().toLanguageKey("attribute"), name);
        add(holder.getId().toLanguageKey("attribute", "desc"), desc);
    }

    protected void addAdvancementWithDesc(String id, String name, String desc) {
        add("advancements." + Constants.MODID + "." + id + ".title", name);
        add("advancements." + Constants.MODID + "." + id + ".description", desc);
    }

    protected void addConfig(String configID, String name) {
        add(Constants.MODID + ".configuration." + configID, name);
    }

    protected void addConfigWithDesc(String configID, String name, String desc) {
        add(Constants.MODID + ".configuration." + configID, name);
        add(Constants.MODID + ".configuration." + configID + ".tooltip", desc);
    }
}
