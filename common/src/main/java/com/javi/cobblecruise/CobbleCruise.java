package com.javi.cobblecruise;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/** Punto de entrada comun. Cada loader llama a {@link #init(Path)} con su carpeta config. */
public final class CobbleCruise {
	public static final String MOD_ID = "sf_cobblecruise";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static Path configDir;

	private CobbleCruise() {
	}

	public static void init(Path loaderConfigDir) {
		configDir = loaderConfigDir;
		CruiseConfig.load();
		LOGGER.info("CobbleCruise cargado");
	}

	public static Path configDir() {
		return configDir;
	}
}
