package com.aquamancer.cztils;

import com.aquamancer.czlib.api.PartyMember;
import com.aquamancer.czlib.api.ZenithApi;
import com.aquamancer.czlib.api.abils.Spec;
import com.aquamancer.cztils.chat.RestartListener;
import com.aquamancer.cztils.config.ModConfig;
import com.aquamancer.cztils.config.custom.CustomAnnots;
import com.aquamancer.cztils.config.custom.SpecConfig;
import com.aquamancer.cztils.hud.Hud;
import com.aquamancer.cztils.tooltip.TooltipHelper;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Cztils implements ClientModInitializer {
	public static final String MOD_ID = "cztils";
	public static ModConfig config;
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Hud hud = new Hud();

	@Override
	public void onInitializeClient() {
		ConfigHolder<ModConfig> configHolder = AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
		config = configHolder.getConfig();
		CustomAnnots.init();

		config.specConfigs.values().forEach(SpecConfig::updateEnumSets);
		RestartListener.setRestartRegex(config.restartListener.restartRegex);

		configHolder.registerSaveListener((a, c) -> {
			hud.rebuild();
			RestartListener.setRestartRegex(c.restartListener.restartRegex);
			return ActionResult.PASS;
		});

		ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
			if (Cztils.config.tooltipsEnabled) {
				TooltipHelper.onTooltip(lines);
			}
		});
	}

	public static SpecConfig getSelfConfig() {
		PartyMember self = ZenithApi.getInstance().getSelf().orElse(null);
		if (self == null) return config.specConfigs.get(null);
		Spec spec = self.getCharmedSpec().orElse(null);
		if (spec == null) return config.specConfigs.get(null);
		return config.specConfigs.get(spec);
	}

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}
}