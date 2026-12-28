package net.scratch221171.astralenchant.common.condition;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.config.CommonConfig;
import net.scratch221171.astralenchant.mdk.config.ConfigEntry;
import org.jetbrains.annotations.NotNull;

/** 設定が有効なときだけ、レシピや進捗などのデータを読み込むための条件 */
public record ConfigCondition(String configId) implements ICondition {
    public static final ResourceLocation ID = ModUtils.loc("config_condition");

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        return Optional.ofNullable(CommonConfig.getConditionEntries().get(configId))
                .map(ConfigEntry.BooleanEntry::getAsBoolean)
                .orElseThrow(
                        () -> new IllegalArgumentException("Unregistered config id for ConfigCondition: " + configId));
    }

    @Override
    public @NotNull String toString() {
        return "astralenchant_config(\"" + configId + "\")";
    }

    public static final class Serializer implements IConditionSerializer<ConfigCondition> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public void write(JsonObject json, ConfigCondition value) {
            json.addProperty("config_id", value.configId());
        }

        @Override
        public ConfigCondition read(JsonObject json) {
            return new ConfigCondition(GsonHelper.getAsString(json, "config_id"));
        }

        @Override
        public ResourceLocation getID() {
            return ConfigCondition.ID;
        }
    }
}
