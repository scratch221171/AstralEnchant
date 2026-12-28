package net.scratch221171.astralenchant.network;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.scratch221171.astralenchant.common.inventory.EnchantersWorkbenchMenu;

public record ToggleEnchantmentMessage(int containerId, ResourceLocation enchantmentId) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeResourceLocation(enchantmentId);
    }

    public static ToggleEnchantmentMessage decode(FriendlyByteBuf buf) {
        return new ToggleEnchantmentMessage(buf.readVarInt(), buf.readResourceLocation());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null || player.containerMenu.containerId != containerId) return;
        if (!(player.containerMenu instanceof EnchantersWorkbenchMenu menu)) return;
        menu.handleToggleRequest(ResourceKey.create(Registries.ENCHANTMENT, enchantmentId));
    }
}
