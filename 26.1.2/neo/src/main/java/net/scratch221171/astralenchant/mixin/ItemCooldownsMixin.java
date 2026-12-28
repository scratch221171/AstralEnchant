package net.scratch221171.astralenchant.mixin;

import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.common.util.IPlayerAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemCooldowns.class)
public abstract class ItemCooldownsMixin implements IPlayerAccessor {

    @Unique private Player astralenchant$player;

    @Override
    public void astralenchant$setPlayer(Player player) {
        this.astralenchant$player = player;
    }

    @Override
    public Optional<Player> astralenchant$getPlayer() {
        return Optional.ofNullable(this.astralenchant$player);
    }

    @ModifyVariable(method = "addCooldown(Lnet/minecraft/resources/Identifier;I)V", at = @At("HEAD"), argsOnly = true)
    private int astralenchant$modifyTicks(int ticks) {
        var player = this.astralenchant$player;
        if (player == null || player.level().isClientSide()) return ticks;
        var duration = player.getAttribute(AEAttributes.COOLDOWN_DURATION);
        // 属性が無いときは等倍。クールダウンを消してはいけない
        if (duration == null) return ticks;
        return (int) (ticks * duration.getValue());
    }
}
