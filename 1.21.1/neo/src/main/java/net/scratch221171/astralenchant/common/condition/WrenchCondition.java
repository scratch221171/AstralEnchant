package net.scratch221171.astralenchant.common.condition;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.scratch221171.astralenchant.common.enchantment.WrenchAvailability;
import org.jspecify.annotations.NonNull;

/** ワールドを読み込んだときに、他のmodのレンチがあったか */
public record WrenchCondition() implements ICondition {
    public static final WrenchCondition INSTANCE = new WrenchCondition();
    public static final MapCodec<WrenchCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean test(@NonNull IContext context) {
        // ConfigConditionと同じ理由で、サーバーから届いたものは手元の状態で消さない
        return context == IContext.EMPTY || WrenchAvailability.isRegistered();
    }

    @Override
    public @NonNull MapCodec<? extends ICondition> codec() {
        return CODEC;
    }

    @Override
    public @NonNull String toString() {
        return "astralenchant_wrench_exists";
    }
}
