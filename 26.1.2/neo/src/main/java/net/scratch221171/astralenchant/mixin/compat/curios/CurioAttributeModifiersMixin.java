package net.scratch221171.astralenchant.mixin.compat.curios;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosExpanseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.CurioAttributeModifiers;

/** 属性を付けるイベントでは、表示のためなのか実際に適用するためなのかが分からないので、適用されるときに取り除く */
@Mixin(CurioAttributeModifiers.class)
public abstract class CurioAttributeModifiersMixin {

    @ModifyExpressionValue(
            method = "forEach(Ltop/theillusivec4/curios/api/SlotContext;Ljava/util/function/BiConsumer;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Ltop/theillusivec4/curios/api/common/slot/SlotTypePredicate;matches(Ljava/lang/String;)Z"))
    private boolean astralenchant$skipExpanse(boolean matches, @Local CurioAttributeModifiers.Entry entry) {
        return matches && !CuriosExpanseHandler.isDisplayOnly(entry.modifier());
    }
}
