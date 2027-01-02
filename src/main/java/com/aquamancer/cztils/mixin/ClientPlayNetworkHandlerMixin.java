package com.aquamancer.cztils.mixin;

import com.aquamancer.cztils.chat.AnnilysNotifier;
import com.aquamancer.cztils.chat.RestartListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onOverlayMessage(Lnet/minecraft/network/packet/s2c/play/OverlayMessageS2CPacket;)V", at=@At("HEAD"))
    private void onActionBarMessage(OverlayMessageS2CPacket packet, CallbackInfo ci) {
        if (MinecraftClient.getInstance().isOnThread()) {
            AnnilysNotifier.onActionBarMessage(packet.getMessage());
        }
    }

    @Inject(method = "onGameMessage(Lnet/minecraft/network/packet/s2c/play/GameMessageS2CPacket;)V", at=@At("HEAD"))
    private void onGameMessage(GameMessageS2CPacket packet, CallbackInfo ci) {
        if (MinecraftClient.getInstance().isOnThread()) {
            RestartListener.onGameMessage(packet.content().getString());
        }
    }
}
