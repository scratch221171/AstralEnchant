package net.scratch221171.astralenchant.network;

import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.scratch221171.astralenchant.ModUtils;

public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ModUtils.loc("main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    private ModNetworking() {}

    public static void register() {
        CHANNEL.messageBuilder(ToggleEnchantmentMessage.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ToggleEnchantmentMessage::encode)
                .decoder(ToggleEnchantmentMessage::decode)
                .consumerMainThread(ToggleEnchantmentMessage::handle)
                .add();
    }
}
