package com.shadowarsenal.network;

import com.shadowarsenal.ShadowArsenalMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ShadowArsenalMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.messageBuilder(InspectPacket.class, packetId++)
                .encoder(InspectPacket::encode)
                .decoder(InspectPacket::decode)
                .consumerMainThread(InspectPacket::handle)
                .add();
    }

    public static void broadcastInspect(ServerPlayer player, String weaponId, int durationTicks) {
        CHANNEL.send(
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new InspectPacket(player.getId(), weaponId, durationTicks)
        );
    }
}
