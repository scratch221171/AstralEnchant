package net.scratch221171.astralenchant.mixin.compat.curios;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosExpanseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.SlotContext;

/** 属性を付けるイベントではスロットの番号が分からないので、実際に適用されるときに調べる */
@Mixin(CurioAttributeModifiers.class)
public abstract class CurioAttributeModifiersMixin {

    @ModifyExpressionValue(
            method = "forEach(Ltop/theillusivec4/curios/api/SlotContext;Ljava/util/function/BiConsumer;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Ltop/theillusivec4/curios/api/common/slot/SlotTypePredicate;matches(Ljava/lang/String;)Z"))
    private boolean astralenchant$limitExpanseToBaseSlots(
            boolean matches,
            @Local(argsOnly = true) SlotContext slotContext,
            @Local CurioAttributeModifiers.Entry entry) {
        return matches && CuriosExpanseHandler.isAllowed(slotContext, entry.modifier());
    }
}
