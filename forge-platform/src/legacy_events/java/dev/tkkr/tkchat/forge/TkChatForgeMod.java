package dev.tkkr.tkchat.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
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
        LOGGER.info("tkChat Forge bridge enabled");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void suppressBackendChat(ServerChatEvent event) {
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void handlePlaceholderRequest(CustomPayloadEvent event) {
        ForgePlaceholderBridge.handle(event);
    }
}
