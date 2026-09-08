package dev.tkkr.tkchat.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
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
        ServerChatEvent.BUS.addListener(Priority.HIGHEST, event -> true);
        CustomPayloadEvent.BUS.addListener(Priority.HIGHEST, ForgePlaceholderBridge::handle);
        LOGGER.info("tkChat Forge bridge enabled");
    }
}
