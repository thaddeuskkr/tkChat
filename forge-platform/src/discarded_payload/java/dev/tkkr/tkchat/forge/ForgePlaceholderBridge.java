package dev.tkkr.tkchat.forge;

import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.UUID;

final class ForgePlaceholderBridge {
    private static final Logger LOGGER = LoggerFactory.getLogger("tkChat");
    private static final String ITEM_CHANNEL = "tkchat:item";
    private static final String COORDINATE_CHANNEL = "tkchat:coords";

    private ForgePlaceholderBridge() {
    }

    static void handle(CustomPayloadEvent event) {
        var context = event.getSource();
        if (!context.isServerSide()) {
            return;
        }
        String channel = event.getChannel().toString();
        if (!channel.equals(ITEM_CHANNEL) && !channel.equals(COORDINATE_CHANNEL)) {
            return;
        }
        context.setPacketHandled(true);
        FriendlyByteBuf payload = event.getPayload();
        ServerPlayer player = context.getSender();
        if (payload == null || player == null) {
            return;
        }
        byte[] request = new byte[payload.readableBytes()];
        payload.readBytes(request);
        final UUID requestId;
        try {
            requestId = PlaceholderProtocol.requestId(request);
        } catch (IOException malformedRequest) {
            LOGGER.warn("Ignored a malformed tkChat placeholder request");
            return;
        }
        var responseChannel = event.getChannel();
        context.enqueueWork(() -> {
            try {
                byte[] response = channel.equals(COORDINATE_CHANNEL)
                        ? coordinateResponse(player, requestId)
                        : itemResponse(player, requestId);
                player.connection.send(new ClientboundCustomPayloadPacket(
                        new DiscardedPayload(
                                responseChannel,
                                new FriendlyByteBuf(Unpooled.wrappedBuffer(response)))));
            } catch (IOException responseFailure) {
                LOGGER.warn("Could not encode a tkChat placeholder response", responseFailure);
            }
        });
    }

    private static byte[] itemResponse(ServerPlayer player, UUID requestId) throws IOException {
        ItemStack item = player.getMainHandItem();
        boolean present = !item.isEmpty();
        return PlaceholderProtocol.itemResponse(
                requestId,
                present,
                present ? BuiltInRegistries.ITEM.getKey(item.getItem()).toString() : "",
                present ? item.getCount() : 0,
                present ? item.getHoverName().getString() : "");
    }

    private static byte[] coordinateResponse(ServerPlayer player, UUID requestId) throws IOException {
        return PlaceholderProtocol.coordinateResponse(
                requestId,
                player.getBlockX(),
                player.getBlockY(),
                player.getBlockZ(),
                player.level().dimension().location().toString());
    }
}
