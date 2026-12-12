package com.javi.cobblecruise.client;

import com.cobblemon.mod.common.api.riding.RidingStyle;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.javi.cobblecruise.CobbleCruise;
import com.javi.cobblecruise.CruiseConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Piloto automatico (solo cliente). Al activarlo fija la direccion que se lleva pulsada (adelante, atras, lados o
 * diagonal; si no se pulsa nada, adelante) y la mantiene. Si con el modo activo se pulsa otra direccion, esa pasa a
 * ser la nueva direccion fija. La direccion es relativa a donde se mira, asi que el raton sigue dirigiendo.
 * Se apaga con la misma tecla y, por seguridad, al bajarse, cambiar de dimension o desconectarse.
 */
public final class CruiseController {
	private static boolean active;
	/** Direccion fijada: -1, 0 o 1 en cada eje (forward = adelante/atras, left = izquierda/derecha). */
	private static int forward;
	private static int left;
	/** Dimension en la que se activo; si cambia, se apaga. */
	private static ResourceKey<Level> dimension;
	/** Para no llenar el registro si la API de Cobblemon cambia en una version futura. */
	private static boolean apiErrorLogged;

	private CruiseController() {
	}

	public static boolean isActive() {
		return active;
	}

	/** Se llama al final de cada tick del cliente (MinecraftMixin). */
	public static void onClientTick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null) {
			// Desconectado (o en el menu): se apaga sin aviso.
			active = false;
			return;
		}
		if (active) {
			if (player.level().dimension() != dimension) {
				deactivate(minecraft, "sf_cobblecruise.message.off.dimension");
			} else if (ridden(player) == null) {
				deactivate(minecraft, "sf_cobblecruise.message.off.dismounted");
			}
		}
		while (CruiseKeys.TOGGLE.consumeClick()) {
			if (active) {
				deactivate(minecraft, "sf_cobblecruise.message.off");
			} else if (ridden(player) == null) {
				message(minecraft, "sf_cobblecruise.message.not_riding");
			} else {
				CruiseConfig.load();
				latch(minecraft.options);
				if (forward == 0 && left == 0) {
					forward = 1;
				}
				active = true;
				dimension = player.level().dimension();
				message(minecraft, "sf_cobblecruise.message.on");
			}
		}
	}

	/** KeyboardInputMixin: con el modo activo, aplica la direccion fijada (y la actualiza si se pulsa otra). */
	public static void applyTo(Input input) {
		if (!active) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		PokemonEntity pokemon = ridden(minecraft.player);
		if (pokemon == null || !styleAllowed(ridingStyle(pokemon))) {
			return;
		}
		// Si el jugador pulsa alguna direccion, esa es la nueva direccion fija.
		if (input.up || input.down || input.left || input.right) {
			latch(minecraft.options);
		}
		input.up = forward > 0;
		input.down = forward < 0;
		input.left = left > 0;
		input.right = left < 0;
		input.forwardImpulse = forward;
		input.leftImpulse = left;
	}

	/** Lee las teclas de direccion que hay pulsadas ahora mismo. */
	private static void latch(Options options) {
		forward = (options.keyUp.isDown() ? 1 : 0) - (options.keyDown.isDown() ? 1 : 0);
		left = (options.keyLeft.isDown() ? 1 : 0) - (options.keyRight.isDown() ? 1 : 0);
	}

	private static boolean styleAllowed(RidingStyle style) {
		// AIR = volar; LIQUID = nadar en superficie y bucear; LAND = tierra, si la configuracion lo permite.
		return style == RidingStyle.AIR || style == RidingStyle.LIQUID || (style == RidingStyle.LAND && CruiseConfig.get().allowOnLand);
	}

	/** El Pokemon que el jugador local monta como conductor, o null. */
	static PokemonEntity ridden(LocalPlayer player) {
		if (player != null && player.getVehicle() instanceof PokemonEntity pokemon && pokemon.getControllingPassenger() == player) {
			return pokemon;
		}
		return null;
	}

	/** Estilo del comportamiento de montura activo (AIR, LIQUID o LAND); null si no hay montura disponible. */
	static RidingStyle ridingStyle(PokemonEntity pokemon) {
		try {
			return pokemon.ifRidingAvailableSupply(null, (behaviour, settings, state) -> behaviour.getRidingStyle(settings, state));
		} catch (RuntimeException | LinkageError e) {
			if (!apiErrorLogged) {
				apiErrorLogged = true;
				CobbleCruise.LOGGER.error("No se pudo leer el estilo de montura de Cobblemon; el piloto automatico queda en pausa", e);
			}
			return null;
		}
	}

	private static void deactivate(Minecraft minecraft, String messageKey) {
		active = false;
		message(minecraft, messageKey);
	}

	private static void message(Minecraft minecraft, String key) {
		if (minecraft.player != null) {
			minecraft.player.displayClientMessage(Component.translatable(key), true);
		}
	}
}
