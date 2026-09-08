package dev.tkkr.tkchat.forge;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(TkChatForgeMod.MOD_ID)
public final class TkChatForgeMod {
    static final String MOD_ID = "tkchat";
    private static final Logger LOGGER = LoggerFactory.getLogger("tkChat");

    public TkChatForgeMod() {
        if (FMLEnvironment.dist != Dist.DEDICATED_SERVER) {
            return;
        }
        MinecraftForge.EVENT_BUS.register(this);
        registerPlaceholderChannel("tkchat:item");
        registerPlaceholderChannel("tkchat:coords");
        LOGGER.info("tkChat Forge bridge enabled");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void suppressBackendChat(ServerChatEvent event) {
        event.setCanceled(true);
    }

    private static void registerPlaceholderChannel(String channelName) {
        ResourceLocation channel = new ResourceLocation(channelName);
        NetworkRegistry.ChannelBuilder.named(channel)
                .networkProtocolVersion(() -> "1")
                .clientAcceptedVersions(NetworkRegistry.acceptMissingOr("1"))
                .serverAcceptedVersions(NetworkRegistry.acceptMissingOr("1"))
                .eventNetworkChannel()
                .addListener((NetworkEvent.ClientCustomPayloadEvent event) ->
                        ForgePlaceholderBridge.handle(event, channel));
    }
}
