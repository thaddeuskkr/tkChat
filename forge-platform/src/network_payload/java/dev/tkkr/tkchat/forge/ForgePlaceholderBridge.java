package dev.tkkr.tkchat.forge;

import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.UUID;

final class ForgePlaceholderBridge {
    private static final Logger LOGGER = LoggerFactory.getLogger("tkChat");
    private static final String COORDINATE_CHANNEL = "tkchat:coords";

    private ForgePlaceholderBridge() {
    }

    static void handle(NetworkEvent.ClientCustomPayloadEvent event, ResourceLocation channel) {
        NetworkEvent.Context context = event.getSource().get();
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
        context.enqueueWork(() -> {
            try {
                byte[] response = channel.toString().equals(COORDINATE_CHANNEL)
                        ? coordinateResponse(player, requestId)
                        : itemResponse(player, requestId);
                context.getPacketDispatcher().sendPacket(
                        channel,
                        new FriendlyByteBuf(Unpooled.wrappedBuffer(response)));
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
