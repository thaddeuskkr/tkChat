package dev.tkkr.tkchat.fabric;

import com.mojang.serialization.JsonOps;
import dev.tkkr.tkchat.placeholder.PlaceholderToken;
import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.Placeholders;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

final class FabricTextPlaceholders {
    private FabricTextPlaceholders() {
    }

    static String resolve(ServerPlayer player, PlaceholderToken token) {
        ResourceLocation identifier = ResourceLocation.tryParse(token.name());
        if (identifier == null) {
            return null;
        }
        var result = Placeholders.parsePlaceholder(identifier, token.argument(), PlaceholderContext.of(player));
        return result.isValid() ? ComponentSerialization.CODEC.encodeStart(
                player.registryAccess().createSerializationContext(JsonOps.INSTANCE), result.text())
                .result().map(Object::toString).orElse(null) : null;
    }
}
