package com.aquamancer.cztils.config;

import com.aquamancer.czlib.api.abils.Spec;
import com.aquamancer.cztils.Cztils;
import com.aquamancer.cztils.chat.RestartListener;
import com.aquamancer.cztils.config.custom.SpecConfig;
import com.aquamancer.cztils.hud.Hud;
import com.aquamancer.cztils.hud.Player;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Category;
import me.shedaniel.autoconfig.annotation.ConfigEntry.ColorPicker;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.CollapsibleObject;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.EnumHandler;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Tooltip;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;

@Config(name = Cztils.MOD_ID)
public class ModConfig implements ConfigData {
    @Category("hud")
    public boolean hudEnabled = true;

    @Category("hud")
    public float overallScale = 1.0f;

    @Category("hud")
    @Tooltip
    @EnumHandler(option = EnumHandler.EnumDisplayOption.BUTTON)
    public Hud.PositionAnchor positionAnchor = Hud.PositionAnchor.CENTERED;

    @Category("hud")
    @Tooltip
    public float verticalPos = 0.5f;

    @Category("hud")
    @Tooltip
    public float horizontalPos = 0.005f;

    @Category("hud")
    @Tooltip
    @EnumHandler(option = EnumHandler.EnumDisplayOption.BUTTON)
    public Player.RenderMode inGameRenderMode = Player.RenderMode.ALL;

    @Category("hud")
    @Tooltip
    @EnumHandler(option = EnumHandler.EnumDisplayOption.BUTTON)
    public Player.RenderMode tabPressedRenderMode = Player.RenderMode.ALL;

    @Category("hud")
    @Tooltip
    @EnumHandler(option = EnumHandler.EnumDisplayOption.BUTTON)
    public Player.RenderMode inventoryRenderMode = Player.RenderMode.ALL;

    @Category("hud")
    public boolean renderOverChat = false;

    @CollapsibleObject
    @Category("hud")
    public NametagEntry nametag = new NametagEntry();

    public static class NametagEntry {
        @Tooltip
        public String nametagFormat = "{name} {spec} {grave}: {hp}";
        public float textScale = 1.0f;
        public boolean showHpAsPercentage = true;
        public double midHp = 0.7;
        public double lowHp = 0.5;
        public double critHp = 0.25;
        @ColorPicker
        public int goodHpColor = 0x33ef2f;
        @ColorPicker
        public int midHpColor = 0xd9ef2f;
        @ColorPicker
        public int lowHpColor = 0xefa22f;
        @ColorPicker
        public int critHpColor = 0xef472d;
        public boolean goodHpBolded = true;
        public boolean midHpBolded = true;
        public boolean lowHpBolded = true;
        public boolean critHpBolded = true;
        @ColorPicker
        public int graveColor = 0xffffff;
        public double critGrave = 5.15;
        @ColorPicker
        public int critGraveColor = 0xef472d;
        public boolean critGraveBolded = true;
    }

    @Category("hud")
    public int iconSize = 16;

    @Category("hud")
    public int borderWidth = 1;

    @Category("hud")
    @ColorPicker(allowAlpha = true)
    public int backgroundFill = 0x88000000;

    @Category("hud")
    @ColorPicker(allowAlpha = true)
    public int grayedOut = 0x80888888;

    @Category("hud")
    @Tooltip
    public float activesOffsetX = 0;

    @Category("hud")
    @Tooltip
    public float activesOffsetY = 0;

    @Category("hud")
    @Tooltip
    public float passivesOffsetX = 0;

    @Category("hud")
    @Tooltip
    public float passivesOffsetY = 0;

    @Category("hud")
    @Tooltip
    public int playerSpacing = 8;

    @Category("hud")
    @Tooltip
    public boolean showSelf = true;


    @Category("specs")
    @Tooltip
    public boolean showMissingLifelines = true;

    @Category("specs")
    @SpecConfigs
    public Map<Spec, SpecConfig> specConfigs = ConfigDefaults.createDefaultSpecConfigs();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface SpecConfigs {}


    @Category("tooltip")
    public boolean tooltipsEnabled = true;

    @Category("tooltip")
    @Tooltip
    public boolean useConfigForTooltips = true;

    @Category("tooltip")
    @Tooltip
    public int lineWidth = 4;

    @Category("tooltip")
    @Tooltip
    public int firstLineWidth = 3;


    @Category("healthbar")
    @Tooltip
    public boolean lifelineIndicatorEnabled = true;

    @Category("healthbar")
    @CollapsibleObject
    @Tooltip
    public HardcoreHeartsEntry hardcoreHearts = new HardcoreHeartsEntry();

    public static class HardcoreHeartsEntry {
        public boolean enabled = true;
        public double hardcoreGraveThreshold = 5.15;
        public boolean showIfLifelineUp = false;
    }


    @Category("chat")
    @CollapsibleObject
    @Tooltip
    public AnnilysNotifierEntry annilysNotifier = new AnnilysNotifierEntry();

    @Category("chat")
    @CollapsibleObject
    @Tooltip
    public RestartListenerEntry restartListener = new RestartListenerEntry();

    public static class AnnilysNotifierEntry {
        public boolean enabled = true;
        public boolean onlyDuringBoss = true;
        public String message = "/wc anni";
    }

    public static class RestartListenerEntry {
        public boolean enabled = true;

        @Tooltip
        public boolean verifySender = true;

        @Tooltip
        public int roomDisabled = 1;
        public String sound = "minecraft:entity.player.levelup";  // same as whisper ding

        @Tooltip
        public float volume = 1.0f;

        @Tooltip
        public float pitch = 0.6f;  // slightly different from whisper ding (0.5f)

        @Tooltip
        public String restartRegex = RestartListener.DEFAULT_RESTART.pattern();
    }

    @Category("general")
    @Tooltip
    public boolean a14 = true;

    @Category("general")
    @Tooltip
    public boolean rebirthBossBarIndicator = true;

    @Override
    public void validatePostLoad() {
        ConfigDefaults.repairOutdatedConfigs(this.specConfigs);
    }

    public ModConfig() {}
}