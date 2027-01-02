package com.aquamancer.cztils.chat;

import com.aquamancer.czlib.api.ZenithApi;
import com.aquamancer.cztils.Cztils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RestartListener {
    // group 1 and 2 only used to verify sender
    private static final Pattern LINE = Pattern.compile(
            "(?:<(\\w+)>.*? (\\w+))?? » (.*)"
    );
    private static final Pattern WHISPER = Pattern.compile("^[^»]*whispers to.*».*$");
    public static final Pattern DEFAULT_RESTART = Pattern.compile("(?:^|[^a-zA-Z])(?:.?rs|rs.?|[rs]*rs[rs]*|sr|re|res|restar.*)(?:$|[^a-zA-Z])");

    private static Pattern restart = DEFAULT_RESTART;

    public static void setRestartRegex(String regex) {
        try {
            restart = Pattern.compile(regex);
        } catch (RuntimeException ex) {
            restart = DEFAULT_RESTART;
            return;
        }
    }

    public static void onGameMessage(String msg) {
        if (!ZenithApi.inZenithShard()) return;
        if (!Cztils.config.restartListener.enabled) return;

        ZenithApi api = ZenithApi.getInstance();
        if (api.getCurrentFloor() > 1) return;
        if (api.getCurrentRoom() >= Cztils.config.restartListener.roomDisabled) return;

        if (WHISPER.matcher(msg).matches()) return;

        Matcher line = LINE.matcher(msg);
        if (!line.find()) return;

        if (api.isSelf(line.group(2))) return;  // ignore whispers and own messages

        if (Cztils.config.restartListener.verifySender && !"wc".equals(line.group(1)) && !api.isPartyMember(line.group(2)) && !isInWorld(line.group(2))) {
            return;
        }

        Matcher message = restart.matcher(line.group(3));
        if (message.find()) {
            playSound();
        }
    }

    private static boolean isInWorld(String name) {
        if (name == null) return false;
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world == null) return false;
        return world.getPlayers().stream().anyMatch(player -> player.getName().getString().equals(name));
    }

    private static void playSound() {
        Identifier soundId = Identifier.tryParse(Cztils.config.restartListener.sound);
        if (soundId == null) return;
        SoundEvent sound = Registries.SOUND_EVENT.get(soundId);
        if (sound == null) return;
        MinecraftClient.getInstance().getSoundManager().play(
                PositionedSoundInstance.master(sound, Cztils.config.restartListener.pitch, Cztils.config.restartListener.volume)
        );
    }
}
