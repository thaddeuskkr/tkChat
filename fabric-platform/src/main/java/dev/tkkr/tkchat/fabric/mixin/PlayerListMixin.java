package dev.tkkr.tkchat.fabric.mixin;

import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
abstract class PlayerListMixin {
    @Inject(
            method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Ljava/util/function/Predicate;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V"),
            cancellable = true
    )
    void tkchat$suppressBackendChat(CallbackInfo callback) {
        // Velocity owns every channel's rendering, including local chat. Wait until the final
        // broadcast call so SignedVelocity's HEAD hook can consume its decision first. Cancelling
        // ALLOW_CHAT_MESSAGE instead would run before that hook and strand queued decisions.
        // Block both native delivery and logging even if coordination times out or allows chat.
        callback.cancel();
    }
}
