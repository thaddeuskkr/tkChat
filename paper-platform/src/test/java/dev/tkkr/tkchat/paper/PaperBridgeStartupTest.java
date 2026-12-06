package dev.tkkr.tkchat.paper;

import org.bukkit.Server;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.messaging.Messenger;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaperBridgeStartupTest {
    @Test
    void enablesBridgeWithoutCreatingBackendConfig() {
        TkChatPaperPlugin plugin = mock(TkChatPaperPlugin.class);
        Server server = mock(Server.class);
        PluginManager pluginManager = mock(PluginManager.class);
        Messenger messenger = mock(Messenger.class);
        Logger logger = mock(Logger.class);
        when(plugin.getServer()).thenReturn(server);
        when(plugin.getSLF4JLogger()).thenReturn(logger);
        when(server.getPluginManager()).thenReturn(pluginManager);
        when(server.getMessenger()).thenReturn(messenger);
        doCallRealMethod().when(plugin).onEnable();

        plugin.onEnable();

        verify(plugin, never()).saveDefaultConfig();
        verify(pluginManager).registerEvents(plugin, plugin);
        verify(messenger).registerIncomingPluginChannel(plugin, "tkchat:item", plugin);
        verify(messenger).registerOutgoingPluginChannel(plugin, "tkchat:item");
        verify(messenger).registerIncomingPluginChannel(plugin, "tkchat:coords", plugin);
        verify(messenger).registerOutgoingPluginChannel(plugin, "tkchat:coords");
    }
}
