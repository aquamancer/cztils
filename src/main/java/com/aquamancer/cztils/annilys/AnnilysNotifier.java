package com.aquamancer.cztils.annilys;

import com.aquamancer.czlib.api.ZenithApi;
import com.aquamancer.czlib.api.rooms.Room;
import com.aquamancer.cztils.Cztils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AnnilysNotifier {
    // "You are in stasis! You cannot use abilities for " + getDuration() / 20 + "s"
    private static final Pattern STASIS_ACTION_BAR = Pattern.compile("[sS]tasis.*(-?\\d+)s");

    private static int lastStasisDuration = -1;

    public static void onActionBarMessage(Text message) {
        Matcher matcher = STASIS_ACTION_BAR.matcher(message.getString());
        if (!matcher.find()) return;

        int remainingDuration;
        try {
            remainingDuration = Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ex) {
            return;
        }
        boolean newStasis = remainingDuration > lastStasisDuration;
        lastStasisDuration = remainingDuration;

        if (!newStasis) return;
        if (!ZenithApi.inZenithShard()) return;
        if (!Cztils.config.annilysNotifier.enabled) return;
        if (Cztils.config.annilysNotifier.onlyDuringBoss && ZenithApi.getInstance().getCurrentRoomType() != Room.BOSS) return;

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayNetworkHandler networkHandler = client.getNetworkHandler();
        if (networkHandler == null) return;
        if (!isHoldingAnnilys()) return;

        String macro = Cztils.config.annilysNotifier.message;
        if (macro.isEmpty()) return;
        if (macro.startsWith("/")) {
            networkHandler.sendChatCommand(macro.substring(1));
        } else {
            networkHandler.sendChatMessage(macro);
        }
    }

    private static boolean isHoldingAnnilys() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return false;
        ItemStack mainhand = MinecraftClient.getInstance().player.getMainHandStack();
        if (mainhand.getName().getString().contains("Annilys")) return true;
        List<Text> tooltip = mainhand.getTooltip(null, TooltipContext.BASIC);
        return tooltip.stream().anyMatch(text -> text.getString().contains("to enter Stasis"));  // fallback for potential skins
    }

    private AnnilysNotifier() {}
}
