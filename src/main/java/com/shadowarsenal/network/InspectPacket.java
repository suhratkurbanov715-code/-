package com.shadowarsenal.network;

import com.shadowarsenal.client.InspectAnimationHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record InspectPacket(int entityId, String weaponId, int durationTicks) {
    public static void encode(InspectPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeUtf(msg.weaponId, 32);
        buf.writeVarInt(msg.durationTicks);
    }

    public static InspectPacket decode(FriendlyByteBuf buf) {
        return new InspectPacket(buf.readVarInt(), buf.readUtf(32), buf.readVarInt());
    }

    public static void handle(InspectPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isServer()) {
                ServerPlayer sender = ctx.getSender();
                if (sender != null) {
                    ModNetwork.broadcastInspect(sender, msg.weaponId, msg.durationTicks);
                }
            } else {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () ->
                        () -> InspectAnimationHandler.startRemote(msg.entityId, msg.weaponId, msg.durationTicks));
            }
        });
        ctx.setPacketHandled(true);
    }
}
