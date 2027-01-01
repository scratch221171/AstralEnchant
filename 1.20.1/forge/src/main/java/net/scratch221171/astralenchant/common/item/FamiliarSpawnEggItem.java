package net.scratch221171.astralenchant.common.item;

import java.util.function.Consumer;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.scratch221171.astralenchant.common.entity.Familiar;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** {@link net.minecraft.world.item.SpawnEggItem}では、使った人が主人にならず、スポナーやディスペンサーからも出せてしまう */
public class FamiliarSpawnEggItem extends AEItem {

    public FamiliarSpawnEggItem(Properties properties, @Nullable String descKey, @Nullable Style style) {
        super(properties, descKey, style);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.FAIL;

        BlockPos clicked = context.getClickedPos();
        boolean isPassable =
                level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty();
        BlockPos pos = isPassable ? clicked : clicked.relative(context.getClickedFace());
        boolean isOnGround = !isPassable && context.getClickedFace() == Direction.UP;

        ItemStack egg = context.getItemInHand();
        Consumer<Familiar> setUp =
                EntityType.appendDefaultStackConfig(familiar -> familiar.setOwner(player), level, egg, player);
        var familiar = AEEntityTypes.FAMILIAR
                .get()
                .spawn(level, egg.getTag(), setUp, pos, MobSpawnType.SPAWN_EGG, true, isOnGround);
        if (familiar == null) return InteractionResult.FAIL;

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, familiar);
        }
        egg.shrink(1);
        level.gameEvent(player, GameEvent.ENTITY_PLACE, clicked);
        return InteractionResult.CONSUME;
    }
}
